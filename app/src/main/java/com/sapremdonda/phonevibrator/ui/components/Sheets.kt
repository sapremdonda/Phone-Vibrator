package com.sapremdonda.phonevibrator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.ui.theme.App
import com.sapremdonda.phonevibrator.ui.theme.CapFontScale
import com.sapremdonda.phonevibrator.ui.theme.SheetShape
import com.sapremdonda.phonevibrator.ui.theme.Spacing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Slides the sheet down, then removes it and runs [after]. */
@OptIn(ExperimentalMaterial3Api::class)
class SheetCloser internal constructor(
    private val scope: CoroutineScope,
    private val state: SheetState,
    private val onDismiss: () -> Unit,
) {
    fun close(after: () -> Unit = {}) {
        scope.launch { state.hide() }.invokeOnCompletion {
            onDismiss()
            after()
        }
    }
}

/**
 * The one popup of the app: a bottom sheet with a drag handle, a title row
 * with an optional Done button, and a divider. As tall as its content;
 * long content scrolls inside.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSheet(
    title: String,
    onDismiss: () -> Unit,
    showDone: Boolean = false,
    content: @Composable ColumnScope.(SheetCloser) -> Unit,
) {
    val colors = App.colors
    val state = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.PartiallyExpanded))
    val scope = rememberCoroutineScope()
    val closer = remember(state, onDismiss) { SheetCloser(scope, state, onDismiss) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        shape = SheetShape,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.textTertiary.copy(alpha = 0.5f)) },
    ) {
        // The sheet is its own window, so the font cap has to be applied again here.
        CapFontScale {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = Spacing.screenSide, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (showDone) {
                        TextButton(onClick = { closer.close() }) {
                            Text(
                                text = stringResource(R.string.done),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary,
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = Dp.Hairline, color = colors.separator)
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.screenSide, vertical = 16.dp),
                ) {
                    content(closer)
                }
            }
        }
    }
}

/**
 * The AlertDialog replacement: a title, a message, a confirm button and a
 * dismiss button, in an AppSheet. [destructive] makes the confirm button red.
 */
@Composable
fun SheetDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = stringResource(R.string.cancel),
    destructive: Boolean = false,
) {
    AppSheet(title = title, onDismiss = onDismiss) { closer ->
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = App.colors.textSecondary,
        )
        Column(
            modifier = Modifier.padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (destructive) {
                DangerButton(confirmLabel, { closer.close(onConfirm) }, Modifier.fillMaxWidth())
            } else {
                PrimaryButton(confirmLabel, { closer.close(onConfirm) }, Modifier.fillMaxWidth())
            }
            SecondaryButton(dismissLabel, { closer.close() }, Modifier.fillMaxWidth())
        }
    }
}

/** "Are you sure?" before anything destructive, with a red confirm button. */
@Composable
fun ConfirmSheet(
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.are_you_sure),
) = SheetDialog(
    title = title,
    text = text,
    confirmLabel = confirmLabel,
    onConfirm = onConfirm,
    onDismiss = onDismiss,
    destructive = true,
)
