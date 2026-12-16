package tel.schich.libdatachannel;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BinaryCallbackOwnershipTest {
    private static final PeerConnectionConfiguration CONFIG =
            PeerConnectionConfiguration.DEFAULT.withDisableAutoNegotiation(true);

    @Test
    void consumingRawTextDoesNotChangeAnotherListenersInput() {
        checkTextDelivery(false);
        checkTextDelivery(true);
    }

    private static void checkTextDelivery(boolean deferred) {
        Queue<Runnable> callbacks = new ArrayDeque<>();
        try (PeerConnection peer = deferred ? PeerConnection.createPeer(CONFIG, callbacks::add)
                : PeerConnection.createPeer(CONFIG)) {
            DataChannel channel = peer.createDataChannel("text");
            String payload = "one\0two ü";
            byte[] expected = payload.getBytes(StandardCharsets.UTF_8);
            AtomicReference<String> decoded = new AtomicReference<>();
            AtomicReference<byte[]> raw = new AtomicReference<>();
            channel.onMessage.register(DataChannelCallback.Message.handleBytes((ch, bytes) -> {}, (ch, bytes) -> {
                byte[] copy = new byte[bytes.remaining()];
                bytes.get(copy);
                raw.set(copy);
            }));
            channel.onMessage.register(DataChannelCallback.Message.handleText((ch, text) -> decoded.set(text)));
            ByteBuffer borrowed = ByteBuffer.allocateDirect(expected.length).put(expected).flip();
            peer.listener.onChannelMessage(channel.channelHandle, borrowed, false);
            while (!callbacks.isEmpty()) callbacks.remove().run();

            assertArrayEquals(expected, raw.get());
            assertEquals(payload, decoded.get());
        }
    }

    @Test
    void deferredCallbackOwnsItsBytesBeforeNativeStorageCanBeReused() {
        Queue<Runnable> callbacks = new ArrayDeque<>();
        try (PeerConnection peer = PeerConnection.createPeer(CONFIG, callbacks::add)) {
            DataChannel channel = peer.createDataChannel("deferred");
            AtomicReference<ByteBuffer> received = new AtomicReference<>();
            channel.onMessage.register(DataChannelCallback.Message.handleBinary((ignored, data) -> received.set(data)));
            ByteBuffer borrowed = ByteBuffer.allocateDirect(4).putInt(0, 1234);

            peer.listener.onChannelBinaryMessage(channel.channelHandle, borrowed);
            assertNull(received.get());
            borrowed.putInt(0, 5678); // native storage can be reused once the JNI callback returns
            while (!callbacks.isEmpty()) callbacks.remove().run();

            assertEquals(1234, received.get().getInt(0));
            assertTrue(received.get().isDirect());
        }
    }

    @Test
    void defaultSynchronousCallbackKeepsBorrowedBufferWithoutAnExtraCopy() {
        try (PeerConnection peer = PeerConnection.createPeer(CONFIG)) {
            DataChannel channel = peer.createDataChannel("direct");
            ByteBuffer borrowed = ByteBuffer.allocateDirect(4).putInt(0, 1234);
            AtomicReference<ByteBuffer> received = new AtomicReference<>();
            channel.onMessage.register(DataChannelCallback.Message.handleBinary((ignored, data) -> {
                assertSame(borrowed, data);
                assertEquals(1234, data.getInt(0));
                received.set(data);
            }));

            peer.listener.onChannelBinaryMessage(channel.channelHandle, borrowed);
            assertSame(borrowed, received.get());
        }
    }

    @Test
    void deferredMessagesReuseStorageOnlyAfterDeliveryFinishes() {
        Queue<Runnable> callbacks = new ArrayDeque<>();
        try (PeerConnection peer = PeerConnection.createPeer(CONFIG, callbacks::add)) {
            DataChannel channel = peer.createDataChannel("pooled");
            ByteBuffer borrowed = ByteBuffer.allocateDirect(4);
            List<ByteBuffer> deliveries = new ArrayList<>();
            List<Integer> values = new ArrayList<>();
            channel.onMessage.register(DataChannelCallback.Message.handleBinary((ignored, bytes) -> {
                deliveries.add(bytes);
                values.add(bytes.getInt(0));
            }));

            peer.listener.onChannelBinaryMessage(channel.channelHandle, borrowed.putInt(0, 1));
            peer.listener.onChannelBinaryMessage(channel.channelHandle, borrowed.putInt(0, 2));
            while (!callbacks.isEmpty()) callbacks.remove().run();
            peer.listener.onChannelBinaryMessage(channel.channelHandle, borrowed.putInt(0, 3));
            while (!callbacks.isEmpty()) callbacks.remove().run();

            assertEquals(Arrays.asList(1, 2, 3), values);
            // Inspect the backing storage solely to verify reuse after the callbacks returned.
            assertTrue(deliveries.get(0).getInt(0) == 3 || deliveries.get(1).getInt(0) == 3);
        }
    }

    @Test
    void closingBeforeDeferredDeliveryDropsTheCallback() {
        Queue<Runnable> callbacks = new ArrayDeque<>();
        AtomicReference<ByteBuffer> received = new AtomicReference<>();
        try (PeerConnection peer = PeerConnection.createPeer(CONFIG, callbacks::add)) {
            DataChannel channel = peer.createDataChannel("closed");
            channel.onMessage.register(DataChannelCallback.Message.handleBinary((ignored, data) -> received.set(data)));
            peer.listener.onChannelBinaryMessage(channel.channelHandle, ByteBuffer.allocateDirect(4));
            channel.close();
            while (!callbacks.isEmpty()) callbacks.remove().run();
            assertNull(received.get());
        }
    }
}
