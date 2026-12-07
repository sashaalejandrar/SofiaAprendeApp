package site.mannysys.sofiaaprende.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Purple Nebula × Aurora — paleta del kit Aprender (acento rosa/menta).
object Brand {
    val Bg = Color(0xFF090617)
    val BgDeep = Color(0xFF070412)
    val Surface = Color(0xFF100B22)
    val SurfaceHi = Color(0xFF1A1233)
    val Violet = Color(0xFF8C42EF)
    val VioletSoft = Color(0xFFB57CFF)
    val Magenta = Color(0xFFEB5FE8)
    val Pink = Color(0xFFFF668A)
    val Cyan = Color(0xFF4EDDEF)
    val Gold = Color(0xFFFFC857)
    val Green = Color(0xFF36D6A0)
    val Mint = Color(0xFF7CF5C8)
    val Red = Color(0xFFFF668A)
    val Text = Color(0xFFF7F2FF)
    val Muted = Color(0xFFB8AECF)
    val Border = Color(0xFF2A1F4D)
}

private val scheme = darkColorScheme(
    primary = Brand.Violet,
    onPrimary = Brand.Text,
    secondary = Brand.Cyan,
    onSecondary = Brand.BgDeep,
    tertiary = Brand.Magenta,
    background = Brand.Bg,
    onBackground = Brand.Text,
    surface = Brand.Surface,
    onSurface = Brand.Text,
    surfaceVariant = Brand.SurfaceHi,
    onSurfaceVariant = Brand.Muted,
    error = Brand.Red,
    outline = Brand.Border,
)

private val typo = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Brand.Text),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Brand.Text),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Brand.Text),
    bodyLarge = TextStyle(fontSize = 14.sp, color = Brand.Text),
    bodyMedium = TextStyle(fontSize = 13.sp, color = Brand.Muted),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.8.sp, color = Brand.Muted),
)

@Composable
fun SofiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typo, content = content)
}
