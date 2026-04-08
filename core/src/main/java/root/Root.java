package root;

import go.Seq;

public abstract class Root {
    public static final String Version = "3.3.7";

    public static final class proxyDoRequestListener implements Seq.Proxy, DoRequestListener {
        private final int refnum;

        public proxyDoRequestListener(int i) {
            this.refnum = i;
            Seq.trackGoRef(i, this);
        }

        @Override
        public final int incRefnum() {
            Seq.incGoRef(this.refnum, this);
            return this.refnum;
        }

        @Override
        public native void onReceived(DoRequestResult doRequestResult);
    }

    public static final class proxyVPN implements Seq.Proxy, VPN {
        private final int refnum;

        public proxyVPN(int i) {
            this.refnum = i;
            Seq.trackGoRef(i, this);
        }

        @Override
        public native void disconnect();

        @Override
        public final int incRefnum() {
            Seq.incGoRef(this.refnum, this);
            return this.refnum;
        }

        @Override
        public native boolean isConnected(String str);
    }

    public static final class proxyVerifyResponseListener implements Seq.Proxy, VerifyResponseListener {
        private final int refnum;

        public proxyVerifyResponseListener(int i) {
            this.refnum = i;
            Seq.trackGoRef(i, this);
        }

        @Override
        public final int incRefnum() {
            Seq.incGoRef(this.refnum, this);
            return this.refnum;
        }

        @Override
        public native void onReceived(VerifyResponseResult verifyResponseResult);
    }

    static {
        Seq.touch();
        _init();
    }

    private Root() {
    }

    private static native void _init();

    public static native String decrypt(String str);

    public static native String encrypt(String str);

    public static native String feedback(String str, FeedbackParams feedbackParams);

    public static native String feedbackWithJson(String str, String str2);

    public static native String getConfig(String str, ConfigParams configParams, DoRequestListener doRequestListener, VerifyResponseListener verifyResponseListener);

    public static native String getConfigWithJson(String str, String str2, DoRequestListener doRequestListener, VerifyResponseListener verifyResponseListener);

    public static native void init(String str, boolean z);

    public static native String report(String str, ReportParams reportParams);

    public static native String reportWithJson(String str, String str2);

    public static native String startDiagnostics(String str, ConfigParams configParams, String str2, String str3, String str4, VPN vpn);

    public static void touch() {
    }
}
