package xyz.philei.ddnsupdater.ui.common

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import xyz.philei.ddnsupdater.R

@Composable
fun AppBarView(
    title: String,
    onBackNavClicked: () -> Unit = {},
) {
    val navigationIcon: (@Composable () -> Unit)? =
        {
            if (title.contains("Add") || title.contains("Update")) {
                IconButton(onClick = { onBackNavClicked() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colorResource(id = R.color.black)
                    )
                }
            } else {
                null
            }
        }

    TopAppBar(
        title = {
            Text(
                text = title,
                color = colorResource(id = R.color.black),
                modifier =
                    Modifier
                        .padding(start = 16.dp)
                        .heightIn(max = 48.dp)
            )
        },
        elevation = 3.dp,
        backgroundColor = MaterialTheme.colorScheme.surface,
        navigationIcon = navigationIcon
    )
}
