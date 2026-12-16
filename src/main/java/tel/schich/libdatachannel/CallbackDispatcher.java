package tel.schich.libdatachannel;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/** Couples callback execution with the lifetime of borrowed JNI message storage. */
abstract class CallbackDispatcher implements Executor {
    // Keep at most one ordinary SCTP message buffer per peer after delivery.
    private static final int MAX_CACHED_BYTES = 64 * 1024;
    private static final CallbackDispatcher DIRECT = new CallbackDispatcher() {
        @Override
        public void execute(Runnable callback) {
            callback.run();
        }

        @Override
        void deliverMessage(ByteBuffer message, Consumer<ByteBuffer> deliver) {
            deliver.accept(message);
        }
    };

    static CallbackDispatcher direct() {
        return DIRECT;
    }

    static CallbackDispatcher on(Executor executor) {
        Objects.requireNonNull(executor, "executor");
        return new CallbackDispatcher() {
            private final AtomicReference<ByteBuffer> spare = new AtomicReference<>();

            @Override
            public void execute(Runnable callback) {
                executor.execute(callback);
            }

            @Override
            void deliverMessage(ByteBuffer message, Consumer<ByteBuffer> deliver) {
                int size = message.remaining();
                ByteBuffer cached = size <= MAX_CACHED_BYTES ? spare.getAndSet(null) : null;
                ByteBuffer storage = cached != null && cached.capacity() >= size
                        ? cached : ByteBuffer.allocateDirect(size);
                storage.clear().put(message.duplicate()).flip();
                execute(() -> {
                    try {
                        // Limit capacity too, so a handler cannot read bytes from an earlier message.
                        deliver.accept(storage.slice());
                    } finally {
                        if (storage.capacity() <= MAX_CACHED_BYTES) {
                            spare.compareAndSet(null, storage);
                        }
                    }
                });
            }
        };
    }

    abstract void deliverMessage(ByteBuffer message, Consumer<ByteBuffer> deliver);
}
