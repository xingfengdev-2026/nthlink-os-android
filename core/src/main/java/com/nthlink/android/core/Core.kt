package com.nthlink.android.core

import android.os.Build
import android.util.Log
import com.nthlink.android.core.utils.EMPTY
import com.nthlink.android.core.utils.getTimeZoneAbbreviation
import java.util.Locale
import java.util.UUID

internal object Core {

    private const val TAG = "NthlinkCore"

    private const val INIT_KEY =
        "dYUpjec4MFBweMmFWen/t7Ek5mOvV1oB/shHpnh1VKAw4j/aEoWDismJOxBzEknLzEY/cfcbLrKQ4dp1sUsjC04JZn7xEpo076kxc1BWqYnyoD7SEDhoenUrGg84xG5tBTeYhHGBrLS8MJhyMwNMlD/AjA+iBLV+Fvt/zF3oMsIuV1R6EH8IbnFQrlkOFHEcXyFrFi+un5QubIVgm2WnfmWRWCWOLIM+MqNQV2GYMZgSmNEKy/XbtetIUsAr73ZQXYORADMlO6gfuaC0pov+UskTmMZHl7yYygB70FA99cUictvL4YM+NM31xtIiNjKjZ0ZnLJy2oJkvYahwifU4EPicCE92Y47I+cpVv5rYKw67EFV21Zv+eKlU++wsjvSOg99baZ95w3QsdvD+9v0WF3IKGyeP/2xKkI677f0Hhsj8at/+YsZIPn0u6i3QVU3eY425jGDY/2MoFcJtukwy40ZTf2LV5qpASFbY3bkL2/3ITV1wKhiqZz5z8cFFqICA7oLteM5M/swpJ6Zd00zvYV7Zo6tqDBc0wD3xIhnfXn0wyOrWrASiVZxW58H0fJoR9VPHCRkIrzXBRacTFbss48aEgzDB30NC8heU4q6vzR+ceLXDGHD4hJAPm+Xf5j/KTrd/MetPgkvZ8PFntskqoRiLvEgSiPrW3lu+7qsjYqfLqCPzU5y5mUID9hHxrh0z5vRY8PfWhuk8LJ477/gX7tDDldT/lEZD22OZJuwtXceQCtcCKrhnOBePJ2omx96vvGFaAXaT4R22SBW8r18lJ915RaBuzElUyrN17OZZasOICtUsd6Zxcx53lMFLvBwU2lQVrvGeBYmr0qRmEx2Ok9vFk47bSaMmh7cxAZ7iuX+1rXE6uMmmrkbdDFsQsn4G02PLff19+CBkT/875bbY+DqhBxDz+jk3UkcjhZheR2PyUIe7Ywg8mtUvW0wknu/RKjFSMaLs8SwcHFN9MVIIQylFWQNKng7lPTqMzUAhkh8N+e/AA94TpDf7UhYYPW1fFawRp619FZoAEZfzhaw2AvVLY8jKoQvVHznzMe9Ch/zE3SdVK/4dT/PORTqHEVJ8JYJ/nFgLtwNlaSL8PdyjU1SqYdmIKMfRg8RkOpsMevYskyXS5PJHfH2a5ekveC8Ca57eR1tkC3IGN/UISqIbv0DPxfgikNkHHt1VhUCWaq74AJTKMwVWKPoz3cTUefPSdILoxOGpuuXsvcjLcsXpTQb+90I0ZvJp0I8SoVmy9tO5f4bmXRVrzDiXN4TuUbGyfymUmTsn7xQfVyRnIlTYI+oEXeQLu0LNp25+m6b8ouQ="

    @Volatile
    private var initialized = false

    fun initialize() {
        if (initialized) return
        try {
            root.Root.init(INIT_KEY, false)
            initialized = true
            Log.i(TAG, "Root SDK initialized successfully, version: ${root.Root.Version}")
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to initialize Root SDK", e)
        }
    }

    fun encrypt(text: String): String {
        return try {
            root.Root.encrypt(text)
        } catch (e: Throwable) {
            Log.e(TAG, "encrypt failed", e)
            text
        }
    }

    fun decrypt(text: String): String {
        return try {
            root.Root.decrypt(text)
        } catch (e: Throwable) {
            Log.e(TAG, "decrypt failed", e)
            text
        }
    }

    fun getConfig(): String {
        initialize()
        return try {
            val configParams = root.ConfigParams()
            configParams.setLanguage(Locale.getDefault().language)
            configParams.setTimezone(getTimeZoneAbbreviation())
            configParams.setAppVersion("6.8.0")
            configParams.setSdkVersion(root.Root.Version)

            val deviceParams = root.DeviceParams()
            deviceParams.setOs("android")
            deviceParams.setOsVersion(Build.VERSION.RELEASE)
            deviceParams.setManufacturer(Build.MANUFACTURER)
            deviceParams.setModel(Build.MODEL)
            configParams.setDevice(deviceParams)

            // Generate a client ID (in production this would be persisted)
            configParams.setClientId(UUID.randomUUID().toString())

            val result = root.Root.getConfig("", configParams, null, null)
            Log.i(TAG, "getConfig returned ${result.length} chars")
            result
        } catch (e: Throwable) {
            Log.e(TAG, "getConfig failed", e)
            "{\"error\": \"${e.message}\"}"
        }
    }

    fun feedback(
        feedbackType: String,
        description: String = EMPTY,
        appVersion: String = EMPTY,
        email: String = EMPTY
    ) {
        initialize()
        try {
            val params = root.FeedbackParams()
            params.setFeedbackType(feedbackType)
            params.setDescription(description)
            params.setAppVersion(appVersion)
            params.setEmail(email)
            params.setOs("android")
            params.setLanguage(Locale.getDefault().language)
            root.Root.feedback("", params)
        } catch (e: Throwable) {
            Log.e(TAG, "feedback failed", e)
        }
    }

    fun startDiagnostics(): String {
        initialize()
        return try {
            val configParams = root.ConfigParams()
            configParams.setLanguage(Locale.getDefault().language)
            configParams.setAppVersion("6.8.0")
            configParams.setSdkVersion(root.Root.Version)
            root.Root.startDiagnostics("", configParams, "", "", "", null)
        } catch (e: Throwable) {
            Log.e(TAG, "startDiagnostics failed", e)
            "Error: ${e.message}"
        }
    }
}
