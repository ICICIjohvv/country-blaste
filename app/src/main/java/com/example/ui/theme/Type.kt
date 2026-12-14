package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val BungeeFontFamily = FontFamily(
    Font(R.font.bungee, FontWeight.Normal)
)

val RubikFontFamily = FontFamily(
    Font(R.font.rubik, FontWeight.Normal),
    Font(R.font.rubik, FontWeight.Medium),
    Font(R.font.rubik, FontWeight.Bold)
)

val DevanagariFontFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold),
    Font(R.font.noto_sans_devanagari, FontWeight.ExtraBold)
)

fun displayFontFor(lang: String): FontFamily =
    if (lang == "hi") DevanagariFontFamily else BungeeFontFamily

fun bodyFontFor(lang: String): FontFamily =
    if (lang == "hi") DevanagariFontFamily else RubikFontFamily

fun appTypographyFor(lang: String): Typography {
    val display = displayFontFor(lang)
    val body = bodyFontFor(lang)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = display,
            fontWeight = if (lang == "hi") FontWeight.ExtraBold else FontWeight.Normal,
            fontSize = 46.sp,
            lineHeight = 50.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = if (lang == "hi") FontWeight.ExtraBold else FontWeight.Normal,
            fontSize = 26.sp,
            lineHeight = 30.sp
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp
        ),
        labelMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}
