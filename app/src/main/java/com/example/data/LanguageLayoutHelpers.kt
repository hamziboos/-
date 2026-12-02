package com.example.data

import com.example.model.KeyActionType
import com.example.model.KeyDef

internal fun k(
    label: String,
    alts: List<String> = emptyList(),
    shiftLabel: String = label.uppercase(),
    weight: Float = 1f
): KeyDef = KeyDef(
    label = label,
    output = label,
    shiftLabel = shiftLabel,
    shiftOutput = shiftLabel,
    longPressAlts = alts,
    actionType = KeyActionType.CHAR,
    weight = weight
)

internal fun kOut(
    label: String,
    output: String,
    shiftLabel: String = label,
    shiftOutput: String = output,
    alts: List<String> = emptyList(),
    weight: Float = 1f
): KeyDef = KeyDef(
    label = label,
    output = output,
    shiftLabel = shiftLabel,
    shiftOutput = shiftOutput,
    longPressAlts = alts,
    actionType = KeyActionType.CHAR,
    weight = weight
)

internal fun rowOf(vararg labels: String): List<KeyDef> = labels.map { k(it) }

internal fun shiftKey(weight: Float = 1.45f) = KeyDef(
    label = "⇧",
    actionType = KeyActionType.SHIFT,
    weight = weight
)

internal fun backspaceKey(weight: Float = 1.45f) = KeyDef(
    label = "⌫",
    actionType = KeyActionType.BACKSPACE,
    weight = weight
)

internal fun bottomRow(
    commaChar: String = ",",
    periodChar: String = ".",
    spaceLabel: String
): List<KeyDef> = listOf(
    KeyDef(label = "?123", actionType = KeyActionType.SYMBOLS, weight = 1.45f),
    KeyDef(label = "🌐", actionType = KeyActionType.GLOBE, weight = 1.05f),
    KeyDef(label = commaChar, output = commaChar, shiftLabel = commaChar, shiftOutput = commaChar, longPressAlts = listOf(";", ":", "!", "?"), weight = 0.9f),
    KeyDef(label = spaceLabel, output = " ", actionType = KeyActionType.SPACE, weight = 4.2f),
    KeyDef(label = periodChar, output = periodChar, shiftLabel = periodChar, shiftOutput = periodChar, longPressAlts = listOf("؟", "!", "…", "-", "_", "/"), weight = 0.9f),
    KeyDef(label = "↵", actionType = KeyActionType.ENTER, weight = 1.5f)
)

object CommonKeyboardLayers {

    val numberRowLatin: List<KeyDef> = listOf(
        k("1", listOf("١", "¹")),
        k("2", listOf("٢", "²")),
        k("3", listOf("٣", "³")),
        k("4", listOf("٤", "€")),
        k("5", listOf("٥", "£")),
        k("6", listOf("٦", "¥")),
        k("7", listOf("٧", "&")),
        k("8", listOf("٨", "*")),
        k("9", listOf("٩", "(")),
        k("0", listOf("٠", ")"))
    )

    val numberRowArabic: List<KeyDef> = listOf(
        k("١", listOf("1")),
        k("٢", listOf("2")),
        k("٣", listOf("3")),
        k("٤", listOf("4")),
        k("٥", listOf("5")),
        k("٦", listOf("6")),
        k("٧", listOf("7")),
        k("٨", listOf("8")),
        k("٩", listOf("9")),
        k("٠", listOf("0"))
    )

    fun symbolsPage1(spaceLabel: String): List<List<KeyDef>> = listOf(
        rowOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf(
            k("@"), k("#"), k("$", listOf("€", "£", "¥", "﷼")), k("_"), k("&"),
            k("-"), k("+"), k("("), k(")"), k("/")
        ),
        listOf(
            KeyDef(label = "=\\<", actionType = KeyActionType.SYMBOLS, weight = 1.4f),
            k("*"), k("\""), k("'"), k(":"), k(";"), k("!"), k("?", listOf("؟", "¿")),
            backspaceKey(1.4f)
        ),
        bottomRow(",", ".", spaceLabel)
    )

    fun symbolsPage2(spaceLabel: String): List<List<KeyDef>> = listOf(
        rowOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆"),
        rowOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"),
        listOf(
            KeyDef(label = "123", actionType = KeyActionType.SYMBOLS, weight = 1.4f),
            k("%"), k("©"), k("®"), k("™"), k("✓"), k("["), k("]"),
            backspaceKey(1.4f)
        ),
        bottomRow("<", ">", spaceLabel)
    )

    data class EmojiGroup(val titleAr: String, val icon: String, val emojis: List<String>)

    val emojiGroups: List<EmojiGroup> = listOf(
        EmojiGroup(
            titleAr = "وجوه",
            icon = "😀",
            emojis = listOf(
                "😀", "😄", "😁", "😂", "🤣", "😊", "😇", "😍", "🥰", "😘",
                "😎", "🤩", "🥳", "🤔", "🤗", "😌", "😴", "🤯", "🥺", "😢",
                "😭", "😤", "😡", "🤫", "🤭", "🫡", "🫠", "🤓", "🧐", "🫶"
            )
        ),
        EmojiGroup(
            titleAr = "قلوب",
            icon = "❤️",
            emojis = listOf(
                "❤️", "🩵", "💙", "💚", "💜", "🧡", "💛", "🤍", "🖤", "💖",
                "💘", "💝", "💞", "💓", "✨", "🌟", "💫", "🔥", "⚡", "🌈",
                "🌸", "🌹", "🌺", "🌻", "💎", "👑", "🎉", "🎊", "🏆", "🎯"
            )
        ),
        EmojiGroup(
            titleAr = "إيماءات",
            icon = "👍",
            emojis = listOf(
                "👍", "👎", "👌", "🤌", "✌️", "🤞", "🤟", "🤘", "👏", "🙌",
                "🤲", "🙏", "🤝", "💪", "🫡", "👋", "🤚", "🖐️", "☝️", "👆",
                "👇", "👈", "👉", "🫶", "❤️‍🔥", "✅", "❌", "💯", "📌", "🔔"
            )
        ),
        EmojiGroup(
            titleAr = "تقنية",
            icon = "📱",
            emojis = listOf(
                "📱", "💻", "⌨️", "🖥️", "🎧", "📷", "🎮", "🚀", "🛸", "🌍",
                "🌙", "☀️", "⭐", "☁️", "☕", "🍵", "🍕", "🍔", "🚗", "✈️",
                "🏠", "📚", "✏️", "📝", "🔐", "🔑", "💡", "⚙️", "🔍", "⏰"
            )
        )
    )
}
