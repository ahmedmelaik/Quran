package com.quran.labs.androidquran.common.ui.core

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.quran.mobile.common.ui.core.R

/** Noto Kufi Arabic for the languages written in Arabic letters, Ubuntu for the rest. */
val ArabicFont = FontFamily(
  Font(R.font.noto_kufi_arabic_regular, FontWeight.Normal),
  Font(R.font.noto_kufi_arabic_medium, FontWeight.Medium),
  Font(R.font.noto_kufi_arabic_bold, FontWeight.Bold)
)

val LatinFont = FontFamily(
  Font(R.font.ubuntu_regular, FontWeight.Normal),
  Font(R.font.ubuntu_medium, FontWeight.Medium),
  Font(R.font.ubuntu_bold, FontWeight.Bold)
)

val ArabicTypography = appTypography(ArabicFont)
val LatinTypography = appTypography(LatinFont)
val AppTypography = appTypography(FontFamily.Default)

private fun appTypography(font: FontFamily) = Typography(
  labelLarge = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.1.sp,
      lineHeight = 20.sp,
      fontSize = 14.sp
  ),
  labelMedium = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.5.sp,
      lineHeight = 16.sp,
      fontSize = 12.sp
  ),
  labelSmall = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.5.sp,
      lineHeight = 16.sp,
      fontSize = 11.sp
  ),
  bodyLarge = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.5.sp,
      lineHeight = 24.sp,
      fontSize = 16.sp
  ),
  bodyMedium = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.25.sp,
      lineHeight = 20.sp,
      fontSize = 14.sp
  ),
  bodySmall = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.4.sp,
      lineHeight = 16.sp,
      fontSize = 12.sp
  ),
  headlineLarge = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.sp,
      lineHeight = 40.sp,
      fontSize = 32.sp
  ),
  headlineMedium = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.sp,
      lineHeight = 36.sp,
      fontSize = 28.sp
  ),
  headlineSmall = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.sp,
      lineHeight = 32.sp,
      fontSize = 24.sp
  ),
  displayLarge = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = (-0.25).sp,
      lineHeight = 64.sp,
      fontSize = 57.sp
  ),
  displayMedium = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.sp,
      lineHeight = 52.sp,
      fontSize = 45.sp
  ),
  displaySmall = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.sp,
      lineHeight = 44.sp,
      fontSize = 36.sp
  ),
  titleLarge = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.W400,
      letterSpacing = 0.sp,
      lineHeight = 28.sp,
      fontSize = 22.sp
  ),
  titleMedium = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.15.sp,
      lineHeight = 24.sp,
      fontSize = 16.sp
  ),
  titleSmall = TextStyle(
      fontFamily = font,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.1.sp,
      lineHeight = 20.sp,
      fontSize = 14.sp
  ),
)
