package com.raival.compose.file.explorer.screen.main.tab.files.smb

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import com.raival.compose.file.explorer.App.Companion.globalClass

object SmbAuthCapability {
    fun biometricsAvailable(context: Context): Boolean =
        BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS

    fun deviceSecure(context: Context): Boolean =
        (context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager)
            .isDeviceSecure

    fun canUseSecureStorage(context: Context): Boolean {
        val biometrics = globalClass.preferencesManager.smbUseBiometrics &&
                biometricsAvailable(context)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            biometrics || deviceSecure(context)
        } else {
            biometrics
        }
    }

    fun allowedAuthenticators(context: Context): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return BiometricManager.Authenticators.BIOMETRIC_STRONG
        }

        val biometrics = globalClass.preferencesManager.smbUseBiometrics &&
                biometricsAvailable(context)
        val device = deviceSecure(context)

        return when {
            biometrics && device ->
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL

            biometrics -> BiometricManager.Authenticators.BIOMETRIC_STRONG
            device -> BiometricManager.Authenticators.DEVICE_CREDENTIAL
            else -> BiometricManager.Authenticators.BIOMETRIC_STRONG
        }
    }
}
