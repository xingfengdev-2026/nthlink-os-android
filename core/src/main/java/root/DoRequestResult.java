package root;

import go.Seq;
import java.util.Arrays;

public final class DoRequestResult implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public DoRequestResult() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof DoRequestResult)) {
            return false;
        }
        DoRequestResult doRequestResult = (DoRequestResult) obj;
        String timestamp = getTimestamp();
        String timestamp2 = doRequestResult.getTimestamp();
        if (timestamp == null) {
            if (timestamp2 != null) return false;
        } else if (!timestamp.equals(timestamp2)) return false;
        String domainName = getDomainName();
        String domainName2 = doRequestResult.getDomainName();
        if (domainName == null) {
            if (domainName2 != null) return false;
        } else if (!domainName.equals(domainName2)) return false;
        String message = getMessage();
        String message2 = doRequestResult.getMessage();
        if (message == null) {
            if (message2 != null) return false;
        } else if (!message.equals(message2)) return false;
        if (getResponseStatusCode() != doRequestResult.getResponseStatusCode()) {
            return false;
        }
        String responseBody = getResponseBody();
        String responseBody2 = doRequestResult.getResponseBody();
        return responseBody == null ? responseBody2 == null : responseBody.equals(responseBody2);
    }

    public final native String getDomainName();
    public final native String getMessage();
    public final native String getResponseBody();
    public final native long getResponseStatusCode();
    public final native String getTimestamp();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getTimestamp(), getDomainName(), getMessage(), Long.valueOf(getResponseStatusCode()), getResponseBody()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setDomainName(String str);
    public final native void setMessage(String str);
    public final native void setResponseBody(String str);
    public final native void setResponseStatusCode(long j);
    public final native void setTimestamp(String str);

    public native String toJson();

    public String toString() {
        return "DoRequestResult{Timestamp:" + getTimestamp() + ",DomainName:" + getDomainName() + ",Message:" + getMessage() + ",ResponseStatusCode:" + getResponseStatusCode() + ",ResponseBody:" + getResponseBody() + ",}";
    }

    public DoRequestResult(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
