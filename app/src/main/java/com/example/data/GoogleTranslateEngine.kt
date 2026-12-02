package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class TranslateLanguageOption(
    val code: String,
    val mlKitCode: String,
    val arabicName: String,
    val nativeName: String
)

sealed class TranslationResult {
    data class Success(val translatedText: String) : TranslationResult()
    data class Error(val messageAr: String) : TranslationResult()
}

object GoogleTranslateEngine {

    val supportedLanguages: List<TranslateLanguageOption> = listOf(
        TranslateLanguageOption("ar", TranslateLanguage.ARABIC, "العربية", "العربية"),
        TranslateLanguageOption("en", TranslateLanguage.ENGLISH, "الإنجليزية", "English"),
        TranslateLanguageOption("fr", TranslateLanguage.FRENCH, "الفرنسية", "Français"),
        TranslateLanguageOption("es", TranslateLanguage.SPANISH, "الإسبانية", "Español"),
        TranslateLanguageOption("de", TranslateLanguage.GERMAN, "الألمانية", "Deutsch"),
        TranslateLanguageOption("tr", TranslateLanguage.TURKISH, "التركية", "Türkçe"),
        TranslateLanguageOption("it", TranslateLanguage.ITALIAN, "الإيطالية", "Italiano"),
        TranslateLanguageOption("pt", TranslateLanguage.PORTUGUESE, "البرتغالية", "Português"),
        TranslateLanguageOption("fa", TranslateLanguage.PERSIAN, "الفارسية", "فارسی"),
        TranslateLanguageOption("ur", TranslateLanguage.URDU, "الأردية", "اردو"),
        TranslateLanguageOption("ru", TranslateLanguage.RUSSIAN, "الروسية", "Русский"),
        TranslateLanguageOption("uk", TranslateLanguage.UKRAINIAN, "الأوكرانية", "Українська"),
        TranslateLanguageOption("el", TranslateLanguage.GREEK, "اليونانية", "Ελληνικά"),
        TranslateLanguageOption("hi", TranslateLanguage.HINDI, "الهندية", "हिन्दी"),
        TranslateLanguageOption("bn", TranslateLanguage.BENGALI, "البنغالية", "বাংলা"),
        TranslateLanguageOption("ja", TranslateLanguage.JAPANESE, "اليابانية", "日本語"),
        TranslateLanguageOption("ko", TranslateLanguage.KOREAN, "الكورية", "한국어"),
        TranslateLanguageOption("zh", TranslateLanguage.CHINESE, "الصينية", "中文"),
        TranslateLanguageOption("th", TranslateLanguage.THAI, "التايلاندية", "ไทย"),
        TranslateLanguageOption("vi", TranslateLanguage.VIETNAMESE, "الفيتنامية", "Tiếng Việt"),
        TranslateLanguageOption("id", TranslateLanguage.INDONESIAN, "الإندونيسية", "Indonesia"),
        TranslateLanguageOption("sw", TranslateLanguage.SWAHILI, "السواحيلية", "Kiswahili")
    )

    private val byCode = supportedLanguages.associateBy { it.code }

    fun getOption(code: String): TranslateLanguageOption =
        byCode[code] ?: supportedLanguages.first()

    fun nextOption(currentCode: String, excludeCode: String): TranslateLanguageOption {
        val idx = supportedLanguages.indexOfFirst { it.code == currentCode }
        val start = if (idx < 0) 0 else idx
        for (offset in 1..supportedLanguages.size) {
            val candidate = supportedLanguages[(start + offset) % supportedLanguages.size]
            if (candidate.code != excludeCode) return candidate
        }
        return supportedLanguages.first()
    }

    suspend fun translateText(
        text: String,
        sourceCode: String,
        targetCode: String
    ): TranslationResult {
        val clean = text.trim()
        if (clean.isEmpty()) return TranslationResult.Success("")
        if (sourceCode == targetCode) return TranslationResult.Success(clean)

        val src = getOption(sourceCode)
        val dst = getOption(targetCode)

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(src.mlKitCode)
            .setTargetLanguage(dst.mlKitCode)
            .build()

        val translator = Translation.getClient(options)
        return try {
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions).awaitTask()
            val translated = translator.translate(clean).awaitTask()
            TranslationResult.Success(translated)
        } catch (e: Exception) {
            TranslationResult.Error(
                "تعذر إتمام الترجمة حالياً. تأكد من الاتصال بالإنترنت عند تنزيل حزمة اللغة لأول مرة."
            )
        } finally {
            translator.close()
        }
    }

    fun openInGoogleTranslate(context: Context, text: String, sourceCode: String, targetCode: String) {
        val src = getOption(sourceCode).mlKitCode
        val dst = getOption(targetCode).mlKitCode
        val encodedText = Uri.encode(text)
        val webUri = Uri.parse("https://translate.google.com/?sl=$src&tl=$dst&text=$encodedText&op=translate")

        val appIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
            setPackage("com.google.android.apps.translate")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launchedApp = runCatching {
            context.startActivity(appIntent)
            true
        }.getOrDefault(false)

        if (!launchedApp) {
            val browserIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(browserIntent) }
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { error ->
            if (cont.isActive) cont.resumeWithException(error)
        }
    }
}
