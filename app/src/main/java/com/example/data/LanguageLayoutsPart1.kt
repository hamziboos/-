package com.example.data

import com.example.model.KeyActionType
import com.example.model.KeyDef
import com.example.model.KeyboardLanguage
import com.example.model.ScriptFamily

internal object LanguageLayoutsPart1 {

    val languages: List<KeyboardLanguage> = listOf(
        // 1. Arabic
        KeyboardLanguage(
            code = "ar",
            nativeName = "العربية",
            arabicName = "العربية",
            shortBadge = "AR",
            scriptFamily = ScriptFamily.ARABIC,
            isRtl = true,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("ض", listOf("َ")), k("ص", listOf("ً")), k("ث", listOf("ُ")), k("ق", listOf("ٌ")),
                    k("ف", listOf("ڤ")), k("غ", listOf("ْ")), k("ع", listOf("ّ")), k("ه", listOf("ة")),
                    k("خ", listOf("ِ")), k("ح", listOf("ٍ")), k("ج", listOf("چ"))
                ),
                listOf(
                    k("ش"), k("س"), k("ي", listOf("ى", "ئ")), k("ب", listOf("پ")),
                    k("ل", listOf("لا", "لأ", "لإ")), k("ا", listOf("أ", "إ", "آ", "ء")),
                    k("ت", listOf("ة")), k("ن"), k("م"), k("ك", listOf("گ")), k("ط", listOf("ظ"))
                ),
                listOf(
                    shiftKey(1.35f),
                    k("ئ"), k("ء"), k("ؤ"), k("ر", listOf("ذ")), k("لا", listOf("لآ")),
                    k("ى"), k("ة"), k("و"), k("ز", listOf("ذ", "ظ")), k("د", listOf("ذ")),
                    backspaceKey(1.35f)
                ),
                bottomRow(commaChar = "،", periodChar = ".", spaceLabel = "العربية")
            ),
            shiftRows = listOf(
                listOf(
                    k("َ"), k("ً"), k("ُ"), k("ٌ"), k("لإ"), k("إ"),
                    k("‘"), k("÷"), k("×"), k("؛"), k("د")
                ),
                listOf(
                    k("ِ"), k("ٍ"), k("]"), k("["), k("لأ"), k("أ"),
                    k("ـ"), k("،"), k("/"), k(":"), k("ظ")
                ),
                listOf(
                    shiftKey(1.35f),
                    k("~"), k("ْ"), k("}"), k("{"), k("لآ"),
                    k("آ"), k("’"), k(","), k("؟"), k("ذ"),
                    backspaceKey(1.35f)
                ),
                bottomRow(commaChar = "،", periodChar = ".", spaceLabel = "العربية")
            ),
            sampleWords = listOf(
                "مرحبا", "السلام", "عليكم", "كيف", "حالك", "شكراً", "جزيلاً", "أهلاً", "اليوم",
                "إن", "شاء", "الله", "بخير", "صباح", "الخير", "مساء", "تطبيق", "رائع", "ممتاز"
            )
        ),

        // 2. English
        KeyboardLanguage(
            code = "en",
            nativeName = "English",
            arabicName = "الإنجليزية",
            shortBadge = "EN",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w"), k("e", listOf("è", "é", "ê", "ë")), k("r"), k("t"),
                    k("y"), k("u", listOf("ù", "ú", "û", "ü")), k("i", listOf("ì", "í", "î", "ï")),
                    k("o", listOf("ò", "ó", "ô", "ö")), k("p")
                ),
                listOf(
                    k("a", listOf("à", "á", "â", "ä", "æ")), k("s", listOf("ß", "ś", "š")),
                    k("d"), k("f"), k("g"), k("h"), k("j"), k("k"), k("l")
                ),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c", listOf("ç", "ć", "č")), k("v"),
                    k("b"), k("n", listOf("ñ", "ń")), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "English")
            ),
            sampleWords = listOf(
                "hello", "thanks", "please", "today", "good", "morning", "glass", "keyboard",
                "perfect", "awesome", "great", "world", "message", "welcome", "ready", "friend"
            )
        ),

        // 3. French (AZERTY)
        KeyboardLanguage(
            code = "fr",
            nativeName = "Français",
            arabicName = "الفرنسية",
            shortBadge = "FR",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("a", listOf("à", "â", "æ")), k("z"), k("e", listOf("é", "è", "ê", "ë")),
                    k("r"), k("t"), k("y", listOf("ÿ")), k("u", listOf("ù", "û", "ü")),
                    k("i", listOf("î", "ï")), k("o", listOf("ô", "œ")), k("p")
                ),
                listOf(
                    k("q"), k("s"), k("d"), k("f"), k("g"), k("h"), k("j"), k("k"), k("l"), k("m")
                ),
                listOf(
                    shiftKey(),
                    k("w"), k("x"), k("c", listOf("ç")), k("v"), k("b"), k("n"), k("é", listOf("è", "à", "ù")),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Français")
            ),
            sampleWords = listOf("bonjour", "merci", "salut", "très", "bien", "français", "demain", "beaucoup")
        ),

        // 4. Spanish
        KeyboardLanguage(
            code = "es",
            nativeName = "Español",
            arabicName = "الإسبانية",
            shortBadge = "ES",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w"), k("e", listOf("é")), k("r"), k("t"), k("y"),
                    k("u", listOf("ú", "ü")), k("i", listOf("í")), k("o", listOf("ó")), k("p")
                ),
                listOf(
                    k("a", listOf("á")), k("s"), k("d"), k("f"), k("g"),
                    k("h"), k("j"), k("k"), k("l"), k("ñ")
                ),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Español")
            ),
            sampleWords = listOf("hola", "gracias", "buenos", "días", "español", "amigo", "por", "favor")
        ),

        // 5. German (QWERTZ)
        KeyboardLanguage(
            code = "de",
            nativeName = "Deutsch",
            arabicName = "الألمانية",
            shortBadge = "DE",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w"), k("e"), k("r"), k("t"), k("z"),
                    k("u", listOf("ü")), k("i"), k("o", listOf("ö")), k("p"), k("ü")
                ),
                listOf(
                    k("a", listOf("ä")), k("s", listOf("ß")), k("d"), k("f"), k("g"),
                    k("h"), k("j"), k("k"), k("l"), k("ö"), k("ä")
                ),
                listOf(
                    shiftKey(),
                    k("y"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"), k("ß"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Deutsch")
            ),
            sampleWords = listOf("hallo", "danke", "guten", "morgen", "bitte", "deutsch", "schön")
        ),

        // 6. Turkish (Q)
        KeyboardLanguage(
            code = "tr",
            nativeName = "Türkçe",
            arabicName = "التركية",
            shortBadge = "TR",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w"), k("e"), k("r"), k("t"), k("y"),
                    k("u", listOf("ü")), k("ı", shiftLabel = "I"), k("o", listOf("ö")), k("p"), k("ğ"), k("ü")
                ),
                listOf(
                    k("a", listOf("â")), k("s", listOf("ş")), k("d"), k("f"), k("g"),
                    k("h"), k("j"), k("k"), k("l"), k("ş"), k("i", shiftLabel = "İ")
                ),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c", listOf("ç")), k("v"), k("b"), k("n"), k("m"), k("ö"), k("ç"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Türkçe")
            ),
            sampleWords = listOf("merhaba", "teşekkürler", "günaydın", "nasılsın", "türkçe", "güzel")
        ),

        // 7. Italian
        KeyboardLanguage(
            code = "it",
            nativeName = "Italiano",
            arabicName = "الإيطالية",
            shortBadge = "IT",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w"), k("e", listOf("è", "é")), k("r"), k("t"), k("y"),
                    k("u", listOf("ù")), k("i", listOf("ì")), k("o", listOf("ò", "ó")), k("p")
                ),
                listOf(
                    k("a", listOf("à")), k("s"), k("d"), k("f"), k("g"), k("h"), k("j"), k("k"), k("l")
                ),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Italiano")
            ),
            sampleWords = listOf("ciao", "grazie", "buongiorno", "prego", "italiano", "perfetto")
        ),

        // 8. Portuguese
        KeyboardLanguage(
            code = "pt",
            nativeName = "Português",
            arabicName = "البرتغالية",
            shortBadge = "PT",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w"), k("e", listOf("é", "ê")), k("r"), k("t"), k("y"),
                    k("u", listOf("ú")), k("i", listOf("í")), k("o", listOf("ó", "ô", "õ")), k("p")
                ),
                listOf(
                    k("a", listOf("á", "à", "â", "ã")), k("s"), k("d"), k("f"), k("g"),
                    k("h"), k("j"), k("k"), k("l"), k("ç")
                ),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c", listOf("ç")), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Português")
            ),
            sampleWords = listOf("olá", "obrigado", "bom", "dia", "português", "tudo", "bem")
        ),

        // 9. Persian
        KeyboardLanguage(
            code = "fa",
            nativeName = "فارسی",
            arabicName = "الفارسية",
            shortBadge = "FA",
            scriptFamily = ScriptFamily.ARABIC,
            isRtl = true,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("ض"), k("ص"), k("ث"), k("ق"), k("ف"), k("غ"),
                    k("ع"), k("ه"), k("خ"), k("ح"), k("ج"), k("چ")
                ),
                listOf(
                    k("ش"), k("س"), k("ی"), k("ب"), k("ل"), k("ا", listOf("آ", "أ")),
                    k("ت"), k("ن"), k("م"), k("ک"), k("گ")
                ),
                listOf(
                    shiftKey(1.3f),
                    k("ظ"), k("ط"), k("ز", listOf("ژ")), k("ر"), k("ذ"), k("د"),
                    k("پ"), k("و"), kOut("‌", "\u200C"),
                    backspaceKey(1.3f)
                ),
                bottomRow("،", ".", "فارسی")
            ),
            shiftRows = listOf(
                rowOf("ْ", "ٌ", "ٍ", "ً", "ُ", "ِ", "َ", "ّ", "]", "[", "}", "{"),
                rowOf("ؤ", "ئ", "ي", "إ", "أ", "آ", "ة", "»", "«", ":", "؛"),
                listOf(
                    shiftKey(1.3f),
                    k("ك"), k("ٓ"), k("ژ"), k("ٰ"), k("‌"), k("ٔ"), k("ء"), k("؟"), k("ـ"),
                    backspaceKey(1.3f)
                ),
                bottomRow("،", ".", "فارسی")
            ),
            sampleWords = listOf("سلام", "ممنون", "خوبی", "خداحافظ", "فارسی", "سپاس")
        ),

        // 10. Urdu
        KeyboardLanguage(
            code = "ur",
            nativeName = "اردو",
            arabicName = "الأردية",
            shortBadge = "UR",
            scriptFamily = ScriptFamily.ARABIC,
            isRtl = true,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("ق"), k("و"), k("ع"), k("ر", listOf("ڑ")), k("ت", listOf("ٹ")),
                    k("ے", listOf("ۓ")), k("ء"), k("ی"), k("ہ", listOf("ھ")), k("پ")
                ),
                listOf(
                    k("ا", listOf("آ")), k("س", listOf("ش")), k("د", listOf("ڈ")), k("ف"),
                    k("گ"), k("ح"), k("ج"), k("ک"), k("ل")
                ),
                listOf(
                    shiftKey(),
                    k("ز", listOf("ژ")), k("ش"), k("چ"), k("ط", listOf("ظ")),
                    k("ب"), k("ن", listOf("ں")), k("م"),
                    backspaceKey()
                ),
                bottomRow("،", "۔", "اردو")
            ),
            shiftRows = listOf(
                rowOf("ض", "ص", "غ", "ڑ", "ٹ", "ث", "ذ", "ژ", "ھ", "خ"),
                rowOf("آ", "ظ", "ڈ", "ۃ", "ؤ", "ئ", "ۃ", "خ", "غ"),
                listOf(
                    shiftKey(),
                    k("ژ"), k("خ"), k("ث"), k("ظ"), k("ں"), k("ۃ"), k("؟"),
                    backspaceKey()
                ),
                bottomRow("،", "۔", "اردو")
            ),
            sampleWords = listOf("سلام", "شکریہ", "کیسے", "ہیں", "اردو", "بہت", "اچھا")
        ),

        // 11. Kurdish Sorani
        KeyboardLanguage(
            code = "ku",
            nativeName = "کوردی",
            arabicName = "الكردية",
            shortBadge = "KU",
            scriptFamily = ScriptFamily.ARABIC,
            isRtl = true,
            hasShift = false,
            rows = listOf(
                listOf(
                    k("ق"), k("و", listOf("ۆ", "وو")), k("ە"), k("ر", listOf("ڕ")),
                    k("ت"), k("ی", listOf("ێ")), k("ئ"), k("ح"), k("ۆ"), k("پ")
                ),
                listOf(
                    k("ا"), k("س", listOf("ش")), k("د"), k("ف"), k("گ"),
                    k("ه"), k("ژ"), k("ک"), k("ل", listOf("ڵ"))
                ),
                listOf(
                    k("ز"), k("خ"), k("ج", listOf("چ")), k("ڤ"), k("ب"),
                    k("ن"), k("م"), k("ڕ"), k("ڵ"),
                    backspaceKey(1.35f)
                ),
                bottomRow("،", ".", "کوردی")
            ),
            sampleWords = listOf("سڵاو", "سوپاس", "باشم", "کوردستان")
        ),

        // 12. Amazigh (Tifinagh)
        KeyboardLanguage(
            code = "zgh",
            nativeName = "ⵜⴰⵎⴰⵣⵉⵖⵜ",
            arabicName = "الأمازيغية (تيفيناغ)",
            shortBadge = "ⵜⵎⵣ",
            scriptFamily = ScriptFamily.TIFINAGH_OTHER,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("ⴰ", "ⵣ", "ⴻ", "ⵔ", "ⵜ", "ⵢ", "ⵓ", "ⵉ", "ⵓ", "ⵒ"),
                rowOf("ⵇ", "ⵙ", "ⴷ", "ⴼ", "ⴳ", "ⵀ", "ⵊ", "ⴽ", "ⵍ", "ⵎ"),
                listOf(
                    shiftKey(1.25f),
                    k("ⵡ"), k("ⵅ"), k("ⵛ"), k("ⵖ"), k("ⴱ"), k("ⵏ"), k("ⵃ"), k("ⵄ"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", ".", "ⵜⴰⵎⴰⵣⵉⵖⵜ")
            ),
            shiftRows = listOf(
                rowOf("ⴰ", "ⵥ", "ⴻ", "ⵕ", "ⵟ", "ⵢ", "ⵓ", "ⵉ", "ⵃ", "ⵒ"),
                rowOf("ⵇ", "ⵚ", "ⴹ", "ⴼ", "ⴳ", "ⵀ", "ⵊ", "ⴽ", "ⵍ", "ⵎ"),
                listOf(
                    shiftKey(1.25f),
                    k("ⵡ"), k("ⵅ"), k("ⵛ"), k("ⵖ"), k("ⴱ"), k("ⵏ"), k("ⵯ"), k("ⵄ"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", ".", "ⵜⴰⵎⴰⵣⵉⵖⵜ")
            ),
            sampleWords = listOf("ⴰⵣⵓⵍ", "ⵜⴰⵏⵎⵎⵉⵔⵜ", "ⵜⴰⵎⴰⵣⵉⵖⵜ", "ⵎⴰⵏⵣⴰⴽⵉⵏ")
        )
    )
}
