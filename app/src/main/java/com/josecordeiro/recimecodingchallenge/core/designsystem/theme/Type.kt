package com.josecordeiro.recimecodingchallenge.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.josecordeiro.recimecodingchallenge.R

private val DisplayFontFamily = FontFamily(Font(R.font.nunito_bold, FontWeight.Bold))
private val BodyFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold)
)

private fun displayStyle(size: Int, lineHeight: Int) = TextStyle(
    fontFamily = DisplayFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = lineHeight.sp
)

private fun bodyStyle(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = BodyFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp
)

internal val ReciMeTypography = Typography(
    headlineLarge = displayStyle(size = 32, lineHeight = 40),
    headlineMedium = displayStyle(size = 28, lineHeight = 36),
    headlineSmall = displayStyle(size = 24, lineHeight = 32),
    titleLarge = displayStyle(size = 22, lineHeight = 28),
    titleMedium = displayStyle(size = 16, lineHeight = 22),
    bodyLarge = bodyStyle(size = 16, lineHeight = 24),
    bodyMedium = bodyStyle(size = 14, lineHeight = 20),
    labelLarge = bodyStyle(size = 14, lineHeight = 20, weight = FontWeight.Medium),
    labelMedium = bodyStyle(size = 12, lineHeight = 16, weight = FontWeight.Medium),
    labelSmall = bodyStyle(size = 11, lineHeight = 16, weight = FontWeight.SemiBold)
)
