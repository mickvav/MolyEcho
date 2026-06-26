package com.module.notelycompose.modelDownloader

import com.module.notelycompose.onboarding.data.PreferencesRepository
import kotlinx.coroutines.flow.first

const val NO_MODEL_SELECTION = -1
const val STANDARD_MODEL_SELECTION = 0
const val OPTIMIZED_MODEL_SELECTION = 1
const val MULTILINGUAL_EXTENDED_SELECTION = 3

const val ENGLISH_ACCURATE_SELECTION = 4
const val ENGLISH_FAST_SELECTION = 5
const val RUSSIAN_ACCURATE_SELECTION = 6
const val RUSSIAN_FAST_SELECTION = 7
const val FRENCH_ACCURATE_SELECTION = 8
const val FRENCH_FAST_SELECTION = 9
const val ITALIAN_ACCURATE_SELECTION = 10
const val ITALIAN_FAST_SELECTION = 11
const val SPANISH_ACCURATE_SELECTION = 12
const val SPANISH_FAST_SELECTION = 13
const val UKRAINIAN_ACCURATE_SELECTION = 14
const val UKRAINIAN_FAST_SELECTION = 15
const val IRISH_ACCURATE_SELECTION = 16
const val IRISH_FAST_SELECTION = 17

const val MULTILINGUAL_MODEL = "multi" // used to be "en" in original code but more clear now
const val GERMAN_MODEL = "de"
const val ENGLISH_MODEL = "en"
const val RUSSIAN_MODEL = "ru"
const val FRENCH_MODEL = "fr"
const val ITALIAN_MODEL = "it"
const val SPANISH_MODEL = "es"
const val UKRAINIAN_MODEL = "uk"
const val IRISH_MODEL = "ga"

enum class ModelFormat { GGML, ONNX }

data class TranscriptionModel(
    val name: String,
    val modelType: String,
    val size: String,
    val description: String,
    val url: String?,
    val format: ModelFormat = ModelFormat.GGML,
    /**
     * For ONNX models: list of (local filename, download URL) pairs.
     * Null for single-file GGML models.
     */
    val downloadFiles: List<Pair<String, String>>? = null
) {
    fun getModelDownloadSize(): String = size
    fun getModelDownloadType(): String = modelType

    /** True if the model needs to be downloaded (not a bundled asset). */
    val isDownloadRequired: Boolean
        get() = url != null || downloadFiles != null
}

class ModelSelection(private val preferencesRepository: PreferencesRepository) {

    /**
     * Index layout (stable — constants below depend on these positions):
     *   0  ggml-small.bin                      multilingual (465 MB, GGML)
     *   1  whisper-large-v3-turbo-german/       German "Schnell" (~990 MB, ONNX)
     *   2  ggml-large-v3-turbo-german.bin       German "Genau"  (1.62 GB, GGML)
     *
     * NOTE: ONNX download URLs for model 1 are placeholders.
     * Update with actual HuggingFace URLs after running sherpa-onnx export and uploading.
     * Expected files from: python export-onnx.py --model large-v3-turbo --checkpoint primeline/whisper-large-v3-turbo-german
     */
    private val models = listOf(
        // Index 0 — German Schnell, ONNX via sherpa-onnx
        TranscriptionModel(
            name = "whisper-large-v3-turbo-german",
            modelType = GERMAN_MODEL,
            size = "~990 MB",
            description = "German large-v3-turbo model — fast (ONNX/XNNPACK)",
            url = null,
            format = ModelFormat.ONNX,
            downloadFiles = listOf(
                "large-v3-turbo-encoder.int8.onnx" to "https://huggingface.co/MolyProduction/whisper-large-v3-turbo-german-sherpa-onnx/resolve/main/large-v3-turbo-encoder.int8.onnx",
                "large-v3-turbo-decoder.int8.onnx" to "https://huggingface.co/MolyProduction/whisper-large-v3-turbo-german-sherpa-onnx/resolve/main/large-v3-turbo-decoder.int8.onnx",
                "large-v3-turbo-tokens.txt" to "https://huggingface.co/MolyProduction/whisper-large-v3-turbo-german-sherpa-onnx/resolve/main/large-v3-turbo-tokens.txt"
            )
        ),
        // Index 1 — German Genau GGML
        TranscriptionModel(
            name = "ggml-large-v3-turbo-german.bin",
            modelType = GERMAN_MODEL,
            size = "1.62 GB",
            description = "German large-v3-turbo model (highest accuracy)",
            url = "https://huggingface.co/cstr/whisper-large-v3-turbo-german-ggml/resolve/main/ggml-model.bin",
            format = ModelFormat.GGML
        ),
        // Index 2 — Multilingual GGML
        TranscriptionModel(
            name = "ggml-small.bin",
            modelType = MULTILINGUAL_MODEL,
            size = "465 MB",
            description = "Multilingual model (supports 50+ languages, slower, more-accurate)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-small.bin",
            format = ModelFormat.GGML
        ),
        // Index 3 — English Accurate (Large-v3-Turbo, multilingual but forced to English)
        TranscriptionModel(
            name = "ggml-large-v3-turbo-en.bin",
            modelType = ENGLISH_MODEL,
            size = "1.62 GB",
            description = "English Large-v3-Turbo (SOTA accuracy)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-turbo.bin",
            format = ModelFormat.GGML
        ),
        // Index 4 — English Fast (Tiny English-only, 74 MB)
        TranscriptionModel(
            name = "ggml-tiny.en.bin",
            modelType = ENGLISH_MODEL,
            size = "74 MB",
            description = "English Tiny model (ultra-fast, English-only)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.en.bin",
            format = ModelFormat.GGML
        ),
        // Index 5 — Russian Accurate (fine-tuned Large-v3, q5_0 ~1.03 GB)
        TranscriptionModel(
            name = "ggml-large-v3-russian-q5_0.bin",
            modelType = RUSSIAN_MODEL,
            size = "1.03 GB",
            description = "Russian Large-v3 fine-tune (high accuracy, Q5_0)",
            url = "https://huggingface.co/Pomni/whisper-large-v3-russian-ties-podlodka-v1.2-ggml-allquants/resolve/main/ggml-large-v3-russian-ties-podlodka-v1.2-q5_0.bin",
            format = ModelFormat.GGML
        ),
        // Index 6 — Russian Fast (ggml-podlodka-turbo, Q4_0 quant ~474 Mb)
        TranscriptionModel(
            name = "ggml-podlodka-turbo.bin",
            modelType = RUSSIAN_MODEL,
            size = "474 MB",
            description = "Russian Podlodka-turbo fine-tune (faster, Q4_0)",
            url = "https://huggingface.co/evilfreelancer/whisper-podlodka-turbo-GGUF/resolve/main/ggml-podlodka-turbo-q4_0.bin",
            format = ModelFormat.GGML
        ),
        // Index 7 — French Accurate (bofenghuang large-v3 Q5_0, ~1.03 GB)
        TranscriptionModel(
            name = "ggml-large-v3-french-q5_0.bin",
            modelType = FRENCH_MODEL,
            size = "1.03 GB",
            description = "French Large-v3 fine-tune (highest accuracy, Q5_0)",
            url = "https://huggingface.co/bofenghuang/whisper-large-v3-french/resolve/main/ggml-model-q5_0.bin",
            format = ModelFormat.GGML
        ),
        // Index 8 — French Fast (whisper.cpp tiny multilingual 74 MB, forced to French)
        TranscriptionModel(
            name = "ggml-tiny-fr.bin",
            modelType = FRENCH_MODEL,
            size = "74 MB",
            description = "Multilingual Tiny model forced to French (ultra-fast)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin",
            format = ModelFormat.GGML
        ),
        // Index 9 — Italian Accurate (bofenghuang distilled large-v3, Q5_0)
        TranscriptionModel(
            name = "ggml-large-v3-it-q5_0.bin",
            modelType = ITALIAN_MODEL,
            size = "1.03 GB",
            description = "Italian distilled Large-v3 (Accurate, Q5_0)",
            url = "https://huggingface.co/bofenghuang/whisper-large-v3-distil-it-v0.2/resolve/main/ggml-model-q5_0.bin",
            format = ModelFormat.GGML
        ),
        // Index 10 — Italian Fast (tiny model, forced to Italian)
        TranscriptionModel(
            name = "ggml-tiny-it.bin",
            modelType = ITALIAN_MODEL,
            size = "74 MB",
            description = "Multilingual Tiny model forced to Italian (ultra-fast)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin",
            format = ModelFormat.GGML
        ),
        // Index 11 — Spanish Accurate (large-v3-turbo forced to Spanish)
        TranscriptionModel(
            name = "ggml-large-v3-turbo-es.bin",
            modelType = SPANISH_MODEL,
            size = "1.62 GB",
            description = "Large-v3-Turbo model forced to Spanish (high accuracy)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-turbo.bin",
            format = ModelFormat.GGML
        ),
        // Index 12 — Spanish Fast (medium forced to Spanish, 1.46 GB)
        TranscriptionModel(
            name = "ggml-medium-es.bin",
            modelType = SPANISH_MODEL,
            size = "1.46 GB",
            description = "Medium multilingual model forced to Spanish (balanced speed)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-medium.bin",
            format = ModelFormat.GGML
        ),
        // Index 13 — Ukrainian Accurate (large-v3 forced to Ukrainian, 2.95 GB)
        TranscriptionModel(
            name = "ggml-large-v3-uk.bin",
            modelType = UKRAINIAN_MODEL,
            size = "2.95 GB",
            description = "Large-v3 model forced to Ukrainian (highest accuracy)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3.bin",
            format = ModelFormat.GGML
        ),
        // Index 14 — Ukrainian Fast (medium forced to Ukrainian, 1.46 GB)
        TranscriptionModel(
            name = "ggml-medium-uk.bin",
            modelType = UKRAINIAN_MODEL,
            size = "1.46 GB",
            description = "Medium model forced to Ukrainian (faster)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-medium.bin",
            format = ModelFormat.GGML
        ),
        // Index 15 — Irish Accurate (large-v3-turbo forced to Irish, 1.62 GB)
        TranscriptionModel(
            name = "ggml-large-v3-turbo-ga.bin",
            modelType = IRISH_MODEL,
            size = "1.62 GB",
            description = "Large-v3-Turbo model forced to Irish/Gaelic (accurate)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-turbo.bin",
            format = ModelFormat.GGML
        ),
        // Index 16 — Irish Fast (large-v3 Q5_0 forced to Irish, 1.03 GB)
        TranscriptionModel(
            name = "ggml-large-v3-q5_0-ga.bin",
            modelType = IRISH_MODEL,
            size = "1.03 GB",
            description = "Large-v3 Q5_0 model forced to Irish/Gaelic (faster)",
            url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-q5_0.bin",
            format = ModelFormat.GGML
        ),
    )

    suspend fun getSelectedModel(): TranscriptionModel {
        val modelSelectionValue = preferencesRepository.getModelSelection().first()
        return getModelBySelection(modelSelectionValue)
    }

    fun getDefaultTranscriptionModel() = models[0]

    fun getModelBySelection(selectionConstant: Int): TranscriptionModel {
        return when (selectionConstant) {
            STANDARD_MODEL_SELECTION         -> models[0]
            OPTIMIZED_MODEL_SELECTION        -> models[1]
            MULTILINGUAL_EXTENDED_SELECTION  -> models[2]
            ENGLISH_ACCURATE_SELECTION       -> models[3]
            ENGLISH_FAST_SELECTION           -> models[4]
            RUSSIAN_ACCURATE_SELECTION       -> models[5]
            RUSSIAN_FAST_SELECTION           -> models[6]
            FRENCH_ACCURATE_SELECTION        -> models[7]
            FRENCH_FAST_SELECTION            -> models[8]
            ITALIAN_ACCURATE_SELECTION       -> models[9]
            ITALIAN_FAST_SELECTION           -> models[10]
            SPANISH_ACCURATE_SELECTION       -> models[11]
            SPANISH_FAST_SELECTION           -> models[12]
            UKRAINIAN_ACCURATE_SELECTION     -> models[13]
            UKRAINIAN_FAST_SELECTION         -> models[14]
            IRISH_ACCURATE_SELECTION         -> models[15]
            IRISH_FAST_SELECTION             -> models[16]
            else                             -> models[0]
        }
    }
}
