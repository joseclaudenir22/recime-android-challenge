package com.josecordeiro.recimecodingchallenge.core.designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme

@Composable
fun ErrorState(title: String, message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    MessageState(
        icon = painterResource(R.drawable.ic_error_outline),
        iconContainerColor = MaterialTheme.colorScheme.errorContainer,
        iconContentColor = MaterialTheme.colorScheme.onErrorContainer,
        title = title,
        message = message,
        modifier = modifier,
        action = onRetry?.let { retry -> { RetryButton(onClick = retry) } }
    )
}

@Composable
private fun RetryButton(onClick: () -> Unit) {
    Button(onClick = onClick, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
        Icon(
            painter = painterResource(R.drawable.ic_refresh),
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
        Text(text = stringResource(R.string.error_retry))
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    ReciMeTheme {
        Surface {
            ErrorState(
                title = "No connection",
                message = "We couldn't load recipes. Check your internet connection and try again.",
                onRetry = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStateWithoutRetryPreview() {
    ReciMeTheme {
        Surface {
            ErrorState(title = "Something's off on our side", message = "Please come back later.")
        }
    }
}
