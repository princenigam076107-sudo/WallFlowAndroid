package com.wallflow.app.data

import com.wallflow.app.R

enum class WallpaperTarget(val label: String) {
    BOTH("Both Screens"),
    HOME("Home Screen"),
    LOCK("Lock Screen")
}

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    ANIME("Anime"),
    NATURE("Nature"),
    AMOLED("AMOLED"),
    ABSTRACT("Abstract"),
    SPACE("Space"),
    GALLERY("My Photos")
}

enum class WallpaperInterval(val minutes: Long, val label: String) {
    MIN_15(15, "15 min"),
    MIN_30(30, "30 min"),
    HOUR_1(60, "1 hour"),
    HOUR_3(180, "3 hours"),
    HOUR_6(360, "6 hours"),
    HOUR_12(720, "12 hours"),
    DAY_1(1440, "Daily")
}

sealed interface WallpaperSource {
    data class BuiltIn(val styleKey: String, val colors: List<Long>) : WallpaperSource
    data class DrawableRes(val resId: Int) : WallpaperSource
    data class LocalUri(val uriString: String) : WallpaperSource
}

data class WallpaperItem(
    val id: String,
    val title: String,
    val category: WallpaperCategory,
    val source: WallpaperSource
)

object BuiltInWallpapers {
    val items: List<WallpaperItem> = listOf(
        WallpaperItem(
            id = "blue_pen_sketch",
            title = "Blue Pen Sketch",
            category = WallpaperCategory.GALLERY,
            source = WallpaperSource.DrawableRes(R.drawable.wall_blue_pen_sketch)
        ),
        WallpaperItem(
            id = "blue_jacket_look",
            title = "Blue Jacket Look",
            category = WallpaperCategory.GALLERY,
            source = WallpaperSource.DrawableRes(R.drawable.wall_portrait_blue_1)
        ),
        WallpaperItem(
            id = "smiling_portrait",
            title = "Smiling Portrait",
            category = WallpaperCategory.GALLERY,
            source = WallpaperSource.DrawableRes(R.drawable.wall_portrait_blue_2)
        ),
        WallpaperItem(
            id = "starlight_dream",
            title = "Starlight Dream",
            category = WallpaperCategory.ANIME,
            source = WallpaperSource.DrawableRes(R.drawable.wall_starlight_girl)
        ),
        WallpaperItem(
            id = "blue_moon_peak",
            title = "Blue Moon Peak",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.DrawableRes(R.drawable.wall_blue_moon_peak)
        ),
        WallpaperItem(
            id = "white_blossom_valley",
            title = "White Blossom Valley",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.DrawableRes(R.drawable.wall_white_blossom)
        ),
        WallpaperItem(
            id = "shadow_grin",
            title = "Shadow Grin",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.DrawableRes(R.drawable.wall_shadow_grin)
        ),
        WallpaperItem(
            id = "obsidian_rose",
            title = "Obsidian Rose",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.DrawableRes(R.drawable.wall_obsidian_rose)
        ),
        WallpaperItem(
            id = "event_horizon",
            title = "Event Horizon",
            category = WallpaperCategory.SPACE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_event_horizon)
        ),
        WallpaperItem(
            id = "violet_shooting_star",
            title = "Violet Shooting Star",
            category = WallpaperCategory.SPACE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_violet_star)
        ),
        WallpaperItem(
            id = "zen_pine_sunrise",
            title = "Zen Pine Sunrise",
            category = WallpaperCategory.ABSTRACT,
            source = WallpaperSource.DrawableRes(R.drawable.wall_zen_pine)
        ),
        WallpaperItem(
            id = "floral_monarch_skull",
            title = "Floral Monarch Skull",
            category = WallpaperCategory.ABSTRACT,
            source = WallpaperSource.DrawableRes(R.drawable.wall_floral_skull)
        ),
        WallpaperItem(
            id = "moody_mt_fuji",
            title = "Moody Mt. Fuji",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_moody_fuji)
        ),
        WallpaperItem(
            id = "crimson_alpine_peaks",
            title = "Crimson Alpine Peaks",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_crimson_peaks)
        ),
        WallpaperItem(
            id = "misty_forest_road",
            title = "Misty Forest Road",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_misty_road)
        ),
        WallpaperItem(
            id = "forest_stag",
            title = "Forest Stag",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_forest_stag)
        ),
        WallpaperItem(
            id = "midnight_streetlamp",
            title = "Midnight Streetlamp",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.DrawableRes(R.drawable.wall_midnight_lamp)
        ),
        WallpaperItem(
            id = "misty_ridge",
            title = "Misty Ridge Dawn",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.BuiltIn("mountain", listOf(0xFF101D35, 0xFF2B4363, 0xFFC87F68, 0xFFE8B98D))
        ),
        WallpaperItem(
            id = "desert_dunes",
            title = "Desert Dunes Sunset",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.BuiltIn("dunes", listOf(0xFF1F263E, 0xFF6E4555, 0xFFD47451, 0xFFEAB27B))
        ),
        WallpaperItem(
            id = "aurora_night",
            title = "Aurora Borealis",
            category = WallpaperCategory.NATURE,
            source = WallpaperSource.BuiltIn("aurora", listOf(0xFF040A14, 0xFF071B2B, 0xFF14B8A6, 0xFF34D399))
        ),
        WallpaperItem(
            id = "obsidian_eclipse",
            title = "Obsidian Eclipse",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.BuiltIn("eclipse", listOf(0xFF000000, 0xFF000000, 0xFFEA580C, 0xFFFFBE78))
        ),
        WallpaperItem(
            id = "lunar_crescent",
            title = "Lunar Crescent",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.BuiltIn("moon", listOf(0xFF000000, 0xFF0B0F17, 0xFFCBD5E1, 0xFFFFFFFF))
        ),
        WallpaperItem(
            id = "emerald_pulse",
            title = "Emerald Pulse",
            category = WallpaperCategory.AMOLED,
            source = WallpaperSource.BuiltIn("rings", listOf(0xFF000000, 0xFF022C22, 0xFF10B981, 0xFF6EE7B7))
        ),
        WallpaperItem(
            id = "silk_flow",
            title = "Silk Ribbon Flow",
            category = WallpaperCategory.ABSTRACT,
            source = WallpaperSource.BuiltIn("waves", listOf(0xFF0D1B2A, 0xFF3D405B, 0xFFE07A5F, 0xFFF2CC8F))
        ),
        WallpaperItem(
            id = "molten_amber",
            title = "Molten Amber",
            category = WallpaperCategory.ABSTRACT,
            source = WallpaperSource.BuiltIn("glow", listOf(0xFF18110D, 0xFF9A3412, 0xFFD97706, 0xFFFBBF24))
        ),
        WallpaperItem(
            id = "sea_glass",
            title = "Sea Glass Curves",
            category = WallpaperCategory.ABSTRACT,
            source = WallpaperSource.BuiltIn("circles", listOf(0xFF0F2F38, 0xFF1D5B66, 0xFF5EEAD4, 0xFF38BDF8))
        ),
        WallpaperItem(
            id = "saturn_rings",
            title = "Saturn Orbit",
            category = WallpaperCategory.SPACE,
            source = WallpaperSource.BuiltIn("saturn", listOf(0xFF04070F, 0xFF0B132B, 0xFFC29B70, 0xFFF3DFC1))
        ),
        WallpaperItem(
            id = "nebula_drift",
            title = "Cyan Nebula",
            category = WallpaperCategory.SPACE,
            source = WallpaperSource.BuiltIn("nebula", listOf(0xFF050914, 0xFF0EA5E9, 0xFF14B8A6, 0xFFF472B6))
        ),
        WallpaperItem(
            id = "mars_horizon",
            title = "Red Planet Rim",
            category = WallpaperCategory.SPACE,
            source = WallpaperSource.BuiltIn("planet", listOf(0xFF090607, 0xFF7C2D12, 0xFFC2410C, 0xFFFB923C))
        )
    )
}
