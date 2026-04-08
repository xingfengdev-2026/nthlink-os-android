package root;

import go.Seq;
import java.util.Arrays;

public final class EventParams implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public EventParams() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof EventParams)) {
            return false;
        }
        EventParams eventParams = (EventParams) obj;
        String url = getUrl();
        String url2 = eventParams.getUrl();
        if (url == null) {
            if (url2 != null) return false;
        } else if (!url.equals(url2)) return false;
        String utcTime = getUtcTime();
        String utcTime2 = eventParams.getUtcTime();
        if (utcTime == null) {
            if (utcTime2 != null) return false;
        } else if (!utcTime.equals(utcTime2)) return false;
        return getSource() == eventParams.getSource();
    }

    public final native long getSource();
    public final native String getUrl();
    public final native String getUtcTime();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getUrl(), getUtcTime(), Long.valueOf(getSource())});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setSource(long j);
    public final native void setUrl(String str);
    public final native void setUtcTime(String str);

    public String toString() {
        return "EventParams{Url:" + getUrl() + ",UtcTime:" + getUtcTime() + ",Source:" + getSource() + ",}";
    }

    public EventParams(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
