package com.raival.compose.file.explorer.screen.preferences.ui

import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.raival.compose.file.explorer.App.Companion.globalClass
import com.raival.compose.file.explorer.R
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SmbAuthCapability

@Composable
fun RemoteStorageContainer() {
    val prefs = globalClass.preferencesManager
    val context = LocalContext.current
    val biometricsAvailable = SmbAuthCapability.biometricsAvailable(context)
    val deviceSecure = SmbAuthCapability.deviceSecure(context)

    val supportingText = when {
        !deviceSecure -> stringResource(R.string.smb_use_biometrics_no_screen_lock)
        biometricsAvailable -> stringResource(R.string.smb_use_biometrics_desc)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
            stringResource(R.string.smb_use_biometrics_device_only)

        else -> stringResource(R.string.smb_use_biometrics_unavailable_legacy)
    }

    Container(title = stringResource(R.string.remote_storage)) {
        PreferenceItem(
            label = stringResource(R.string.smb_use_biometrics),
            supportingText = supportingText,
            icon = Icons.Rounded.Fingerprint,
            switchState = prefs.smbUseBiometrics,
            onSwitchChange = { prefs.smbUseBiometrics = it }
        )
    }
}
