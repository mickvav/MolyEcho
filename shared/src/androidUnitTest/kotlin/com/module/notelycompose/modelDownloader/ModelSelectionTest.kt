package com.module.notelycompose.modelDownloader

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import com.module.notelycompose.onboarding.data.PreferencesRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ModelSelection].
 *
 * These tests guard against the class of bugs found in the multilingual model expansion:
 *  1. Selection constants must map to distinct, correctly-typed models.
 *  2. Every model must have a non-null, non-blank download URL (or downloadFiles list).
 *  3. Model names must be unique across the full catalogue.
 *  4. modelType must be a known language/locale code, not empty.
 *  5. Size strings must be present and parseable.
 *  6. Language-specific models must use the correct language code so that
 *     whisper.cpp receives the right `language` parameter.
 */
class ModelSelectionTest {

    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var modelSelection: ModelSelection

    // All valid selection constants
    private val allSelections = listOf(
        STANDARD_MODEL_SELECTION,
        OPTIMIZED_MODEL_SELECTION,
        MULTILINGUAL_EXTENDED_SELECTION,
        ENGLISH_ACCURATE_SELECTION,
        ENGLISH_FAST_SELECTION,
        RUSSIAN_ACCURATE_SELECTION,
        RUSSIAN_FAST_SELECTION,
        FRENCH_ACCURATE_SELECTION,
        FRENCH_FAST_SELECTION,
        ITALIAN_ACCURATE_SELECTION,
        ITALIAN_FAST_SELECTION,
        SPANISH_ACCURATE_SELECTION,
        SPANISH_FAST_SELECTION,
        UKRAINIAN_ACCURATE_SELECTION,
        UKRAINIAN_FAST_SELECTION,
        IRISH_ACCURATE_SELECTION,
        IRISH_FAST_SELECTION,
    )

    @Before
    fun setUp() {
        preferencesRepository = mockk()
        coEvery { preferencesRepository.getModelSelection() } returns flowOf(STANDARD_MODEL_SELECTION)
        modelSelection = ModelSelection(preferencesRepository)
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 1. Every selection constant resolves to a model
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun allSelectionConstants_resolveToAModel() {
        for (selection in allSelections) {
            val model = modelSelection.getModelBySelection(selection)
            assertNotNull("Selection $selection returned null", model)
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 2. Every model has a download source (url OR downloadFiles)
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun allModels_haveDownloadSource() {
        for (selection in allSelections) {
            val model = modelSelection.getModelBySelection(selection)
            val hasSource = !model.url.isNullOrBlank() || !model.downloadFiles.isNullOrEmpty()
            assertTrue(
                "Selection $selection (model '${model.name}') has neither url nor downloadFiles",
                hasSource
            )
        }
    }

    @Test
    fun allModels_urlsAreHttps() {
        for (selection in allSelections) {
            val model = modelSelection.getModelBySelection(selection)
            model.url?.let { url ->
                assertTrue(
                    "Selection $selection (model '${model.name}') URL is not HTTPS: $url",
                    url.startsWith("https://")
                )
            }
            model.downloadFiles?.forEach { (_, url) ->
                assertTrue(
                    "Selection $selection (model '${model.name}') downloadFile URL is not HTTPS: $url",
                    url.startsWith("https://")
                )
            }
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 3. Model names must be unique (downloading two models must not overwrite each other)
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun allModels_haveUniqueNames() {
        val names = allSelections.map { modelSelection.getModelBySelection(it).name }
        val duplicates = names.groupBy { it }.filter { it.value.size > 1 }.keys
        assertTrue(
            "Duplicate model names detected (different selections pointing to same file risk collision): $duplicates",
            duplicates.isEmpty()
        )
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 4. modelType must be a known language code (prevents whisper.cpp getting garbage)
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun allModels_haveKnownModelType() {
        val knownTypes = setOf(
            MULTILINGUAL_MODEL, GERMAN_MODEL, ENGLISH_MODEL, RUSSIAN_MODEL,
            FRENCH_MODEL, ITALIAN_MODEL, SPANISH_MODEL, UKRAINIAN_MODEL, IRISH_MODEL
        )
        for (selection in allSelections) {
            val model = modelSelection.getModelBySelection(selection)
            assertTrue(
                "Selection $selection (model '${model.name}') has unknown modelType '${model.modelType}'",
                model.modelType in knownTypes
            )
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 5. Each language group must have the correct modelType
    //    (prevents the "selected English but whisper gets 'de'" bug)
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun englishModels_haveEnglishModelType() {
        listOf(ENGLISH_ACCURATE_SELECTION, ENGLISH_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$ENGLISH_MODEL' but got '${model.modelType}'",
                ENGLISH_MODEL, model.modelType
            )
        }
    }

    @Test
    fun russianModels_haveRussianModelType() {
        listOf(RUSSIAN_ACCURATE_SELECTION, RUSSIAN_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$RUSSIAN_MODEL' but got '${model.modelType}'",
                RUSSIAN_MODEL, model.modelType
            )
        }
    }

    @Test
    fun frenchModels_haveFrenchModelType() {
        listOf(FRENCH_ACCURATE_SELECTION, FRENCH_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$FRENCH_MODEL' but got '${model.modelType}'",
                FRENCH_MODEL, model.modelType
            )
        }
    }

    @Test
    fun italianModels_haveItalianModelType() {
        listOf(ITALIAN_ACCURATE_SELECTION, ITALIAN_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$ITALIAN_MODEL' but got '${model.modelType}'",
                ITALIAN_MODEL, model.modelType
            )
        }
    }

    @Test
    fun spanishModels_haveSpanishModelType() {
        listOf(SPANISH_ACCURATE_SELECTION, SPANISH_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$SPANISH_MODEL' but got '${model.modelType}'",
                SPANISH_MODEL, model.modelType
            )
        }
    }

    @Test
    fun ukrainianModels_haveUkrainianModelType() {
        listOf(UKRAINIAN_ACCURATE_SELECTION, UKRAINIAN_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$UKRAINIAN_MODEL' but got '${model.modelType}'",
                UKRAINIAN_MODEL, model.modelType
            )
        }
    }

    @Test
    fun irishModels_haveIrishModelType() {
        listOf(IRISH_ACCURATE_SELECTION, IRISH_FAST_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$IRISH_MODEL' but got '${model.modelType}'",
                IRISH_MODEL, model.modelType
            )
        }
    }

    @Test
    fun germanModels_haveGermanModelType() {
        listOf(STANDARD_MODEL_SELECTION, OPTIMIZED_MODEL_SELECTION).forEach { sel ->
            val model = modelSelection.getModelBySelection(sel)
            assertEquals(
                "Selection $sel should have modelType '$GERMAN_MODEL' but got '${model.modelType}'",
                GERMAN_MODEL, model.modelType
            )
        }
    }

    @Test
    fun multilingualModel_hasMultilingualModelType() {
        val model = modelSelection.getModelBySelection(MULTILINGUAL_EXTENDED_SELECTION)
        assertEquals(
            "Multilingual selection should have modelType '$MULTILINGUAL_MODEL' but got '${model.modelType}'",
            MULTILINGUAL_MODEL, model.modelType
        )
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 6. Size descriptions must be non-blank (prevents empty UI labels)
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun allModels_haveNonBlankSizeDescription() {
        for (selection in allSelections) {
            val model = modelSelection.getModelBySelection(selection)
            assertTrue(
                "Selection $selection (model '${model.name}') has blank size",
                model.size.isNotBlank()
            )
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 7. getSelectedModel() uses the stored preference
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun getSelectedModel_returnsModelMatchingStoredPreference() = runBlocking {
        coEvery { preferencesRepository.getModelSelection() } returns flowOf(ENGLISH_ACCURATE_SELECTION)
        val ms = ModelSelection(preferencesRepository)
        val model = ms.getSelectedModel()
        assertEquals(ENGLISH_MODEL, model.modelType)
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 8. Unknown / out of range selection falls back gracefully (not crash)
    // ──────────────────────────────────────────────────────────────────────────

    @Test
    fun unknownSelection_returnsDefaultModel() {
        val model = modelSelection.getModelBySelection(9999)
        assertNotNull("Unknown selection must return a non-null fallback model", model)
    }
}
