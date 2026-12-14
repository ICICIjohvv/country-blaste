package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class BackgroundScene(val id: String) {
    SPACE("space"),
    CANDY("candy"),
    OCEAN("ocean"),
    NEON("neon"),
    SAKURA("sakura"),
    FOREST("forest")
}

enum class ThemeMode(val id: String) {
    AUTO("auto"),
    DARK("dark"),
    LIGHT("light")
}

data class CountryBlastPalette(
    val isDark: Boolean,
    val bg: Color,
    val sp1: Color,
    val sp2: Color,
    val ink: Color,
    val mute: Color,
    val line: Color,
    val glass: Color,
    val panel: Color,
    val panel2: Color,
    val btn1: Color,
    val btn2: Color,
    val btnShadow: Color,
    val btnInk: Color,
    val overlay: Color,
    val banner: Color,
    val switchOff: Color,
    val board: Color,
    val cellA: Color,
    val cellB: Color,
    val star: Color,
    val planet1: Color,
    val planet2: Color,
    val moon1: Color,
    val moon2: Color,
    val gold: Color,
    val gold2: Color,
    val goldText: Color,
    val logo2: Color,
    val textShadow: Color,
    val hot: Color,
    val ok: Color
)

private val BaseDark = CountryBlastPalette(
    isDark = true,
    bg = Color(0xFF0B1030),
    sp1 = Color(0xFF1D2B80),
    sp2 = Color(0xFF3B1C7A),
    ink = Color(0xFFF4F6FF),
    mute = Color(0xFF9AA6D8),
    line = Color(0x24FFFFFF),
    glass = Color(0x47000000),
    panel = Color(0xFF151E52),
    panel2 = Color(0xFF1F2A73),
    btn1 = Color(0xFF3243B0),
    btn2 = Color(0xFF222F85),
    btnShadow = Color(0xFF131B5A),
    btnInk = Color(0xFFF4F6FF),
    overlay = Color(0xF0080B24),
    banner = Color(0xFF070B24),
    switchOff = Color(0xFF2A3478),
    board = Color(0xFF0A1030),
    cellA = Color(0xFF111A42),
    cellB = Color(0xFF0E1638),
    star = Color(0xFFFFFFFF),
    planet1 = Color(0xFF7A5CFF),
    planet2 = Color(0xFF1B0F5C),
    moon1 = Color(0xFFE9ECFF),
    moon2 = Color(0xFF8D97C9),
    gold = Color(0xFFFFC83D),
    gold2 = Color(0xFFFF9F1C),
    goldText = Color(0xFFFFC83D),
    logo2 = Color(0xFFFFFFFF),
    textShadow = Color(0x8C000000),
    hot = Color(0xFFFF4D5E),
    ok = Color(0xFF38D996)
)

private val BaseLight = CountryBlastPalette(
    isDark = false,
    bg = Color(0xFFDCE6FF),
    sp1 = Color(0xFFAFC3FF),
    sp2 = Color(0xFFE3C8FF),
    ink = Color(0xFF151C55),
    mute = Color(0xFF4B5799),
    line = Color(0x33151C55),
    glass = Color(0x99FFFFFF),
    panel = Color(0xFFF5F8FF),
    panel2 = Color(0xFFE0E8FF),
    btn1 = Color(0xFF6B82F5),
    btn2 = Color(0xFF4A60DB),
    btnShadow = Color(0xFF2F3FA6),
    btnInk = Color(0xFFFFFFFF),
    overlay = Color(0xF2DCE6FF),
    banner = Color(0xFFC9D6FF),
    switchOff = Color(0xFFB7C3F5),
    board = Color(0xFFA7B8FF),
    cellA = Color(0xFF97AAF7),
    cellB = Color(0xFFA0B2FB),
    star = Color(0xFF5568C8),
    planet1 = Color(0xFFFFB86B),
    planet2 = Color(0xFFFF7AA2),
    moon1 = Color(0xFFFFFFFF),
    moon2 = Color(0xFFB9C4F0),
    gold = Color(0xFFFFC83D),
    gold2 = Color(0xFFFF9F1C),
    goldText = Color(0xFFA85F00),
    logo2 = Color(0xFF151C55),
    textShadow = Color(0x4D151C55),
    hot = Color(0xFFFF4D5E),
    ok = Color(0xFF38D996)
)

fun paletteFor(scene: BackgroundScene, dark: Boolean): CountryBlastPalette {
    val base = if (dark) BaseDark else BaseLight
    return when (scene) {
        BackgroundScene.SPACE -> base
        BackgroundScene.CANDY -> if (dark) {
            base.copy(bg = Color(0xFF3A1650), sp1 = Color(0xFFB02F86), sp2 = Color(0xFF5A3BD6))
        } else {
            base.copy(bg = Color(0xFFFFE3F1), sp1 = Color(0xFFFFB3D9), sp2 = Color(0xFFD9C2FF))
        }
        BackgroundScene.OCEAN -> if (dark) {
            base.copy(bg = Color(0xFF04203F), sp1 = Color(0xFF0A7FB0), sp2 = Color(0xFF0AA9A0))
        } else {
            base.copy(bg = Color(0xFFD6F3FF), sp1 = Color(0xFF8FD8FF), sp2 = Color(0xFFB8F5EA))
        }
        BackgroundScene.NEON -> if (dark) {
            base.copy(bg = Color(0xFF0A0613), sp1 = Color(0xFF5B00D6), sp2 = Color(0xFFD1007A))
        } else {
            base.copy(bg = Color(0xFFEEE6FF), sp1 = Color(0xFFC9A8FF), sp2 = Color(0xFFFFB3E6))
        }
        BackgroundScene.SAKURA -> if (dark) {
            base.copy(bg = Color(0xFF2A1030), sp1 = Color(0xFFB8407E), sp2 = Color(0xFF6B3FA0))
        } else {
            base.copy(bg = Color(0xFFFFE9EF), sp1 = Color(0xFFFFC2D6), sp2 = Color(0xFFFFD9B8))
        }
        BackgroundScene.FOREST -> if (dark) {
            base.copy(bg = Color(0xFF06261A), sp1 = Color(0xFF0E7A4B), sp2 = Color(0xFF5C8F2A))
        } else {
            base.copy(bg = Color(0xFFE4F8DC), sp1 = Color(0xFFA8E6A0), sp2 = Color(0xFFF4F0A8))
        }
    }
}
