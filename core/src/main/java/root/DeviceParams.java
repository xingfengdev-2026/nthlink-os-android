package root;

import go.Seq;
import java.util.Arrays;

public final class DeviceParams implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public DeviceParams() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof DeviceParams)) {
            return false;
        }
        DeviceParams deviceParams = (DeviceParams) obj;
        String os = getOs();
        String os2 = deviceParams.getOs();
        if (os == null) {
            if (os2 != null) return false;
        } else if (!os.equals(os2)) return false;
        String osVersion = getOsVersion();
        String osVersion2 = deviceParams.getOsVersion();
        if (osVersion == null) {
            if (osVersion2 != null) return false;
        } else if (!osVersion.equals(osVersion2)) return false;
        String manufacturer = getManufacturer();
        String manufacturer2 = deviceParams.getManufacturer();
        if (manufacturer == null) {
            if (manufacturer2 != null) return false;
        } else if (!manufacturer.equals(manufacturer2)) return false;
        String model = getModel();
        String model2 = deviceParams.getModel();
        return model == null ? model2 == null : model.equals(model2);
    }

    public final native String getManufacturer();
    public final native String getModel();
    public final native String getOs();
    public final native String getOsVersion();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getOs(), getOsVersion(), getManufacturer(), getModel()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setManufacturer(String str);
    public final native void setModel(String str);
    public final native void setOs(String str);
    public final native void setOsVersion(String str);

    public String toString() {
        return "DeviceParams{Os:" + getOs() + ",OsVersion:" + getOsVersion() + ",Manufacturer:" + getManufacturer() + ",Model:" + getModel() + ",}";
    }

    public DeviceParams(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
