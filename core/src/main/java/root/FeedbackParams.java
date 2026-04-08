package root;

import go.Seq;
import java.util.Arrays;

public final class FeedbackParams implements Seq.Proxy {
    private final int refnum;

    static {
        Root.touch();
    }

    public FeedbackParams() {
        int __New = __New();
        this.refnum = __New;
        Seq.trackGoRef(__New, this);
    }

    private static native int __New();

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof FeedbackParams)) {
            return false;
        }
        FeedbackParams feedbackParams = (FeedbackParams) obj;
        String apiKey = getApiKey();
        String apiKey2 = feedbackParams.getApiKey();
        if (apiKey == null) {
            if (apiKey2 != null) return false;
        } else if (!apiKey.equals(apiKey2)) return false;
        String clientId = getClientId();
        String clientId2 = feedbackParams.getClientId();
        if (clientId == null) {
            if (clientId2 != null) return false;
        } else if (!clientId.equals(clientId2)) return false;
        String language = getLanguage();
        String language2 = feedbackParams.getLanguage();
        if (language == null) {
            if (language2 != null) return false;
        } else if (!language.equals(language2)) return false;
        String os = getOs();
        String os2 = feedbackParams.getOs();
        if (os == null) {
            if (os2 != null) return false;
        } else if (!os.equals(os2)) return false;
        String appVersion = getAppVersion();
        String appVersion2 = feedbackParams.getAppVersion();
        if (appVersion == null) {
            if (appVersion2 != null) return false;
        } else if (!appVersion.equals(appVersion2)) return false;
        String utcSent = getUtcSent();
        String utcSent2 = feedbackParams.getUtcSent();
        if (utcSent == null) {
            if (utcSent2 != null) return false;
        } else if (!utcSent.equals(utcSent2)) return false;
        String feedbackType = getFeedbackType();
        String feedbackType2 = feedbackParams.getFeedbackType();
        if (feedbackType == null) {
            if (feedbackType2 != null) return false;
        } else if (!feedbackType.equals(feedbackType2)) return false;
        String description = getDescription();
        String description2 = feedbackParams.getDescription();
        if (description == null) {
            if (description2 != null) return false;
        } else if (!description.equals(description2)) return false;
        String errorCode = getErrorCode();
        String errorCode2 = feedbackParams.getErrorCode();
        if (errorCode == null) {
            if (errorCode2 != null) return false;
        } else if (!errorCode.equals(errorCode2)) return false;
        String errorMessage = getErrorMessage();
        String errorMessage2 = feedbackParams.getErrorMessage();
        if (errorMessage == null) {
            if (errorMessage2 != null) return false;
        } else if (!errorMessage.equals(errorMessage2)) return false;
        String dsHostName = getDsHostName();
        String dsHostName2 = feedbackParams.getDsHostName();
        if (dsHostName == null) {
            if (dsHostName2 != null) return false;
        } else if (!dsHostName.equals(dsHostName2)) return false;
        String email = getEmail();
        String email2 = feedbackParams.getEmail();
        return email == null ? email2 == null : email.equals(email2);
    }

    public final native String getApiKey();
    public final native String getAppVersion();
    public final native String getClientId();
    public final native String getDescription();
    public final native String getDsHostName();
    public final native String getEmail();
    public final native String getErrorCode();
    public final native String getErrorMessage();
    public final native String getFeedbackType();
    public final native String getLanguage();
    public final native String getOs();
    public final native String getUtcSent();

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getApiKey(), getClientId(), getLanguage(), getOs(), getAppVersion(), getUtcSent(), getFeedbackType(), getDescription(), getErrorCode(), getErrorMessage(), getDsHostName(), getEmail()});
    }

    @Override
    public final int incRefnum() {
        Seq.incGoRef(this.refnum, this);
        return this.refnum;
    }

    public final native void setApiKey(String str);
    public final native void setAppVersion(String str);
    public final native void setClientId(String str);
    public final native void setDescription(String str);
    public final native void setDsHostName(String str);
    public final native void setEmail(String str);
    public final native void setErrorCode(String str);
    public final native void setErrorMessage(String str);
    public final native void setFeedbackType(String str);
    public final native void setLanguage(String str);
    public final native void setOs(String str);
    public final native void setUtcSent(String str);

    public String toString() {
        return "FeedbackParams{ApiKey:" + getApiKey() + ",ClientId:" + getClientId() + ",Language:" + getLanguage() + ",Os:" + getOs() + ",AppVersion:" + getAppVersion() + ",UtcSent:" + getUtcSent() + ",FeedbackType:" + getFeedbackType() + ",Description:" + getDescription() + ",ErrorCode:" + getErrorCode() + ",ErrorMessage:" + getErrorMessage() + ",DsHostName:" + getDsHostName() + ",Email:" + getEmail() + ",}";
    }

    public FeedbackParams(int i) {
        this.refnum = i;
        Seq.trackGoRef(i, this);
    }
}
