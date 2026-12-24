package org.example.travelingapp.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelingAppTheme


@Composable
fun TravelText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onBackground,
    textAlign: TextAlign? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val finalStyle = style.copy(
        fontSize = if (fontSize != TextUnit.Unspecified) fontSize else style.fontSize,
        fontWeight = fontWeight ?: style.fontWeight
    )
    Text(
        text = text,
        modifier = modifier,
        style = finalStyle,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}


@Composable
fun TravelText(
    @StringRes textRes: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onBackground,
    textAlign: TextAlign? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    TravelText(
        text = stringResource(textRes),
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}

@Preview(showBackground = true, name = "Text styles")
@Composable
private fun TravelTextPreview() {
    TravelingAppTheme {
        Column(
            modifier = Modifier.padding(Dimens.screenPadding)
        ) {
            TravelText(
                text = "Headline Medium",
                style = MaterialTheme.typography.headlineMedium
            )
            TravelText(
                text = "Title Large",
                style = MaterialTheme.typography.titleLarge
            )
            TravelText(
                text = "Body Large — the quick brown fox jumps over the lazy dog.",
                style = MaterialTheme.typography.bodyLarge
            )
            TravelText(
                text = "Body Medium — smaller support text.",
                style = MaterialTheme.typography.bodyMedium
            )
            TravelText(
                text = "Label Small caption",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
