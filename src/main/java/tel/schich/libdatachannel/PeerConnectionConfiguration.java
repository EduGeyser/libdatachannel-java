package tel.schich.libdatachannel;

import org.eclipse.jdt.annotation.Nullable;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class PeerConnectionConfiguration {
    public static final int AUTO_MTU = 0;
    public static final int DEFAULT_DATA_CHANNEL_DSCP = -1;
    public static final PeerConnectionConfiguration DEFAULT = new PeerConnectionConfiguration(Collections.emptyList(),
            null,
            null,
            CertificateType.DEFAULT,
            IceTransportPolicy.DEFAULT,
            false,
            false,
            false,
            false,
            false,
            0,
            0,
            AUTO_MTU,
            0,
            DEFAULT_DATA_CHANNEL_DSCP, true, List.of());

    final List<URI> iceServers;
    @Nullable
    final URI proxyServer;
    @Nullable
    final InetAddress bindAddress;
    final CertificateType certificateType;
    final IceTransportPolicy iceTransportPolicy;
    final boolean enableIceTcp;
    final boolean enableIceUdpMux;
    final boolean iceUdpMuxDirect;
    final boolean disableAutoNegotiation;
    final boolean forceMediaTransport;
    final int portRangeBegin;
    final int portRangeEnd;
    final int mtu;
    final int maxMessageSize;
    final int dataChannelDscp;
    final boolean candidateIpv6;
    final List<InetAddress> candidateAddresses;

    private PeerConnectionConfiguration(List<URI> iceServers, @Nullable URI proxyServer, @Nullable InetAddress bindAddress, CertificateType certificateType, IceTransportPolicy iceTransportPolicy, boolean enableIceTcp, boolean enableIceUdpMux, boolean iceUdpMuxDirect, boolean disableAutoNegotiation, boolean forceMediaTransport, int portRangeBegin, int portRangeEnd, int mtu, int maxMessageSize, int dataChannelDscp, boolean candidateIpv6, List<InetAddress> candidateAddresses) {
        this.iceServers = iceServers;
        this.proxyServer = proxyServer;
        this.bindAddress = bindAddress;
        this.certificateType = certificateType;
        this.iceTransportPolicy = iceTransportPolicy;
        this.enableIceTcp = enableIceTcp;
        this.enableIceUdpMux = enableIceUdpMux;
        this.iceUdpMuxDirect = iceUdpMuxDirect;
        this.disableAutoNegotiation = disableAutoNegotiation;
        this.forceMediaTransport = forceMediaTransport;
        this.portRangeBegin = portRangeBegin;
        this.portRangeEnd = portRangeEnd;
        this.mtu = mtu;
        this.maxMessageSize = maxMessageSize;
        this.dataChannelDscp = dataChannelDscp;
        this.candidateIpv6 = candidateIpv6;
        this.candidateAddresses = candidateAddresses;
    }

    /**
     * (optional): an array of pointers on null-terminated ICE server URIs (NULL if unused)
     *
     * Each entry in iceServers must match the format [("stun"|"turn"|"turns") (":"|"://")][username ":" password "@"]hostname[":" port]["?transport=" ("udp"|"tcp"|"tls")]. The default scheme is STUN, the default port is 3478 (5349 over TLS), and the default transport is UDP. For instance, a STUN server URI could be mystunserver.org, and a TURN server URI could be turn:myuser:12345678@turnserver.org. TCP and TLS apply to the TURN connection. Relayed traffic uses UDP. TURN over TLS requires a TLS-enabled ICE backend.
     *
     * @param iceServers the list of ICE servers
     * @return fluent interface
     */
    public PeerConnectionConfiguration withIceServers(Collection<URI> iceServers) {
        final List<URI> newIceServers = new ArrayList<>(iceServers.size());
        for (URI iceServer : iceServers) {
            if (iceServer != null) {
                newIceServers.add(iceServer);
            }
        }
        return new PeerConnectionConfiguration(newIceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public List<URI> iceServers() {
        return this.iceServers;
    }

    /**
     * (optional): if non-NULL, specifies the proxy server URI to use for TURN relaying (ignored with libjuice as ICE backend)
     * TODO docs
     * The proxyServer URI, if present, must match the format [("http"|"socks5") (":"|"://")][username ":" password "@"]hostname[":" port]. The default scheme is HTTP, and the default port is 3128 for HTTP or 1080 for SOCKS5.
     *
     * If the username or password of an URI contains reserved special characters, they must be percent-encoded. In particular, ":" must be encoded as "%3A" and "@" must by encoded as "%40".
     *
     * @param proxyServer the proxy URI
     * @return fluent interface
     */
    public PeerConnectionConfiguration withProxyServer(URI proxyServer) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public Optional<URI> proxyServer() {
        return Optional.ofNullable(proxyServer);
    }

    /**
     * (optional): if non-NULL, bind only to the given local address (ignored with libnice as ICE backend)
     *
     * @param bindAddress the bind address
     * @return fluent interface
     */
    public PeerConnectionConfiguration withBindAddress(InetAddress bindAddress) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public Optional<InetAddress> bindAddress() {
        return Optional.ofNullable(bindAddress);
    }

    /**
     * (optional): certificate type, either RTC_CERTIFICATE_ECDSA or RTC_CERTIFICATE_RSA (0 or RTC_CERTIFICATE_DEFAULT if default)
     *
     * @param certificateType the certificate type
     * @return fluent interface
     */
    public PeerConnectionConfiguration withCertificateType(CertificateType certificateType) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public CertificateType certificateType() {
        return certificateType;
    }

    /**
     * (optional): ICE transport policy, if set to RTC_TRANSPORT_POLICY_RELAY, the PeerConnection will emit only relayed candidates (0 or
     * RTC_TRANSPORT_POLICY_ALL if default)
     *
     * @param iceTransportPolicy the transport policy
     * @return fluent interface
     */
    public PeerConnectionConfiguration iceTransportPolicy(IceTransportPolicy iceTransportPolicy) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public IceTransportPolicy iceTransportPolicy() {
        return iceTransportPolicy;
    }

    /**
     * if true, generate TCP candidates for ICE (ignored with libjuice as ICE backend)
     *
     * @param enableIceTcp whether to enable TCP candidates
     * @return fluent interface
     */
    public PeerConnectionConfiguration withEnableIceTcp(boolean enableIceTcp) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public boolean enableIceTcp() {
        return this.enableIceTcp;
    }

    /**
     * if true, connections are multiplexed on the same UDP port (should be combined with portRangeBegin and portRangeEnd, ignored with libnice as ICE
     * backend)
     *
     * @param enableIceUdpMux whether to enable multiplexing on the same UDP port
     * @return fluent interface
     */
    public PeerConnectionConfiguration withEnableIceUdpMux(boolean enableIceUdpMux) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public boolean enableIceUdpMux() {
        return enableIceUdpMux;
    }

    /**
     * if true, a multiplexed connection is matched by its ICE username fragment even when an {@link IceUdpMuxListener} listens on the
     * same port, instead of going through that listener's admission. Such a peer cannot be the target of
     * {@link IceUdpMuxListener.Acceptance#reuse} (ignored without enableIceUdpMux and with libnice as ICE backend)
     *
     * @param iceUdpMuxDirect whether to bypass a pending listener's admission
     * @return fluent interface
     */
    public PeerConnectionConfiguration withIceUdpMuxDirect(boolean iceUdpMuxDirect) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public boolean iceUdpMuxDirect() {
        return iceUdpMuxDirect;
    }

    /**
     * if true, the user is responsible for calling rtcSetLocalDescription after creating a Data Channel and after setting the remote description
     *
     * @param disableAutoNegotiation whether to disable auto negotiation
     * @return fluent interface
     */
    public PeerConnectionConfiguration withDisableAutoNegotiation(boolean disableAutoNegotiation) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public boolean disableAutoNegotiation() {
        return disableAutoNegotiation;
    }

    /**
     * if true, the connection allocates the SRTP media transport even if no tracks are present (necessary to add tracks during later renegotiation)
     *
     * @param forceMediaTransport whether to force the media transport
     * @return fluent interface
     */
    public PeerConnectionConfiguration withForceMediaTransport(boolean forceMediaTransport) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public boolean forceMediaTransport() {
        return forceMediaTransport;
    }


    /**
     * (optional): first port (included) of the allowed local port range, 1 to 65535 (0 if unused)
     *
     * @param portRangeBegin the beginning of the port range
     * @return fluent interface
     */
    public PeerConnectionConfiguration withPortRangeBegin(int portRangeBegin) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public int portRangeBegin() {
        return portRangeBegin;
    }


    /**
     * (optional): last port (included) of the allowed local port range, 1 to 65535 (0 if unused)
     *
     * @param portRangeEnd the inclusive end of the port range
     * @return fluent interface
     */
    public PeerConnectionConfiguration withPortRangeEnd(int portRangeEnd) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public int portRangeEnd() {
        return portRangeEnd;
    }

    /**
     * (optional): manually set the Maximum Transfer Unit (MTU) for the connection (0 if automatic)
     *
     * @param mtu the MTU
     * @return fluent interface
     */
    public PeerConnectionConfiguration withMtu(int mtu) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public int mtu() {
        return mtu;
    }

    /**
     * (optional): manually set the local maximum message size for Data Channels (0 if default)
     *
     * @param maxMessageSize the maximum message size
     * @return fluent interface
     */
    public PeerConnectionConfiguration withMaxMessageSize(int maxMessageSize) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public int maxMessageSize() {
        return maxMessageSize;
    }

    /** Selects the enabled candidate IP families and local host addresses for libjuice. */
    public PeerConnectionConfiguration withCandidateAddresses(boolean ipv6, Collection<InetAddress> addresses) {
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy,
            enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin,
            portRangeEnd, mtu, maxMessageSize, dataChannelDscp, ipv6, List.copyOf(addresses));
    }

    String[] candidateAddressStrings() {
        return candidateAddresses.stream().map(InetAddress::getHostAddress).toArray(String[]::new);
    }

    /**
     * (optional): the DSCP to mark Data Channel packets and the DTLS handshake with, 0 to 63, for instance 0 for best effort
     * ({@link #DEFAULT_DATA_CHANNEL_DSCP} for libdatachannel's default, AF11)
     *
     * @param dataChannelDscp the DSCP value
     * @return fluent interface
     */
    public PeerConnectionConfiguration withDataChannelDscp(int dataChannelDscp) {
        if (dataChannelDscp != DEFAULT_DATA_CHANNEL_DSCP && (dataChannelDscp < 0 || dataChannelDscp > 63)) {
            throw new IllegalArgumentException("DSCP must be between 0 and 63: " + dataChannelDscp);
        }
        return new PeerConnectionConfiguration(iceServers, proxyServer, bindAddress, certificateType, iceTransportPolicy, enableIceTcp, enableIceUdpMux, iceUdpMuxDirect, disableAutoNegotiation, forceMediaTransport, portRangeBegin, portRangeEnd, mtu, maxMessageSize, dataChannelDscp, candidateIpv6, candidateAddresses);
    }

    public int dataChannelDscp() {
        return dataChannelDscp;
    }

    public static Collection<URI> uris(String... uris) {
        try {
            List<URI> out = new ArrayList<>(uris.length);
            for (String uri : uris) {
                out.add(new URI(uri));
            }
            return out;
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public enum CertificateType {
        RTC_CERTIFICATE_DEFAULT(0), // ECDSA
        RTC_CERTIFICATE_ECDSA(1),
        RTC_CERTIFICATE_RSA(2),
        ;

        public final static CertificateType DEFAULT = RTC_CERTIFICATE_DEFAULT;

        private static final Map<Integer, CertificateType> MAP = Util.mappedEnum(CertificateType.values(), s -> s.state);
        final int state;

        CertificateType(int state) {
            this.state = state;
        }

        @Nullable
        public static CertificateType of(final int state) {
            return MAP.get(state);
        }
    }

    public enum IceTransportPolicy {
        RTC_TRANSPORT_POLICY_ALL(0),
        RTC_TRANSPORT_POLICY_RELAY(1),
        ;

        public static final IceTransportPolicy DEFAULT = RTC_TRANSPORT_POLICY_ALL;

        private static final Map<Integer, IceTransportPolicy> MAP = Util.mappedEnum(IceTransportPolicy.values(), s -> s.state);
        final int state;

        IceTransportPolicy(int state) {
            this.state = state;
        }

        @Nullable
        public static IceTransportPolicy of(final int state) {
            return MAP.get(state);
        }
    }
}
