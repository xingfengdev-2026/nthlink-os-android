package root;

import go.Seq;
import java.util.Arrays;

public final class DiagnosticReport implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public DiagnosticReport() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof DiagnosticReport)) {
            return false;
        }
        DiagnosticReport diagnosticReport = (DiagnosticReport) obj;
        String id = getID();
        String id2 = diagnosticReport.getID();
        if (id == null) {
            if (id2 != null) return false;
        } else if (!id.equals(id2)) return false;
        String timestamp = getTimestamp();
        String timestamp2 = diagnosticReport.getTimestamp();
        if (timestamp == null) {
            if (timestamp2 != null) return false;
        } else if (!timestamp.equals(timestamp2)) return false;
        ConfigParams client = getClient();
        ConfigParams client2 = diagnosticReport.getClient();
        if (client == null) {
            if (client2 != null) return false;
        } else if (!client.equals(client2)) return false;
        String countryCode = getCountryCode();
        String countryCode2 = diagnosticReport.getCountryCode();
        if (countryCode == null) {
            if (countryCode2 != null) return false;
        } else if (!countryCode.equals(countryCode2)) return false;
        String carrierName = getCarrierName();
        String carrierName2 = diagnosticReport.getCarrierName();
        if (carrierName == null) {
            if (carrierName2 != null) return false;
        } else if (!carrierName.equals(carrierName2)) return false;
        String networkType = getNetworkType();
        String networkType2 = diagnosticReport.getNetworkType();
        if (networkType == null) {
            if (networkType2 != null) return false;
        } else if (!networkType.equals(networkType2)) return false;
        String iPBeforeConnecting = getIPBeforeConnecting();
        String iPBeforeConnecting2 = diagnosticReport.getIPBeforeConnecting();
        if (iPBeforeConnecting == null) {
            if (iPBeforeConnecting2 != null) return false;
        } else if (!iPBeforeConnecting.equals(iPBeforeConnecting2)) return false;
        VerifyResponseResult getConfigVerifyResponseResult = getGetConfigVerifyResponseResult();
        VerifyResponseResult getConfigVerifyResponseResult2 = diagnosticReport.getGetConfigVerifyResponseResult();
        if (getConfigVerifyResponseResult == null) {
            if (getConfigVerifyResponseResult2 != null) return false;
        } else if (!getConfigVerifyResponseResult.equals(getConfigVerifyResponseResult2)) return false;
        String iPAfterConnecting = getIPAfterConnecting();
        String iPAfterConnecting2 = diagnosticReport.getIPAfterConnecting();
        return iPAfterConnecting == null ? iPAfterConnecting2 == null : iPAfterConnecting.equals(iPAfterConnecting2);
    }

    public final native String getCarrierName();
    public final native ConfigParams getClient();
    public final native String getCountryCode();
    public final native VerifyResponseResult getGetConfigVerifyResponseResult();
    public final native String getID();
    public final native String getIPAfterConnecting();
    public final native String getIPBeforeConnecting();
    public final native String getNetworkType();
    public final native String getTimestamp();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getID(), getTimestamp(), getClient(), getCountryCode(), getCarrierName(), getNetworkType(), getIPBeforeConnecting(), getGetConfigVerifyResponseResult(), getIPAfterConnecting()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setCarrierName(String str);
    public final native void setClient(ConfigParams configParams);
    public final native void setCountryCode(String str);
    public final native void setGetConfigVerifyResponseResult(VerifyResponseResult verifyResponseResult);
    public final native void setID(String str);
    public final native void setIPAfterConnecting(String str);
    public final native void setIPBeforeConnecting(String str);
    public final native void setNetworkType(String str);
    public final native void setTimestamp(String str);

    public String toString() {
        return "DiagnosticReport{ID:" + getID() + ",Timestamp:" + getTimestamp() + ",Client:" + getClient() + ",CountryCode:" + getCountryCode() + ",CarrierName:" + getCarrierName() + ",NetworkType:" + getNetworkType() + ",IPBeforeConnecting:" + getIPBeforeConnecting() + ",GetConfigVerifyResponseResult:" + getGetConfigVerifyResponseResult() + ",IPAfterConnecting:" + getIPAfterConnecting() + ",}";
    }

    public DiagnosticReport(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
