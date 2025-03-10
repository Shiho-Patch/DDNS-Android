package xyz.philei.ddnsupdater.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import xyz.philei.ddnsupdater.R

/**
 * AboutScreen is the screen that displays information about the app.
 * @param onDismiss The callback to be invoked when the dialog is dismissed.
 */
@Composable
fun AboutScreen(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val appVersion = packageInfo.versionName
    val repoUrl = stringResource(R.string.repo)
    val authorWebsiteUrl = stringResource(R.string.author_website)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.about_app_title)) },
        text = {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(rememberScrollState())
            ) {
                AboutItem(
                    title = stringResource(R.string.app_name),
                    content = stringResource(R.string.app_description)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                appVersion?.let {
                    AboutItem(
                        title = stringResource(R.string.version),
                        content = it
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                AboutItem(
                    title = stringResource(R.string.source_code),
                    content = stringResource(R.string.repo),
                    onClick = { openUrl(context, repoUrl) }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                AboutItem(
                    title = stringResource(R.string.author),
                    content = stringResource(R.string.author_name),
                    onClick = { }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

/**
 * AboutItem is a composable that displays a single item in the about screen.
 * @param title The title of the item.
 * @param content The content of the item.
 * @param onClick The callback to be invoked when the item is clicked.
 */
@Composable
fun AboutItem(
    title: String,
    content: String,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = onClick != null) { onClick?.invoke() }
                .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.padding(2.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1
        )
    }
}

/**
 * Opens a URL in the default browser.
 * @param context The context of the activity.
 * @param url The URL to open.
 */
fun openUrl(
    context: Context,
    url: String,
) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}
