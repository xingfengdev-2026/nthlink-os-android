package root;

import go.Seq;
import java.util.Arrays;

public final class ReportParams implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public ReportParams() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof ReportParams)) {
            return false;
        }
        ReportParams reportParams = (ReportParams) obj;
        String apiKey = getApiKey();
        String apiKey2 = reportParams.getApiKey();
        if (apiKey == null) {
            if (apiKey2 != null) return false;
        } else if (!apiKey.equals(apiKey2)) return false;
        String clientId = getClientId();
        String clientId2 = reportParams.getClientId();
        return clientId == null ? clientId2 == null : clientId.equals(clientId2);
    }

    public final native String getApiKey();
    public final native String getClientId();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getApiKey(), getClientId()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setApiKey(String str);
    public final native void setClientId(String str);

    public String toString() {
        return "ReportParams{ApiKey:" + getApiKey() + ",ClientId:" + getClientId() + ",}";
    }

    public ReportParams(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
