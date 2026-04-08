package root;

import go.Seq;
import java.util.Arrays;

public final class ConfigParams implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public ConfigParams() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof ConfigParams)) {
            return false;
        }
        ConfigParams configParams = (ConfigParams) obj;
        String apiKey = getApiKey();
        String apiKey2 = configParams.getApiKey();
        if (apiKey == null) {
            if (apiKey2 != null) return false;
        } else if (!apiKey.equals(apiKey2)) return false;
        String clientId = getClientId();
        String clientId2 = configParams.getClientId();
        if (clientId == null) {
            if (clientId2 != null) return false;
        } else if (!clientId.equals(clientId2)) return false;
        String language = getLanguage();
        String language2 = configParams.getLanguage();
        if (language == null) {
            if (language2 != null) return false;
        } else if (!language.equals(language2)) return false;
        DeviceParams device = getDevice();
        DeviceParams device2 = configParams.getDevice();
        if (device == null) {
            if (device2 != null) return false;
        } else if (!device.equals(device2)) return false;
        String appVersion = getAppVersion();
        String appVersion2 = configParams.getAppVersion();
        if (appVersion == null) {
            if (appVersion2 != null) return false;
        } else if (!appVersion.equals(appVersion2)) return false;
        String sdkVersion = getSdkVersion();
        String sdkVersion2 = configParams.getSdkVersion();
        if (sdkVersion == null) {
            if (sdkVersion2 != null) return false;
        } else if (!sdkVersion.equals(sdkVersion2)) return false;
        String timezone = getTimezone();
        String timezone2 = configParams.getTimezone();
        return timezone == null ? timezone2 == null : timezone.equals(timezone2);
    }

    public final native String getApiKey();
    public final native String getAppVersion();
    public final native String getClientId();
    public final native DeviceParams getDevice();
    public final native String getLanguage();
    public final native String getSdkVersion();
    public final native String getTimezone();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getApiKey(), getClientId(), getLanguage(), getDevice(), getAppVersion(), getSdkVersion(), getTimezone()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setApiKey(String str);
    public final native void setAppVersion(String str);
    public final native void setClientId(String str);
    public final native void setDevice(DeviceParams deviceParams);
    public final native void setLanguage(String str);
    public final native void setSdkVersion(String str);
    public final native void setTimezone(String str);

    public String toString() {
        return "ConfigParams{ApiKey:" + getApiKey() + ",ClientId:" + getClientId() + ",Language:" + getLanguage() + ",Device:" + getDevice() + ",AppVersion:" + getAppVersion() + ",SdkVersion:" + getSdkVersion() + ",Timezone:" + getTimezone() + ",}";
    }

    public ConfigParams(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
