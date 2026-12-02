package com.example.data

import com.example.model.KeyboardLanguage
import com.example.model.ScriptFamily

internal object LanguageLayoutsPart2 {

    val languages: List<KeyboardLanguage> = listOf(
        // 13. Russian (ЙЦУКЕН)
        KeyboardLanguage(
            code = "ru",
            nativeName = "Русский",
            arabicName = "الروسية",
            shortBadge = "RU",
            scriptFamily = ScriptFamily.CYRILLIC,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
                rowOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
                listOf(
                    shiftKey(1.25f),
                    k("я"), k("ч"), k("с"), k("м"), k("и"), k("т"), k("ь", listOf("ъ")), k("б"), k("ю"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", ".", "Русский")
            ),
            sampleWords = listOf("привет", "спасибо", "хорошо", "пожалуйста", "добрый", "день")
        ),

        // 14. Ukrainian
        KeyboardLanguage(
            code = "uk",
            nativeName = "Українська",
            arabicName = "الأوكرانية",
            shortBadge = "UK",
            scriptFamily = ScriptFamily.CYRILLIC,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
                rowOf("ф", "і", "в", "а", "п", "р", "о", "л", "д", "ж", "є"),
                listOf(
                    shiftKey(1.25f),
                    k("я"), k("ч"), k("с"), k("м"), k("и"), k("т"), k("ь"), k("б"), k("ю"), k("ї"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", ".", "Українська")
            ),
            sampleWords = listOf("привіт", "дякую", "добре", "українська")
        ),

        // 15. Greek
        KeyboardLanguage(
            code = "el",
            nativeName = "Ελληνικά",
            arabicName = "اليونانية",
            shortBadge = "EL",
            scriptFamily = ScriptFamily.CYRILLIC,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k(";"), k("ς"), k("ε", listOf("έ")), k("ρ"), k("τ"), k("υ", listOf("ύ", "ϋ")),
                    k("θ"), k("ι", listOf("ί", "ϊ")), k("ο", listOf("ό")), k("π")
                ),
                listOf(
                    k("α", listOf("ά")), k("σ"), k("δ"), k("φ"), k("γ"),
                    k("η", listOf("ή")), k("ξ"), k("κ"), k("λ")
                ),
                listOf(
                    shiftKey(),
                    k("ζ"), k("χ"), k("ψ"), k("ω", listOf("ώ")), k("β"), k("ν"), k("μ"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Ελληνικά")
            ),
            sampleWords = listOf("γεια", "ευχαριστώ", "καλημέρα", "παρακαλώ")
        ),

        // 16. Hindi (Devanagari)
        KeyboardLanguage(
            code = "hi",
            nativeName = "हिन्दी",
            arabicName = "الهندية",
            shortBadge = "HI",
            scriptFamily = ScriptFamily.INDIC,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("ौ", listOf("औ")), k("ै", listOf("ऐ")), k("ा", listOf("आ")), k("ी", listOf("ई")),
                    k("ू", listOf("ऊ")), k("ब", listOf("भ")), k("ह"), k("ग", listOf("घ")),
                    k("द", listOf("ध")), k("ज", listOf("झ")), k("ड", listOf("ढ"))
                ),
                listOf(
                    k("ो", listOf("ओ")), k("े", listOf("ए")), k("्"), k("ि", listOf("इ")),
                    k("ु", listOf("उ")), k("प", listOf("फ")), k("र"), k("क", listOf("ख")),
                    k("त", listOf("थ")), k("च", listOf("छ")), k("ट", listOf("ठ"))
                ),
                listOf(
                    shiftKey(1.25f),
                    k("ं", listOf("ँ")), k("म"), k("न", listOf("ण")), k("व"),
                    k("ल"), k("स", listOf("श", "ष")), k("य"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", "।", "हिन्दी")
            ),
            shiftRows = listOf(
                rowOf("औ", "ऐ", "आ", "ई", "ऊ", "भ", "ङ", "घ", "ध", "झ", "ढ"),
                rowOf("ओ", "ए", "अ", "इ", "उ", "फ", "ऱ", "ख", "थ", "छ", "ठ"),
                listOf(
                    shiftKey(1.25f),
                    k("ँ"), k("ण"), k("ञ"), k("श"), k("ष"), k("ऑ"), k("ऋ"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", "।", "हिन्दी")
            ),
            sampleWords = listOf("नमस्ते", "धन्यवाद", "कैसे", "हैं", "स्वागत")
        ),

        // 17. Bengali
        KeyboardLanguage(
            code = "bn",
            nativeName = "বাংলা",
            arabicName = "البنغالية",
            shortBadge = "BN",
            scriptFamily = ScriptFamily.INDIC,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("ৌ", "ৈ", "া", "ী", "ূ", "ব", "হ", "গ", "দ", "জ", "ড"),
                rowOf("ো", "ে", "্", "ি", "ু", "প", "র", "ক", "ত", "চ", "ট"),
                listOf(
                    shiftKey(1.25f),
                    k("ং"), k("ম"), k("ন"), k("ভ"), k("ল"), k("স"), k("য"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", "।", "বাংলা")
            ),
            shiftRows = listOf(
                rowOf("ঔ", "ঐ", "আ", "ঈ", "ঊ", "ভ", "ঙ", "ঘ", "ধ", "ঝ", "ঢ"),
                rowOf("ও", "এ", "অ", "ই", "উ", "ফ", "ড়", "খ", "থ", "ছ", "ঠ"),
                listOf(
                    shiftKey(1.25f),
                    k("ঁ"), k("ণ"), k("ঞ"), k("শ"), k("ষ"), k("য়"), k("ঋ"),
                    backspaceKey(1.25f)
                ),
                bottomRow(",", "।", "বাংলা")
            ),
            sampleWords = listOf("নমস্কার", "ধন্যবাদ", "কেমন", "আছেন")
        ),

        // 18. Japanese (Hiragana / Katakana on Shift)
        KeyboardLanguage(
            code = "ja",
            nativeName = "日本語",
            arabicName = "اليابانية",
            shortBadge = "JA",
            scriptFamily = ScriptFamily.CJK_KOREAN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("あ", listOf("ぁ")), k("か", listOf("が")), k("さ", listOf("ざ")), k("た", listOf("だ")),
                    k("な"), k("は", listOf("ば", "ぱ")), k("ま"), k("や", listOf("ゃ")), k("ら"), k("わ", listOf("を"))
                ),
                listOf(
                    k("い", listOf("ぃ")), k("き", listOf("ぎ")), k("し", listOf("じ")), k("ち", listOf("ぢ")),
                    k("に"), k("ひ", listOf("び", "ぴ")), k("み"), k("ゆ", listOf("ゅ")), k("り"), k("ん")
                ),
                listOf(
                    shiftKey(1.25f),
                    k("う", listOf("ぅ", "ゔ")), k("く", listOf("ぐ")), k("す", listOf("ず")), k("つ", listOf("っ", "づ")),
                    k("え", listOf("ぇ")), k("お", listOf("ぉ")), k("て", listOf("で")), k("と", listOf("ど")),
                    k("の"), k("よ", listOf("ょ")),
                    backspaceKey(1.25f)
                ),
                bottomRow("、", "。", "日本語")
            ),
            shiftRows = listOf(
                listOf(
                    k("ア", listOf("ァ")), k("カ", listOf("ガ")), k("サ", listOf("ザ")), k("タ", listOf("ダ")),
                    k("ナ"), k("ハ", listOf("バ", "パ")), k("マ"), k("ヤ", listOf("ャ")), k("ラ"), k("ワ", listOf("ヲ"))
                ),
                listOf(
                    k("イ", listOf("ィ")), k("キ", listOf("ギ")), k("シ", listOf("ジ")), k("チ", listOf("ヂ")),
                    k("ニ"), k("ヒ", listOf("ビ", "ピ")), k("ミ"), k("ユ", listOf("ュ")), k("リ"), k("ン")
                ),
                listOf(
                    shiftKey(1.25f),
                    k("ウ", listOf("ゥ")), k("ク", listOf("グ")), k("ス", listOf("ズ")), k("ツ", listOf("ッ", "ヅ")),
                    k("エ", listOf("ェ")), k("オ", listOf("ォ")), k("テ", listOf("デ")), k("ト", listOf("ド")),
                    k("ノ"), k("ヨ", listOf("ョ")),
                    backspaceKey(1.25f)
                ),
                bottomRow("、", "。", "日本語")
            ),
            sampleWords = listOf("こんにちは", "ありがとう", "おはよう", "すみません", "すごい")
        ),

        // 19. Korean (2-Bulsik Hangul with real Jamo Composition)
        KeyboardLanguage(
            code = "ko",
            nativeName = "한국어",
            arabicName = "الكورية",
            shortBadge = "KO",
            scriptFamily = ScriptFamily.CJK_KOREAN,
            isRtl = false,
            hasShift = true,
            usesHangulComposer = true,
            rows = listOf(
                listOf(
                    k("ㅂ", shiftLabel = "ㅃ"), k("ㅈ", shiftLabel = "ㅉ"), k("ㄷ", shiftLabel = "ㄸ"),
                    k("ㄱ", shiftLabel = "ㄲ"), k("ㅅ", shiftLabel = "ㅆ"),
                    k("ㅛ"), k("ㅕ"), k("ㅑ"), k("ㅐ", shiftLabel = "ㅒ"), k("ㅔ", shiftLabel = "ㅖ")
                ),
                listOf(
                    k("ㅁ"), k("ㄴ"), k("ㅇ"), k("ㄹ"), k("ㅎ"),
                    k("ㅗ"), k("ㅓ"), k("ㅏ"), k("ㅣ")
                ),
                listOf(
                    shiftKey(),
                    k("ㅋ"), k("ㅌ"), k("ㅊ"), k("ㅍ"), k("ㅠ"), k("ㅜ"), k("ㅡ"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "한국어")
            ),
            sampleWords = listOf("안녕하세요", "감사합니다", "좋아요", "사랑해")
        ),

        // 20. Chinese (Pinyin QWERTY + Offline Hanzi Candidate Engine)
        KeyboardLanguage(
            code = "zh",
            nativeName = "中文 (拼音)",
            arabicName = "الصينية",
            shortBadge = "中文",
            scriptFamily = ScriptFamily.CJK_KOREAN,
            isRtl = false,
            hasShift = true,
            usesPinyinComposer = true,
            rows = listOf(
                rowOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                rowOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow("，", "。", "中文 • 拼音")
            ),
            sampleWords = listOf("你好", "谢谢", "中国", "我爱你", "早上好", "没关系")
        ),

        // 21. Thai (Kedmanee)
        KeyboardLanguage(
            code = "th",
            nativeName = "ไทย",
            arabicName = "التايلاندية",
            shortBadge = "TH",
            scriptFamily = ScriptFamily.TIFINAGH_OTHER,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("ๆ", "ไ", "ำ", "พ", "ะ", "ั", "ี", "ร", "น", "ย", "บ", "ล"),
                rowOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า", "ส", "ว", "ง"),
                listOf(
                    shiftKey(1.2f),
                    k("ผ"), k("ป"), k("แ"), k("อ"), k("ิ"), k("ื"), k("ท"), k("ม"), k("ใ"), k("ฝ"),
                    backspaceKey(1.2f)
                ),
                bottomRow(",", ".", "ไทย")
            ),
            shiftRows = listOf(
                rowOf("๐", "ฎ", "ฑ", "ธ", "ํ", "๊", "ณ", "ฯ", "ญ", "ฐ", ",", "ฅ"),
                rowOf("ฤ", "ฆ", "ฏ", "โ", "ฌ", "็", "๋", "ษ", "ศ", "ซ", "."),
                listOf(
                    shiftKey(1.2f),
                    k("("), k(")"), k("ฉ"), k("ฮ"), k("ฺ"), k("์"), k("?"), k("ฒ"), k("ฬ"), k("ฦ"),
                    backspaceKey(1.2f)
                ),
                bottomRow(",", ".", "ไทย")
            ),
            sampleWords = listOf("สวัสดี", "ขอบคุณ", "สบายดี", "ยินดี")
        ),

        // 22. Vietnamese
        KeyboardLanguage(
            code = "vi",
            nativeName = "Tiếng Việt",
            arabicName = "الفيتنامية",
            shortBadge = "VI",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                listOf(
                    k("q"), k("w", listOf("ư")), k("e", listOf("ê", "é", "è", "ẻ", "ẽ", "ẹ")),
                    k("r"), k("t"), k("y", listOf("ý", "ỳ", "ỷ", "ỹ", "ỵ")),
                    k("u", listOf("ư", "ú", "ù", "ủ", "ũ", "ụ")),
                    k("i", listOf("í", "ì", "ỉ", "ĩ", "ị")),
                    k("o", listOf("ô", "ơ", "ó", "ò", "ỏ", "õ", "ọ")), k("p")
                ),
                listOf(
                    k("a", listOf("ă", "â", "á", "à", "ả", "ã", "ạ")),
                    k("s"), k("d", listOf("đ")), k("f"), k("g"), k("h"), k("j"), k("k"), k("l")
                ),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Tiếng Việt")
            ),
            sampleWords = listOf("xin", "chào", "cảm", "ơn", "việt", "nam")
        ),

        // 23. Indonesian / Malay
        KeyboardLanguage(
            code = "id",
            nativeName = "Bahasa Indonesia",
            arabicName = "الإندونيسية والماليزية",
            shortBadge = "ID",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                rowOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Indonesia / Melayu")
            ),
            sampleWords = listOf("halo", "terima", "kasih", "selamat", "pagi", "baik")
        ),

        // 24. Swahili
        KeyboardLanguage(
            code = "sw",
            nativeName = "Kiswahili",
            arabicName = "السواحيلية",
            shortBadge = "SW",
            scriptFamily = ScriptFamily.LATIN,
            isRtl = false,
            hasShift = true,
            rows = listOf(
                rowOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                rowOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf(
                    shiftKey(),
                    k("z"), k("x"), k("c"), k("v"), k("b"), k("n"), k("m"),
                    backspaceKey()
                ),
                bottomRow(",", ".", "Kiswahili")
            ),
            sampleWords = listOf("habari", "asante", "karibu", "nzuri", "jambo")
        )
    )
}
