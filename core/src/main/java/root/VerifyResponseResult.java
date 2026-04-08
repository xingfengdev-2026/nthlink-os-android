package root;

import go.Seq;
import java.util.Arrays;

public final class VerifyResponseResult implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public VerifyResponseResult() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof VerifyResponseResult)) {
            return false;
        }
        VerifyResponseResult verifyResponseResult = (VerifyResponseResult) obj;
        String timestamp = getTimestamp();
        String timestamp2 = verifyResponseResult.getTimestamp();
        if (timestamp == null) {
            if (timestamp2 != null) return false;
        } else if (!timestamp.equals(timestamp2)) return false;
        String message = getMessage();
        String message2 = verifyResponseResult.getMessage();
        return message == null ? message2 == null : message.equals(message2);
    }

    public final native String getMessage();
    public final native String getTimestamp();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getTimestamp(), getMessage()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setMessage(String str);
    public final native void setTimestamp(String str);

    public String toString() {
        return "VerifyResponseResult{Timestamp:" + getTimestamp() + ",Message:" + getMessage() + ",}";
    }

    public VerifyResponseResult(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
