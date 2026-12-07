package com.raival.compose.file.explorer.screen.main.tab.files.ui.dialog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.raival.compose.file.explorer.App.Companion.globalClass
import com.raival.compose.file.explorer.R
import com.raival.compose.file.explorer.common.ui.BottomSheetDialog
import com.raival.compose.file.explorer.common.ui.Space
import com.raival.compose.file.explorer.screen.main.tab.files.FilesTab
import com.raival.compose.file.explorer.screen.main.tab.files.holder.SavedSmbConnectionHolder
import com.raival.compose.file.explorer.screen.main.tab.files.ui.FileIcon
import com.raival.compose.file.explorer.screen.main.tab.files.ui.ItemRow

@Composable
fun SavedSmbOptionsDialog(
    show: Boolean,
    tab: FilesTab,
    onDismissRequest: () -> Unit
) {
    if (!show) return

    val target = tab.targetFile as? SavedSmbConnectionHolder ?: return
    val selected = tab.selectedFiles.values.filterIsInstance<SavedSmbConnectionHolder>()
    if (selected.isEmpty()) return

    val singleSelection =
        selected.size == 1 && selected.first().connection.id == target.connection.id

    BottomSheetDialog(onDismissRequest = onDismissRequest) {
        ItemRow(
            title = target.displayName,
            subtitle = if (target.connection.anonymous) {
                stringResource(R.string.anonymous)
            } else {
                target.connection.username
            },
            ignoreSizePreferences = true,
            icon = {
                FileIcon(
                    contentHolder = target,
                    ignoreSizePreferences = true
                )
            }
        )

        Space(size = 6.dp)
        HorizontalDivider()
        Space(size = 6.dp)

        if (singleSelection) {
            FileOption(
                Icons.Rounded.Edit,
                stringResource(R.string.edit_smb_connection)
            ) {
                onDismissRequest()
                tab.unselectAllFiles()
                globalClass.mainActivityManager.toggleAddSMBDriveDialog(
                    show = true,
                    savedConnection = target.connection
                )
            }
        }

        FileOption(
            Icons.Rounded.Delete,
            stringResource(
                if (selected.size > 1) {
                    R.string.delete_smb_connections
                } else {
                    R.string.delete_smb_connection
                }
            ),
            highlight = MaterialTheme.colorScheme.error
        ) {
            onDismissRequest()
            tab.toggleDeleteConfirmationDialog(true)
        }
    }
}
