package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.GoogleTranslateEngine
import com.example.data.LanguageRegistry
import com.example.data.TextCompositionEngine
import com.example.ime.GlassKeyboardService
import com.example.keyboard.GlassKeyboardController
import com.example.keyboard.KeyboardInputTarget
import com.example.model.GlassThemeStyle
import com.example.model.KeyButtonShape
import com.example.model.KeyDef
import com.example.model.KeyPressEffect
import com.example.model.KeyPressMotion
import com.example.model.KeyTapParticle
import android.os.Bundle
import com.example.model.KeyboardConfig
import com.example.model.KeyboardLayer
import com.example.model.PopupSpeed
import com.example.model.ThemeCategory
import com.example.ui.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Zahraa Keyboard Arabic label`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("كيبورد زهراء", context.getString(R.string.app_name))
    }

    @Test
    fun `main activity launches with welcome developer dialog then renders navigation, live keyboard, and developer section`() {
        AppDestination.entries.forEach { dest ->
            assertTrue(dest.route.isNotBlank())
        }

        // Welcome dialog appears on launch with developer credit
        composeTestRule.onNodeWithTag("welcome_developer_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("تم تطوير هذا التطبيق بواسطة حمزة الإبراهيم").assertIsDisplayed()
        composeTestRule.onNodeWithTag("welcome_dismiss_btn").performClick()
        composeTestRule.onNodeWithTag("welcome_developer_dialog").assertDoesNotExist()

        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_languages").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_glass_studio").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_settings").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_setup_list")
            .performScrollToNode(hasTestTag("glass_keyboard_root"))
        composeTestRule.onNodeWithTag("glass_keyboard_root").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_setup_list")
            .performScrollToNode(hasTestTag("home_developer_card"))
        composeTestRule.onNodeWithTag("home_developer_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_glass_studio").performClick()
        composeTestRule.onNodeWithTag("glass_studio_list")
            .performScrollToNode(hasTestTag("theme_search_input"))
        composeTestRule.onNodeWithTag("theme_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("glass_studio_list")
            .performScrollToNode(hasTestTag("glass_theme_card_SNOW_EMERALD"))
        composeTestRule.onNodeWithTag("glass_theme_card_SNOW_EMERALD").performClick()
        composeTestRule.onNodeWithTag("glass_studio_list")
            .performScrollToNode(hasTestTag("key_motion_card_JELLY"))
        composeTestRule.onNodeWithTag("key_motion_card_JELLY").performClick()
        composeTestRule.onNodeWithTag("glass_studio_list")
            .performScrollToNode(hasTestTag("key_shapes_carousel"))
        composeTestRule.onNodeWithTag("key_shapes_carousel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("key_shape_card_CIRCLE").performClick()

        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("developer_credit_card"))
        composeTestRule.onNodeWithTag("developer_credit_card").assertIsDisplayed()
    }

    @Test
    fun `glass keyboard IME service creates cleanly and supports Android 11 inline autofill`() {
        val service = Robolectric.buildService(GlassKeyboardService::class.java)
            .create()
            .get()
        assertNotNull(service)
        val request = service.onCreateInlineSuggestionsRequest(Bundle.EMPTY)
        assertTrue(request.maxSuggestionCount >= 1)
        assertTrue(request.inlinePresentationSpecs.isNotEmpty())
    }

    @Test
    fun `language registry includes 24 unique languages across major scripts`() {
        val codes = LanguageRegistry.allLanguages.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        assertTrue(LanguageRegistry.allLanguages.size >= 24)
        assertTrue(codes.containsAll(listOf("ar", "en", "fr", "es", "de", "tr", "ru", "ko", "zh", "ja", "hi", "zgh")))
    }

    @Test
    fun `korean hangul jamo composer and chinese pinyin candidates work accurately`() {
        val step1 = TextCompositionEngine.processHangulInput(null, 'ㅎ')
        assertEquals("ㅎ", step1.commitText)
        val step2 = TextCompositionEngine.processHangulInput('ㅎ', 'ㅏ')
        assertEquals(1, step2.deleteBeforeCursor)
        assertEquals("하", step2.commitText)
        val step3 = TextCompositionEngine.processHangulInput('하', 'ㄴ')
        assertEquals(1, step3.deleteBeforeCursor)
        assertEquals("한", step3.commitText)

        val back = TextCompositionEngine.processHangulBackspace('한')
        assertEquals("하", back?.commitText)

        val niCandidates = TextCompositionEngine.getPinyinCandidates("ni")
        assertTrue(niCandidates.contains("你"))
        val haoCandidates = TextCompositionEngine.getPinyinCandidates("hao")
        assertTrue(haoCandidates.contains("好"))
    }

    @Test
    fun `glass themes, motions, particles, press effects, and shapes are complete and distinct`() {
        assertEquals(21, GlassThemeStyle.entries.size)
        assertNotNull(GlassThemeStyle.SNOW_EMERALD.backspaceHighlight)
        assertTrue(GlassThemeStyle.SNOW_EMERALD.enterUsesKeySurface)
        assertNotNull(GlassThemeStyle.SNOW_EMERALD.keyShadowColor)
        assertEquals(5, ThemeCategory.entries.size)
        assertEquals(6, KeyPressEffect.entries.size)
        assertEquals(9, KeyPressMotion.entries.size)
        assertEquals(6, KeyTapParticle.entries.size)
        assertEquals(3, PopupSpeed.entries.size)
        assertEquals(5, KeyButtonShape.entries.size)
        GlassThemeStyle.entries.forEach { theme ->
            assertTrue(theme.titleAr.isNotBlank())
            assertTrue(theme.subtitleAr.isNotBlank())
        }
        val customConfig = KeyboardConfig(
            themeStyle = GlassThemeStyle.CUSTOM,
            customBgHex = 0xFF1A103D,
            customAccentHex = 0xFFF472B6
        )
        val resolvedCustom = customConfig.resolvedTheme()
        assertEquals("ثيمي المخصّص", resolvedCustom.titleAr)
        assertTrue(resolvedCustom.isDark)

        KeyPressEffect.entries.forEach { effect ->
            assertTrue(effect.titleAr.isNotBlank())
            assertTrue(effect.previewColors.size >= 2)
        }
        KeyButtonShape.entries.forEach { shape ->
            assertTrue(shape.titleAr.isNotBlank())
            assertTrue(shape.subtitleAr.isNotBlank())
        }
        assertTrue(KeyButtonShape.ROUNDED_RECT.supportsCustomRadius)
        assertTrue(KeyButtonShape.CUT_CORNER.supportsCustomRadius)
        assertFalse(KeyButtonShape.CIRCLE.supportsCustomRadius)
        assertFalse(KeyButtonShape.SQUARE.supportsCustomRadius)
    }

    @Test
    fun `google translate engine supported languages and cycling avoid duplicate pair`() {
        val codes = GoogleTranslateEngine.supportedLanguages.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        assertTrue(codes.size >= 20)
        assertTrue(codes.containsAll(listOf("ar", "en", "fr", "es", "de", "tr", "ja", "ko", "zh")))

        val nextFromAr = GoogleTranslateEngine.nextOption(currentCode = "ar", excludeCode = "en")
        assertNotEquals("ar", nextFromAr.code)
        assertNotEquals("en", nextFromAr.code)
    }

    @Test
    fun `keyboard controller translate draft captures typed characters and rainbow cycles`() {
        var committed = ""
        val controller = GlassKeyboardController(
            inputTarget = object : KeyboardInputTarget {
                override fun commitText(text: String) { committed += text }
                override fun deleteBeforeCursor(count: Int) {}
                override fun getTextBeforeCursor(length: Int): String = ""
                override fun performEditorActionOrNewline() {}
                override fun switchToNextSystemIme() {}
                override fun openAppSettings() {}
                override fun hideKeyboard() {}
            },
            onSelectLanguage = {}
        )
        val config = KeyboardConfig(activeLanguageCode = "en")

        val c1 = controller.nextRainbowColor()
        val c2 = controller.nextRainbowColor()
        assertNotEquals(c1, c2)

        assertFalse(controller.isTranslateBarOpen)
        controller.toggleTranslateBar(config)
        assertTrue(controller.isTranslateBarOpen)

        controller.onKeyPress(KeyDef("h"), config)
        controller.onKeyPress(KeyDef("i"), config)
        assertEquals("hi", controller.translateDraftText)
        assertEquals("", committed)

        controller.insertTranslatedText()
        assertEquals("hi", committed)
        assertFalse(controller.isTranslateBarOpen)
        assertEquals("", controller.translateDraftText)

        controller.selectLayer(KeyboardLayer.EMOJI)
        assertEquals(KeyboardLayer.EMOJI, controller.currentLayer)
        assertTrue(controller.handleBackPress())
        assertEquals(KeyboardLayer.ALPHA, controller.currentLayer)
        assertFalse(controller.handleBackPress())
    }
}
