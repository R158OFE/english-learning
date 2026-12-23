package com.example.game

import android.content.Context
import android.content.SharedPreferences

object RpgConfig {
    const val BOOK_PRICE = 5000
    const val MIN_BOOK_CHAPTERS = 5
    const val CHAPTER_TARGET_WORDS = 950

    const val TAX_INTERVAL_DAYS = 10
    const val TAX_RATE = 0.05f
    const val TAX_FREE_THRESHOLD = 150

    const val SEED_MIN_GROW_MS = 60_000L

    const val ZOOM_MIN = 1.0f
    const val ZOOM_MAX = 2.2f

    const val DEFAULT_BGM_VOLUME = 0.45f
    const val DEFAULT_JOYSTICK_SIZE_DP = 136f
    const val MIN_JOYSTICK_SIZE_DP = 96f
    const val MAX_JOYSTICK_SIZE_DP = 180f

    const val DEFAULT_BUTTONS_SCALE = 1.12f
    const val MIN_BUTTONS_SCALE = 0.8f
    const val MAX_BUTTONS_SCALE = 1.45f

    const val LIBRARY_BOOKSELLER_ID = "arthur"
    const val BOOKSHELF_TX = 2.6f
    const val BOOKSHELF_TY = 2.5f

    val BOOK_GENRES: List<String> = listOf(
        "Fantasy",
        "Sci-Fi",
        "Mystery",
        "Slice of Life",
        "History",
        "Adventure",
        "Romance",
        "Self-Help"
    )
}

data class ControlLayoutConfig(
    val joystickSizeDp: Float = RpgConfig.DEFAULT_JOYSTICK_SIZE_DP,
    val joystickOffsetX: Float = 20f,   // dp from left edge
    val joystickOffsetY: Float = 44f,   // dp from bottom edge
    val buttonsScale: Float = RpgConfig.DEFAULT_BUTTONS_SCALE,
    val buttonsOffsetX: Float = 18f,    // dp from right edge
    val buttonsOffsetY: Float = 44f     // dp from bottom edge
) {
    fun clamped(): ControlLayoutConfig = copy(
        joystickSizeDp = joystickSizeDp.coerceIn(RpgConfig.MIN_JOYSTICK_SIZE_DP, RpgConfig.MAX_JOYSTICK_SIZE_DP),
        joystickOffsetX = joystickOffsetX.coerceIn(4f, 180f),
        joystickOffsetY = joystickOffsetY.coerceIn(10f, 340f),
        buttonsScale = buttonsScale.coerceIn(RpgConfig.MIN_BUTTONS_SCALE, RpgConfig.MAX_BUTTONS_SCALE),
        buttonsOffsetX = buttonsOffsetX.coerceIn(4f, 180f),
        buttonsOffsetY = buttonsOffsetY.coerceIn(10f, 340f)
    )
}

object ControlLayoutPrefs {
    private const val PREF_NAME = "rpg_control_layout"
    private const val K_JOY_SIZE = "joy_size"
    private const val K_JOY_X = "joy_x"
    private const val K_JOY_Y = "joy_y"
    private const val K_BTN_SCALE = "btn_scale"
    private const val K_BTN_X = "btn_x"
    private const val K_BTN_Y = "btn_y"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): ControlLayoutConfig {
        val p = prefs(context)
        return ControlLayoutConfig(
            joystickSizeDp = p.getFloat(K_JOY_SIZE, RpgConfig.DEFAULT_JOYSTICK_SIZE_DP),
            joystickOffsetX = p.getFloat(K_JOY_X, 20f),
            joystickOffsetY = p.getFloat(K_JOY_Y, 44f),
            buttonsScale = p.getFloat(K_BTN_SCALE, RpgConfig.DEFAULT_BUTTONS_SCALE),
            buttonsOffsetX = p.getFloat(K_BTN_X, 18f),
            buttonsOffsetY = p.getFloat(K_BTN_Y, 44f)
        ).clamped()
    }

    fun save(context: Context, config: ControlLayoutConfig) {
        val c = config.clamped()
        prefs(context).edit()
            .putFloat(K_JOY_SIZE, c.joystickSizeDp)
            .putFloat(K_JOY_X, c.joystickOffsetX)
            .putFloat(K_JOY_Y, c.joystickOffsetY)
            .putFloat(K_BTN_SCALE, c.buttonsScale)
            .putFloat(K_BTN_X, c.buttonsOffsetX)
            .putFloat(K_BTN_Y, c.buttonsOffsetY)
            .apply()
    }
}

data class BookChapter(
    val number: Int,
    val title: String,
    val summary: String,
    val paragraphs: List<String> = emptyList(),
    val paragraphTranslations: Map<Int, String> = emptyMap()
) {
    val isGenerated: Boolean get() = paragraphs.isNotEmpty()
    val wordCount: Int get() = paragraphs.sumOf { it.split(Regex("\\s+")).count(String::isNotBlank) }
}

data class OwnedBook(
    val id: String,
    val title: String,
    val genre: String,
    val level: String,
    val purchasedAtMs: Long,
    val chapters: List<BookChapter>,
    val currentChapterIndex: Int = 0
)
