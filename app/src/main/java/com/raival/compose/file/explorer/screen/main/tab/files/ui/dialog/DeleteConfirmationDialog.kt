package com.raival.compose.file.explorer.screen.main.tab.files.ui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.raival.compose.file.explorer.App.Companion.globalClass
import com.raival.compose.file.explorer.R
import com.raival.compose.file.explorer.common.ui.CheckableText
import com.raival.compose.file.explorer.common.ui.Space
import com.raival.compose.file.explorer.screen.main.tab.files.FilesTab
import com.raival.compose.file.explorer.screen.main.tab.files.holder.SavedSmbConnectionHolder
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SmbSavedConnectionManager
import com.raival.compose.file.explorer.screen.main.tab.files.task.CopyTask
import com.raival.compose.file.explorer.screen.main.tab.files.task.CopyTaskParameters
import com.raival.compose.file.explorer.screen.main.tab.files.task.DeleteTask
import com.raival.compose.file.explorer.screen.main.tab.files.task.DeleteTaskParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DeleteConfirmationDialog(
    show: Boolean,
    tab: FilesTab,
    onDismissRequest: () -> Unit
) {
    if (show) {
        val preferencesManager = globalClass.preferencesManager

        var moveToRecycleBin by remember {
            mutableStateOf(preferencesManager.moveToRecycleBin)
        }
        var showRememberChoice by remember {
            mutableStateOf(false)
        }
        var rememberChoice by remember {
            mutableStateOf(false)
        }

        val targetFiles by remember(tab.id, tab.activeFolder.uniquePath) {
            mutableStateOf(tab.selectedFiles.map { it.value }.toList())
        }
        val savedSmbConnections = targetFiles.filterIsInstance<SavedSmbConnectionHolder>()
            .map { it.connection }
        val filesToDelete = targetFiles.filterNot { it is SavedSmbConnectionHolder }
        val hasNonSavedFiles = filesToDelete.isNotEmpty()
        val onlySavedSmb = savedSmbConnections.isNotEmpty() && !hasNonSavedFiles

        val bottomOptionsBarState = tab.bottomOptionsBarState.collectAsState()

        AlertDialog(
            onDismissRequest = { onDismissRequest() },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDismissRequest()
                        tab.unselectAllFiles()
                        if (showRememberChoice && rememberChoice) {
                            preferencesManager.moveToRecycleBin =
                                moveToRecycleBin
                        }
                        if (savedSmbConnections.isNotEmpty()) {
                            preferencesManager.deleteSavedSmbConnections(savedSmbConnections)
                            tab.scope.launch {
                                SmbSavedConnectionManager.delete(savedSmbConnections)
                                withContext(Dispatchers.Main) {
                                    tab.reloadFiles()
                                }
                            }
                        }
                        if (filesToDelete.isNotEmpty()) tab.scope.launch {
                            if (!bottomOptionsBarState.value.showEmptyRecycleBinButton && moveToRecycleBin) {
                                globalClass.recycleBinDir.createSubFolder(
                                    System.currentTimeMillis().toString()
                                ) { newDir ->
                                    if (newDir != null) {
                                        globalClass.taskManager.addTaskAndRun(
                                            CopyTask(filesToDelete, true),
                                            CopyTaskParameters(
                                                newDir
                                            )
                                        )
                                    } else {
                                        globalClass.showMsg(globalClass.getString(R.string.unable_to_move_to_recycle_bin))
                                    }
                                }
                            } else {
                                globalClass.taskManager.addTaskAndRun(
                                    DeleteTask(filesToDelete),
                                    DeleteTaskParameters()
                                )
                            }
                        }
                    }
                ) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDismissRequest()
                    }
                ) { Text(stringResource(R.string.dismiss)) }
            },
            title = {
                Text(
                    text = if (onlySavedSmb) {
                        stringResource(
                            if (savedSmbConnections.size > 1) {
                                R.string.delete_smb_connections_title
                            } else {
                                R.string.delete_smb_connection_title
                            }
                        )
                    } else {
                        stringResource(R.string.delete_confirmation)
                    }
                )
            },
            text = {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        text = if (onlySavedSmb) {
                            stringResource(
                                if (savedSmbConnections.size > 1) {
                                    R.string.delete_smb_connections_message
                                } else {
                                    R.string.delete_smb_connection_message
                                }
                            )
                        } else {
                            stringResource(R.string.delete_confirmation_message)
                        }
                    )

                    if (!bottomOptionsBarState.value.showEmptyRecycleBinButton && hasNonSavedFiles) {
                        Space(size = 8.dp)

                        CheckableText(
                            modifier = Modifier.fillMaxWidth(),
                            checked = moveToRecycleBin,
                            onCheckedChange = {
                                moveToRecycleBin = it
                                showRememberChoice = true
                            },
                            text = {
                                Text(
                                    modifier = Modifier.alpha(0.7f),
                                    text = stringResource(R.string.move_to_recycle_bin)
                                )
                            }
                        )

                        if (showRememberChoice) {
                            Space(size = 4.dp)
                            CheckableText(
                                modifier = Modifier.fillMaxWidth(),
                                checked = rememberChoice,
                                onCheckedChange = { rememberChoice = it },
                                text = {
                                    Text(
                                        modifier = Modifier.alpha(0.6f),
                                        text = stringResource(R.string.remember_this_choice)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        )
    }
}