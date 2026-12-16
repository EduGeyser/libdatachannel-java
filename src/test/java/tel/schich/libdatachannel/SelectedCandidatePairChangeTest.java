package tel.schich.libdatachannel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class SelectedCandidatePairChangeTest {
    @Test
    void reportsThePairIceSelects() throws Exception {
        AtomicReference<CandidatePair> reported = new AtomicReference<>();
        CompletableFuture<DataChannel> open = new CompletableFuture<>();
        try (PeerConnection offerer = PeerConnection.createPeer(PeerConnectionConfiguration.DEFAULT);
             PeerConnection answerer = PeerConnection.createPeer(PeerConnectionConfiguration.DEFAULT)) {
            offerer.onSelectedCandidatePairChange.register((peer, pair) -> {
                assertSame(offerer, peer);
                reported.set(pair);
            });
            offerer.onLocalDescription.register((peer, sdp, type) -> answerer.setRemoteDescription(sdp, type));
            answerer.onLocalDescription.register((peer, sdp, type) -> offerer.setRemoteDescription(sdp, type));
            offerer.onLocalCandidate.register((peer, candidate, mediaId) -> answerer.addRemoteCandidate(candidate, mediaId));
            answerer.onLocalCandidate.register((peer, candidate, mediaId) -> offerer.addRemoteCandidate(candidate, mediaId));

            DataChannel channel = offerer.createDataChannel("pair");
            channel.onOpen.register(open::complete);
            open.get(10, TimeUnit.SECONDS);

            // Reported as ICE connects, long before DTLS and SCTP let the channel open
            CandidatePair selected = offerer.selectedCandidatePair();
            CandidatePair last = reported.get();
            assertNotNull(last, "no selected pair was reported");
            assertEquals(selected.localCandidate(), last.localCandidate());
            assertEquals(selected.remoteCandidate(), last.remoteCandidate());
            assertNotNull(last.remote());
        }
    }
}
