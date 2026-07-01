package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class GameTheme(
    val id: Int,
    val name: String,
    val isDark: Boolean,
    val bg: Color,
    val text: Color,
    val label: Color,
    val score: Color,
    val primary: Color,
    val card: Color,
    val cardBorder: Color,
    val badgeBg: Color,
    val activeBg: Color,
    val lightGlow: Color
)

object GameThemes {
    val presets = listOf(
        // 1. Quantum Violet (Default Dark)
        GameTheme(
            id = 0,
            name = "Quantum Violet",
            isDark = true,
            bg = Color(0xFF0C0721),
            text = Color(0xFFF3EDF7),
            label = Color(0xFF9E91E2),
            score = Color(0xFFD0BCFF),
            primary = Color(0xFF8A6FFF),
            card = Color(0xFF161033),
            cardBorder = Color(0xFF2C225F),
            badgeBg = Color(0xFF251A52),
            activeBg = Color(0xFF3B2E75),
            lightGlow = Color(0xFFD0BCFF)
        ),
        // 2. Obsidian Void (Deep Dark)
        GameTheme(
            id = 1,
            name = "Obsidian Void",
            isDark = true,
            bg = Color(0xFF030712),
            text = Color(0xFFE5E7EB),
            label = Color(0xFF9CA3AF),
            score = Color(0xFFF9FAFB),
            primary = Color(0xFF3B82F6),
            card = Color(0xFF111827),
            cardBorder = Color(0xFF1F2937),
            badgeBg = Color(0xFF1F2937),
            activeBg = Color(0xFF374151),
            lightGlow = Color(0xFF60A5FA)
        ),
        // 3. Neon Cyber (Cyberpunk)
        GameTheme(
            id = 2,
            name = "Neon Cyber",
            isDark = true,
            bg = Color(0xFF0F0014),
            text = Color(0xFF00FFFF),
            label = Color(0xFFFF00FF),
            score = Color(0xFFFFFFFF),
            primary = Color(0xFFFF00FF),
            card = Color(0xFF1E0129),
            cardBorder = Color(0xFFFF00FF),
            badgeBg = Color(0xFF2C003E),
            activeBg = Color(0xFF4B0069),
            lightGlow = Color(0xFF00FFFF)
        ),
        // 4. Solar Flare (Orange)
        GameTheme(
            id = 3,
            name = "Solar Flare",
            isDark = true,
            bg = Color(0xFF1A0B00),
            text = Color(0xFFFFEBD6),
            label = Color(0xFFFF8C00),
            score = Color(0xFFFFD700),
            primary = Color(0xFFE65100),
            card = Color(0xFF2E1500),
            cardBorder = Color(0xFFFF5722),
            badgeBg = Color(0xFF3E1C00),
            activeBg = Color(0xFF5D2B00),
            lightGlow = Color(0xFFFFB300)
        ),
        // 5. Emerald Matrix (Hacker Green)
        GameTheme(
            id = 4,
            name = "Emerald Matrix",
            isDark = true,
            bg = Color(0xFF000F05),
            text = Color(0xFFE0FFE5),
            label = Color(0xFF00FF41),
            score = Color(0xFF00FF66),
            primary = Color(0xFF008F11),
            card = Color(0xFF001F0A),
            cardBorder = Color(0xFF00FF41),
            badgeBg = Color(0xFF00290D),
            activeBg = Color(0xFF004D18),
            lightGlow = Color(0xFF00FF41)
        ),
        // 6. Crimson Horizon (Deep Red)
        GameTheme(
            id = 5,
            name = "Crimson Horizon",
            isDark = true,
            bg = Color(0xFF150000),
            text = Color(0xFFFFEBEB),
            label = Color(0xFFFF3333),
            score = Color(0xFFFF5252),
            primary = Color(0xFFB71C1C),
            card = Color(0xFF2D0404),
            cardBorder = Color(0xFFD32F2F),
            badgeBg = Color(0xFF3D0606),
            activeBg = Color(0xFF5D0B0B),
            lightGlow = Color(0xFFFF5252)
        ),
        // 7. Frozen Tundra (Slate Blue)
        GameTheme(
            id = 6,
            name = "Frozen Tundra",
            isDark = false,
            bg = Color(0xFFF0F4F8),
            text = Color(0xFF102A43),
            label = Color(0xFF486581),
            score = Color(0xFF102A43),
            primary = Color(0xFF334E68),
            card = Color(0xFFD9E2EC),
            cardBorder = Color(0xFFBCCCDC),
            badgeBg = Color(0xFFBAC7D5),
            activeBg = Color(0xFF9FB3C8),
            lightGlow = Color(0xFF627D98)
        ),
        // 8. Vaporwave (Teal/Pink)
        GameTheme(
            id = 7,
            name = "Vaporwave",
            isDark = true,
            bg = Color(0xFF1B1931),
            text = Color(0xFFE9B3FF),
            label = Color(0xFF27FDF5),
            score = Color(0xFFFF55BB),
            primary = Color(0xFFFF55BB),
            card = Color(0xFF2A2649),
            cardBorder = Color(0xFF27FDF5),
            badgeBg = Color(0xFF342E5C),
            activeBg = Color(0xFF4D4486),
            lightGlow = Color(0xFF27FDF5)
        ),
        // 9. Acid Lime (High Contrast)
        GameTheme(
            id = 8,
            name = "Acid Lime",
            isDark = true,
            bg = Color(0xFF121600),
            text = Color(0xFFEAF5C1),
            label = Color(0xFFCDFF00),
            score = Color(0xFFCDFF00),
            primary = Color(0xFF7E9D00),
            card = Color(0xFF1E2400),
            cardBorder = Color(0xFFCDFF00),
            badgeBg = Color(0xFF2A3300),
            activeBg = Color(0xFF455400),
            lightGlow = Color(0xFFCDFF00)
        ),
        // 10. Sakura Dream (Light Pastel)
        GameTheme(
            id = 9,
            name = "Sakura Dream",
            isDark = false,
            bg = Color(0xFFFFF0F5),
            text = Color(0xFF4A1525),
            label = Color(0xFFB03060),
            score = Color(0xFF4A1525),
            primary = Color(0xFFDB7093),
            card = Color(0xFFFFD1DC),
            cardBorder = Color(0xFFFFB7C5),
            badgeBg = Color(0xFFFFC0CB),
            activeBg = Color(0xFFFF9EAF),
            lightGlow = Color(0xFFDB7093)
        ),
        // 11. Gold Standard (Luxury)
        GameTheme(
            id = 10,
            name = "Gold Standard",
            isDark = true,
            bg = Color(0xFF121100),
            text = Color(0xFFFFFDD0),
            label = Color(0xFFFFD700),
            score = Color(0xFFFFDF00),
            primary = Color(0xFFD4AF37),
            card = Color(0xFF232100),
            cardBorder = Color(0xFFD4AF37),
            badgeBg = Color(0xFF302D00),
            activeBg = Color(0xFF4B4600),
            lightGlow = Color(0xFFFFD700)
        ),
        // 12. Rust Punk (Steampunk)
        GameTheme(
            id = 11,
            name = "Rust Punk",
            isDark = true,
            bg = Color(0xFF1C1310),
            text = Color(0xFFF5E6E1),
            label = Color(0xFFD2691E),
            score = Color(0xFFE9967A),
            primary = Color(0xFFA0522D),
            card = Color(0xFF2D1E19),
            cardBorder = Color(0xFF8B4513),
            badgeBg = Color(0xFF3D2922),
            activeBg = Color(0xFF5C3E33),
            lightGlow = Color(0xFFE9967A)
        ),
        // 13. Sapphire Deep (Dark Ocean)
        GameTheme(
            id = 12,
            name = "Sapphire Deep",
            isDark = true,
            bg = Color(0xFF000C1F),
            text = Color(0xFFE0F0FF),
            label = Color(0xFF00BFFF),
            score = Color(0xFF007FFF),
            primary = Color(0xFF0052CC),
            card = Color(0xFF00173D),
            cardBorder = Color(0xFF007FFF),
            badgeBg = Color(0xFF00225C),
            activeBg = Color(0xFF003AB8),
            lightGlow = Color(0xFF00BFFF)
        ),
        // 14. Sunset Glow (Warm)
        GameTheme(
            id = 13,
            name = "Sunset Glow",
            isDark = true,
            bg = Color(0xFF1C1020),
            text = Color(0xFFFFF0E0),
            label = Color(0xFFFF7F50),
            score = Color(0xFFFF4500),
            primary = Color(0xFFD2143A),
            card = Color(0xFF2C1A32),
            cardBorder = Color(0xFFE0115F),
            badgeBg = Color(0xFF3C2344),
            activeBg = Color(0xFF5D356A),
            lightGlow = Color(0xFFFF7F50)
        ),
        // 15. Retro Terminal (Green/Black)
        GameTheme(
            id = 14,
            name = "Retro Terminal",
            isDark = true,
            bg = Color(0xFF000000),
            text = Color(0xFF00FF00),
            label = Color(0xFF33FF33),
            score = Color(0xFF00FF00),
            primary = Color(0xFF00FF00),
            card = Color(0xFF0A0A0A),
            cardBorder = Color(0xFF00FF00),
            badgeBg = Color(0xFF121212),
            activeBg = Color(0xFF1E1E1E),
            lightGlow = Color(0xFF00FF00)
        ),
        // 16. Toxic Waste (Radioactive)
        GameTheme(
            id = 15,
            name = "Toxic Waste",
            isDark = true,
            bg = Color(0xFF091200),
            text = Color(0xFFEBFFD6),
            label = Color(0xFFADFF2F),
            score = Color(0xFF7FFF00),
            primary = Color(0xFF4B8B00),
            card = Color(0xFF142400),
            cardBorder = Color(0xFF7FFF00),
            badgeBg = Color(0xFF1D3500),
            activeBg = Color(0xFF305700),
            lightGlow = Color(0xFF7FFF00)
        ),
        // 17. Royal Amethyst (Purple/Gold)
        GameTheme(
            id = 16,
            name = "Royal Amethyst",
            isDark = true,
            bg = Color(0xFF190019),
            text = Color(0xFFFDF0FD),
            label = Color(0xFFDA70D6),
            score = Color(0xFFFFD700),
            primary = Color(0xFF800080),
            card = Color(0xFF2E002E),
            cardBorder = Color(0xFFFFD700),
            badgeBg = Color(0xFF3E003E),
            activeBg = Color(0xFF5E005E),
            lightGlow = Color(0xFFFFD700)
        ),
        // 18. Bubblegum (Bright Fun)
        GameTheme(
            id = 17,
            name = "Bubblegum",
            isDark = false,
            bg = Color(0xFFFFEEF2),
            text = Color(0xFF4A0E17),
            label = Color(0xFFFF1493),
            score = Color(0xFF00BFFF),
            primary = Color(0xFFFF1493),
            card = Color(0xFFFFD1DC),
            cardBorder = Color(0xFF00BFFF),
            badgeBg = Color(0xFFFFC0CB),
            activeBg = Color(0xFFFF9EAF),
            lightGlow = Color(0xFF00BFFF)
        ),
        // 19. Desert Mirage (Sandy Warm)
        GameTheme(
            id = 18,
            name = "Desert Mirage",
            isDark = false,
            bg = Color(0xFFFFF8F0),
            text = Color(0xFF5C2C16),
            label = Color(0xFFCD853F),
            score = Color(0xFF8B4513),
            primary = Color(0xFFD2691E),
            card = Color(0xFFF5DEB3),
            cardBorder = Color(0xFFCD853F),
            badgeBg = Color(0xFFFFE4B5),
            activeBg = Color(0xFFF4A460),
            lightGlow = Color(0xFFD2691E)
        ),
        // 20. Nebula Mist (Deep Space Pink)
        GameTheme(
            id = 19,
            name = "Nebula Mist",
            isDark = true,
            bg = Color(0xFF0A0210),
            text = Color(0xFFFFE0FF),
            label = Color(0xFF00E5FF),
            score = Color(0xFFFF007F),
            primary = Color(0xFF8000FF),
            card = Color(0xFF160624),
            cardBorder = Color(0xFFFF007F),
            badgeBg = Color(0xFF220938),
            activeBg = Color(0xFF38105B),
            lightGlow = Color(0xFF00E5FF)
        )
    )
}
