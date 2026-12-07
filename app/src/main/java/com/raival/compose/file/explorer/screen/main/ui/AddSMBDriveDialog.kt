package com.raival.compose.file.explorer.screen.main.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.raival.compose.file.explorer.App.Companion.globalClass
import com.raival.compose.file.explorer.R
import com.raival.compose.file.explorer.common.ui.Space
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SavedSmbConnection
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SmbSaveResult
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SmbSavedConnectionManager
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SmbVersion
import com.raival.compose.file.explorer.screen.main.tab.files.smb.findFragmentActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSMBDriveDialog(
    show: Boolean,
    onDismiss: () -> Unit = {}
) {
    if (!show) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainActivityManager = globalClass.mainActivityManager
    val mainActivityState by mainActivityManager.state.collectAsState()
    val savedConnection = mainActivityState.smbSavedConnection
    val isEditing = remember { savedConnection != null }
    var host by remember { mutableStateOf(savedConnection?.host ?: mainActivityState.smbDefaultHost) }
    var portText by remember { mutableStateOf(savedConnection?.port?.toString() ?: mainActivityState.smbDefaultPort) }
    var username by remember { mutableStateOf(savedConnection?.username ?: "") }
    var password by remember { mutableStateOf("") }
    var anonymous by remember { mutableStateOf(savedConnection?.anonymous ?: false) }
    var showMore by remember { mutableStateOf(savedConnection != null) }
    var domain by remember { mutableStateOf(savedConnection?.domain ?: "") }

    val smbAutoText = stringResource(R.string.smb_auto)
    val smb1Text = stringResource(R.string.smb_1)
    val smb2Text = stringResource(R.string.smb_2)

    var smbVersion by remember { mutableStateOf(savedConnection?.version ?: SmbVersion.AUTO) }
    val smbVersions = listOf(SmbVersion.AUTO, SmbVersion.SMB1, SmbVersion.SMB2)
    val smbVersionLabel = when (smbVersion) {
        SmbVersion.AUTO -> smbAutoText
        SmbVersion.SMB1 -> smb1Text
        SmbVersion.SMB2 -> smb2Text
    }

    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        )  {
            Column(modifier = Modifier.padding(16.dp)) {
                Column {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(
                            if (isEditing) R.string.edit_smb_storage else R.string.smb_storage
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Space(8.dp)
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text(stringResource(R.string.host)) },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (showMore) {
                    OutlinedTextField(
                        value = portText,
                        onValueChange = { newValue ->
                            if (newValue.all { it.isDigit() }) {
                                portText = newValue
                            }
                        },
                        label = { Text(stringResource(R.string.port)) },
                        placeholder = { Text("445") },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.username)) },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !anonymous
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(6.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !anonymous,
                    supportingText = if (isEditing && !anonymous) {
                        { Text(stringResource(R.string.smb_password_unchanged_hint)) }
                    } else {
                        null
                    }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Checkbox(
                        checked = anonymous,
                        onCheckedChange = {
                            anonymous = it
                            if (it) { username = ""; password = "" }
                        }
                    )
                    Text(text = stringResource(R.string.anonymous))
                }

                TextButton(onClick = { showMore = !showMore }) {
                    Text(if (showMore) stringResource(R.string.see_less) else stringResource(R.string.see_more))
                }

                if (showMore) {
                    OutlinedTextField(
                        value = domain,
                        onValueChange = { domain = it },
                        label = { Text(stringResource(R.string.domain)) },
                        placeholder = { Text(stringResource(R.string.optional)) },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = smbVersionLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.version)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            shape = RoundedCornerShape(6.dp),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                errorIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            smbVersions.forEach { version ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (version) {
                                                SmbVersion.AUTO -> smbAutoText
                                                SmbVersion.SMB1 -> smb1Text
                                                SmbVersion.SMB2 -> smb2Text
                                            }
                                        )
                                    },
                                    onClick = {
                                        smbVersion = version
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        scope.launch {
                            val connection = SavedSmbConnection(
                                host = host.trim(),
                                port = portText.toIntOrNull(),
                                username = if (anonymous) "" else username.trim(),
                                anonymous = anonymous,
                                domain = domain.trim(),
                                version = smbVersion,
                                id = savedConnection?.id.orEmpty()
                            )
                            val activity = context.findFragmentActivity()
                            val result = if (activity != null) {
                                SmbSavedConnectionManager.save(
                                    activity = activity,
                                    connection = connection,
                                    password = password,
                                    original = savedConnection
                                )
                            } else {
                                SmbSaveResult(
                                    connection = globalClass.preferencesManager.saveSmbConnection(
                                        connection = connection,
                                        original = savedConnection
                                    ),
                                    passwordStored = false
                                )
                            }
                            mainActivityManager.toggleAddSMBDriveDialog(
                                show = true,
                                savedConnection = result.connection
                            )
                            val passwordNotStored = !anonymous &&
                                    password.isNotBlank() &&
                                    !result.passwordStored
                            Toast.makeText(
                                context,
                                context.getString(
                                    if (passwordNotStored) {
                                        R.string.smb_password_not_stored
                                    } else {
                                        R.string.smb_connection_saved
                                    }
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                            mainActivityManager.resumeActiveTab()
                        }
                    },
                    enabled = host.isNotBlank() && (anonymous || username.isNotBlank()),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            CoroutineScope(Dispatchers.IO).launch {
                                val smb1Port = portText.toIntOrNull() ?: 139
                                val smb2Port = portText.toIntOrNull() ?: 445

                                val success = when (smbVersion) {
                                    SmbVersion.SMB1 -> mainActivityManager.addSmb1Drive(host.trim(), smb1Port, username, password, anonymous, domain, context)
                                    SmbVersion.SMB2 -> mainActivityManager.addSmbDrive(host.trim(), smb2Port, username, password, anonymous, domain, context)
                                    SmbVersion.AUTO -> mainActivityManager.addSmbDrive(host.trim(), smb2Port, username, password, anonymous, domain, context)
                                            || mainActivityManager.addSmb1Drive(host.trim(), smb1Port, username, password, anonymous, domain, context)
                                }

                                withContext(Dispatchers.Main) {
                                    if (success) {
                                        onDismiss()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.cant_connect_smb),
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        },
                        enabled = host.isNotBlank() && (anonymous || (username.isNotBlank() && password.isNotBlank())),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.connect),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}