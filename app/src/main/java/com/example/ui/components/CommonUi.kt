package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BungeeFontFamily
import com.example.ui.theme.LocalCountryBlastPalette
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@Composable
fun CountryBlastLogo(
    fontSize: TextUnit = 42.sp,
    modifier: Modifier = Modifier
) {
    val palette = LocalCountryBlastPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "COUNTRY",
            style = TextStyle(
                fontFamily = BungeeFontFamily,
                fontSize = fontSize,
                lineHeight = fontSize * 0.95f,
                color = palette.goldText,
                shadow = Shadow(
                    color = palette.textShadow,
                    offset = Offset(0f, 8f),
                    blurRadius = 18f
                )
            ),
            textAlign = TextAlign.Center
        )
        Text(
            text = "BLAST",
            style = TextStyle(
                fontFamily = BungeeFontFamily,
                fontSize = fontSize,
                lineHeight = fontSize * 0.95f,
                color = palette.logo2,
                shadow = Shadow(
                    color = palette.textShadow,
                    offset = Offset(0f, 8f),
                    blurRadius = 18f
                )
            ),
            textAlign = TextAlign.Center
        )
    }
}

enum class GameButtonStyle { GOLD, GREEN, PRIMARY, GHOST }

@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GameButtonStyle = GameButtonStyle.PRIMARY,
    subtitle: String? = null,
    enabled: Boolean = true,
    fontSize: TextUnit = 16.sp,
    lang: String = "en",
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    testTag: String? = null
) {
    val palette = LocalCountryBlastPalette.current
    val shape = RoundedCornerShape(16.dp)

    val brush = when (style) {
        GameButtonStyle.GOLD -> Brush.verticalGradient(listOf(palette.gold, palette.gold2))
        GameButtonStyle.GREEN -> Brush.verticalGradient(listOf(Color(0xFF45E8A6), Color(0xFF1FB97B)))
        GameButtonStyle.PRIMARY -> Brush.verticalGradient(listOf(palette.btn1, palette.btn2))
        GameButtonStyle.GHOST -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    val contentColor = when (style) {
        GameButtonStyle.GOLD -> Color(0xFF1A1200)
        GameButtonStyle.GREEN -> Color(0xFF03281A)
        GameButtonStyle.PRIMARY -> palette.btnInk
        GameButtonStyle.GHOST -> palette.mute
    }
    val borderColor = when (style) {
        GameButtonStyle.GOLD -> Color(0xFFFFE08A)
        GameButtonStyle.GREEN -> Color(0xFF9FF5D2)
        GameButtonStyle.PRIMARY -> palette.line
        GameButtonStyle.GHOST -> palette.line
    }
    val elevation = if (style == GameButtonStyle.GHOST) 0.dp else 4.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .shadow(elevation, shape)
            .clip(shape)
            .background(brush)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                color = contentColor.copy(alpha = if (enabled) 1f else 0.5f),
                fontFamily = displayFontFor(lang),
                fontWeight = if (lang == "hi") FontWeight.ExtraBold else FontWeight.Normal,
                fontSize = fontSize,
                textAlign = TextAlign.Center
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = contentColor.copy(alpha = 0.85f),
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    testTag: String? = null
) {
    val palette = LocalCountryBlastPalette.current
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .size(size)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(palette.btn1, palette.btn2)))
            .border(1.dp, palette.line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.btnInk,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun AdBannerBar(
    adLabel: String,
    bannerText: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalCountryBlastPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.banner)
            .navigationBarsPadding(),
        color = palette.banner
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.line)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, palette.mute.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = adLabel,
                        color = palette.bg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(palette.mute)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = bannerText,
                        color = palette.mute,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
