package com.josecordeiro.recimecodingchallenge.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    MessageState(
        icon = painterResource(R.drawable.ic_search),
        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
        iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = title,
        message = message,
        modifier = modifier,
        action = if (actionLabel != null && onAction != null) {
            { OutlinedButton(onClick = onAction) { Text(text = actionLabel) } }
        } else {
            null
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    ReciMeTheme {
        Surface {
            EmptyState(
                title = "No recipes match",
                message = "Nothing for \"chicken\" with these filters.",
                actionLabel = "Clear filters",
                onAction = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStateWithoutActionPreview() {
    ReciMeTheme {
        Surface {
            EmptyState(title = "No recipes yet", message = "New recipes will show up here.")
        }
    }
}
