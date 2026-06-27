package com.module.notelycompose.notes.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.module.notelycompose.modelDownloader.DownloaderDialog
import com.module.notelycompose.modelDownloader.DownloaderEffect
import com.module.notelycompose.modelDownloader.ModelDownloaderViewModel
import com.module.notelycompose.modelDownloader.ModelSelection
import com.module.notelycompose.modelDownloader.MULTILINGUAL_EXTENDED_SELECTION
import com.module.notelycompose.modelDownloader.NO_MODEL_SELECTION
import com.module.notelycompose.modelDownloader.OPTIMIZED_MODEL_SELECTION
import com.module.notelycompose.modelDownloader.STANDARD_MODEL_SELECTION
import com.module.notelycompose.modelDownloader.ENGLISH_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.ENGLISH_FAST_SELECTION
import com.module.notelycompose.modelDownloader.RUSSIAN_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.RUSSIAN_FAST_SELECTION
import com.module.notelycompose.modelDownloader.FRENCH_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.FRENCH_FAST_SELECTION
import com.module.notelycompose.modelDownloader.ITALIAN_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.ITALIAN_FAST_SELECTION
import com.module.notelycompose.modelDownloader.SPANISH_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.SPANISH_FAST_SELECTION
import com.module.notelycompose.modelDownloader.UKRAINIAN_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.UKRAINIAN_FAST_SELECTION
import com.module.notelycompose.modelDownloader.IRISH_ACCURATE_SELECTION
import com.module.notelycompose.modelDownloader.IRISH_FAST_SELECTION
import com.module.notelycompose.notes.ui.detail.DownloadModelDialog
import com.module.notelycompose.notes.ui.detail.AndroidNoteTopBar
import com.module.notelycompose.notes.ui.detail.IOSNoteTopBar
import com.module.notelycompose.notes.ui.theme.LocalCustomColors
import com.module.notelycompose.onboarding.data.PreferencesRepository
import com.module.notelycompose.platform.getPlatform
import com.module.notelycompose.platform.Transcriber
import de.molyecho.notlyvoice.resources.Res
import de.molyecho.notlyvoice.resources.delete_model
import de.molyecho.notlyvoice.resources.manage_models
import de.molyecho.notlyvoice.resources.model_label_german_accurate
import de.molyecho.notlyvoice.resources.model_label_german_quick
import de.molyecho.notlyvoice.resources.model_label_multilingual_extended
import de.molyecho.notlyvoice.resources.section_label_german
import de.molyecho.notlyvoice.resources.section_label_multilingual
import de.molyecho.notlyvoice.resources.section_label_english
import de.molyecho.notlyvoice.resources.section_label_russian
import de.molyecho.notlyvoice.resources.section_label_french
import de.molyecho.notlyvoice.resources.section_label_italian
import de.molyecho.notlyvoice.resources.section_label_spanish
import de.molyecho.notlyvoice.resources.section_label_ukrainian
import de.molyecho.notlyvoice.resources.section_label_irish
import de.molyecho.notlyvoice.resources.model_label_english_accurate
import de.molyecho.notlyvoice.resources.model_label_english_fast
import de.molyecho.notlyvoice.resources.model_label_russian_accurate
import de.molyecho.notlyvoice.resources.model_label_russian_fast
import de.molyecho.notlyvoice.resources.model_label_french_accurate
import de.molyecho.notlyvoice.resources.model_label_french_fast
import de.molyecho.notlyvoice.resources.model_label_italian_accurate
import de.molyecho.notlyvoice.resources.model_label_italian_fast
import de.molyecho.notlyvoice.resources.model_label_spanish_accurate
import de.molyecho.notlyvoice.resources.model_label_spanish_fast
import de.molyecho.notlyvoice.resources.model_label_ukrainian_accurate
import de.molyecho.notlyvoice.resources.model_label_ukrainian_fast
import de.molyecho.notlyvoice.resources.model_label_irish_accurate
import de.molyecho.notlyvoice.resources.model_label_irish_fast
import de.molyecho.notlyvoice.resources.speech_mode_english_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_english_fast_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_russian_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_russian_fast_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_french_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_french_fast_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_italian_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_italian_fast_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_spanish_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_spanish_fast_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_ukrainian_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_ukrainian_fast_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_irish_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_irish_fast_subtitle
import de.molyecho.notlyvoice.resources.app_name
import de.molyecho.notlyvoice.resources.manage_models_desc
import de.molyecho.notlyvoice.resources.model_cannot_delete
import de.molyecho.notlyvoice.resources.model_info_size
import de.molyecho.notlyvoice.resources.speech_mode_german_accurate_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_german_accurate_title
import de.molyecho.notlyvoice.resources.speech_mode_german_quick_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_german_quick_title
import de.molyecho.notlyvoice.resources.speech_mode_multilingual_subtitle
import de.molyecho.notlyvoice.resources.speech_mode_multilingual_title
import de.molyecho.notlyvoice.resources.speech_mode_status_download
import de.molyecho.notlyvoice.resources.speech_mode_status_ready
import de.molyecho.notlyvoice.resources.speech_recognition
import de.molyecho.notlyvoice.resources.speech_recognition_desc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private const val MODE_GERMAN_QUICK = STANDARD_MODEL_SELECTION
private const val MODE_GERMAN_ACCURATE = OPTIMIZED_MODEL_SELECTION
private const val MODE_MULTILINGUAL_EXTENDED = MULTILINGUAL_EXTENDED_SELECTION
private const val MODE_ENGLISH_ACCURATE = ENGLISH_ACCURATE_SELECTION
private const val MODE_ENGLISH_FAST = ENGLISH_FAST_SELECTION
private const val MODE_RUSSIAN_ACCURATE = RUSSIAN_ACCURATE_SELECTION
private const val MODE_RUSSIAN_FAST = RUSSIAN_FAST_SELECTION
private const val MODE_FRENCH_ACCURATE = FRENCH_ACCURATE_SELECTION
private const val MODE_FRENCH_FAST = FRENCH_FAST_SELECTION
private const val MODE_ITALIAN_ACCURATE = ITALIAN_ACCURATE_SELECTION
private const val MODE_ITALIAN_FAST = ITALIAN_FAST_SELECTION
private const val MODE_SPANISH_ACCURATE = SPANISH_ACCURATE_SELECTION
private const val MODE_SPANISH_FAST = SPANISH_FAST_SELECTION
private const val MODE_UKRAINIAN_ACCURATE = UKRAINIAN_ACCURATE_SELECTION
private const val MODE_UKRAINIAN_FAST = UKRAINIAN_FAST_SELECTION
private const val MODE_IRISH_ACCURATE = IRISH_ACCURATE_SELECTION
private const val MODE_IRISH_FAST = IRISH_FAST_SELECTION

data class ModelOption(
    val title: String,
    val description: String,
    val size: String = ""
)

@Composable
fun ModelSelectionScreen(
    navigateBack: () -> Unit,
    navigateToModelExplanation: () -> Unit,
    preferencesRepository: PreferencesRepository = koinInject(),
    transcriber: Transcriber = koinInject(),
    modelSelectionHelper: ModelSelection = koinInject(),
    downloaderViewModel: ModelDownloaderViewModel = koinViewModel()
) {
    val modelSelection by preferencesRepository.getModelSelection().collectAsState(NO_MODEL_SELECTION)
    val coroutineScope = rememberCoroutineScope()

    // currentMode is derived solely from modelSelection — decoupled from the transcription
    // language so that multilingual models can also produce German output.
    val currentMode = modelSelection

    val readyStates = remember { mutableStateMapOf<Int, Boolean>() }
    val modelSizes = remember { mutableStateMapOf<Int, Long>() }
    var showManageModels by remember { mutableStateOf(false) }
    var isNavigating by remember { mutableStateOf(false) }
    var pendingDownloadMode by remember { mutableStateOf<Int?>(null) }
    var showDownloadProgress by remember { mutableStateOf(false) }
    val downloaderUiState by downloaderViewModel.uiState.collectAsState()

    LaunchedEffect("downloader_effects") {
        downloaderViewModel.effects.collect { effect ->
            when (effect) {
                is DownloaderEffect.ModelsAreReady -> navigateBack()
                is DownloaderEffect.ErrorEffect -> navigateBack() // fallback: download at transcription time
                else -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val allModes = listOf(
                MODE_GERMAN_QUICK, MODE_GERMAN_ACCURATE, MODE_MULTILINGUAL_EXTENDED,
                MODE_ENGLISH_ACCURATE, MODE_ENGLISH_FAST,
                MODE_RUSSIAN_ACCURATE, MODE_RUSSIAN_FAST,
                MODE_FRENCH_ACCURATE, MODE_FRENCH_FAST,
                MODE_ITALIAN_ACCURATE, MODE_ITALIAN_FAST,
                MODE_SPANISH_ACCURATE, MODE_SPANISH_FAST,
                MODE_UKRAINIAN_ACCURATE, MODE_UKRAINIAN_FAST,
                MODE_IRISH_ACCURATE, MODE_IRISH_FAST
            )
            allModes.forEach { mode ->
                val model = modelSelectionHelper.getModelBySelection(mode)
                readyStates[mode] = transcriber.doesModelExists(model.name)
                modelSizes[mode] = transcriber.getModelFileSizeBytes(model.name) / 1024 / 1024
            }
        }
    }

    fun selectMode(mode: Int) {
        if (isNavigating) return
        isNavigating = true
        coroutineScope.launch {
            preferencesRepository.setModelSelection(mode)

            val isReady = readyStates[mode] ?: false
            if (isReady) {
                navigateBack()
            } else {
                isNavigating = false
                pendingDownloadMode = mode
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalCustomColors.current.bodyBackgroundColor)
    ) {
        if (getPlatform().isAndroid) {
            AndroidNoteTopBar(title = "", onNavigateBack = navigateBack)
        } else {
            IOSNoteTopBar(onNavigateBack = navigateBack)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(Res.string.speech_recognition),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = LocalCustomColors.current.bodyContentColor,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = stringResource(Res.string.speech_recognition_desc),
                fontSize = 15.sp,
                color = LocalCustomColors.current.bodyContentColor,
                modifier = Modifier.padding(bottom = 28.dp)
            )

            // ── German models section ──────────────────────────────────────
            SectionLabel(text = stringResource(Res.string.section_label_german))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_GERMAN_QUICK, Res.string.model_label_german_quick, Res.string.speech_mode_german_quick_subtitle),
                    Triple(MODE_GERMAN_ACCURATE, Res.string.model_label_german_accurate, Res.string.speech_mode_german_accurate_subtitle)
                ),
                accentColor = Color(0xFF1565C0),
                onSelect = { selectMode(it) }
            )

            // ── English models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_english))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_ENGLISH_ACCURATE, Res.string.model_label_english_accurate, Res.string.speech_mode_english_accurate_subtitle),
                    Triple(MODE_ENGLISH_FAST, Res.string.model_label_english_fast, Res.string.speech_mode_english_fast_subtitle)
                ),
                accentColor = Color(0xFF2E7D32),
                onSelect = { selectMode(it) }
            )

            // ── Russian models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_russian))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_RUSSIAN_ACCURATE, Res.string.model_label_russian_accurate, Res.string.speech_mode_russian_accurate_subtitle),
                    Triple(MODE_RUSSIAN_FAST, Res.string.model_label_russian_fast, Res.string.speech_mode_russian_fast_subtitle)
                ),
                accentColor = Color(0xFFC62828),
                onSelect = { selectMode(it) }
            )

            // ── French models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_french))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_FRENCH_ACCURATE, Res.string.model_label_french_accurate, Res.string.speech_mode_french_accurate_subtitle),
                    Triple(MODE_FRENCH_FAST, Res.string.model_label_french_fast, Res.string.speech_mode_french_fast_subtitle)
                ),
                accentColor = Color(0xFF0D47A1),
                onSelect = { selectMode(it) }
            )

            // ── Italian models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_italian))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_ITALIAN_ACCURATE, Res.string.model_label_italian_accurate, Res.string.speech_mode_italian_accurate_subtitle),
                    Triple(MODE_ITALIAN_FAST, Res.string.model_label_italian_fast, Res.string.speech_mode_italian_fast_subtitle)
                ),
                accentColor = Color(0xFF2E7D32),
                onSelect = { selectMode(it) }
            )

            // ── Spanish models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_spanish))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_SPANISH_ACCURATE, Res.string.model_label_spanish_accurate, Res.string.speech_mode_spanish_accurate_subtitle),
                    Triple(MODE_SPANISH_FAST, Res.string.model_label_spanish_fast, Res.string.speech_mode_spanish_fast_subtitle)
                ),
                accentColor = Color(0xFFF9A825),
                onSelect = { selectMode(it) }
            )

            // ── Ukrainian models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_ukrainian))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_UKRAINIAN_ACCURATE, Res.string.model_label_ukrainian_accurate, Res.string.speech_mode_ukrainian_accurate_subtitle),
                    Triple(MODE_UKRAINIAN_FAST, Res.string.model_label_ukrainian_fast, Res.string.speech_mode_ukrainian_fast_subtitle)
                ),
                accentColor = Color(0xFF1565C0),
                onSelect = { selectMode(it) }
            )

            // ── Irish models section ──────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_irish))

            ModelSection(
                readyStates = readyStates,
                currentMode = currentMode,
                modes = listOf(
                    Triple(MODE_IRISH_ACCURATE, Res.string.model_label_irish_accurate, Res.string.speech_mode_irish_accurate_subtitle),
                    Triple(MODE_IRISH_FAST, Res.string.model_label_irish_fast, Res.string.speech_mode_irish_fast_subtitle)
                ),
                accentColor = Color(0xFF2E7D32),
                onSelect = { selectMode(it) }
            )


            // ── Multilingual section ───────────────────────────────────────
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(Res.string.section_label_multilingual))

            SpeechModeCard(
                title = stringResource(Res.string.speech_mode_multilingual_title),
                subtitle = stringResource(Res.string.speech_mode_multilingual_subtitle),
                statusText = if (readyStates[MODE_MULTILINGUAL_EXTENDED] == true) stringResource(Res.string.speech_mode_status_ready)
                             else stringResource(Res.string.speech_mode_status_download),
                statusReady = readyStates[MODE_MULTILINGUAL_EXTENDED] == true,
                isSelected = currentMode == MODE_MULTILINGUAL_EXTENDED,
                accentColor = Color(0xFF546E7A),
                onClick = { selectMode(MODE_MULTILINGUAL_EXTENDED) },
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // ── Model management ──────────────────────────────────────────
            val anyDeletable = readyStates.values.any { it }
            if (anyDeletable) {
                ManageModelsSection(
                    showManageModels = showManageModels,
                    onToggle = { showManageModels = !showManageModels },
                    readyStates = readyStates,
                    modelSizes = modelSizes,
                    modelSelectionHelper = modelSelectionHelper,
                    onDelete = { mode ->
                        coroutineScope.launch {
                            val model = modelSelectionHelper.getModelBySelection(mode)
                            transcriber.deleteModel(model.name)
                            readyStates[mode] = false
                            modelSizes[mode] = 0L
                            if (currentMode == mode) {
                                preferencesRepository.setModelSelection(STANDARD_MODEL_SELECTION)
                            }
                        }
                    }
                )
            }
        }
    }

    pendingDownloadMode?.let { mode ->
        val model = modelSelectionHelper.getModelBySelection(mode)
        DownloadModelDialog(
            transcriptionModel = model,
            onDownload = {
                pendingDownloadMode = null
                showDownloadProgress = true
                downloaderViewModel.downloadModelForSettings(model)
            },
            onCancel = {
                pendingDownloadMode = null
                navigateBack()
            }
        )
    }

    if (showDownloadProgress) {
        DownloaderDialog(
            transcriptionModel = downloaderUiState.selectedModel,
            downloaderUiState = downloaderUiState,
            onDismiss = {}
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = LocalCustomColors.current.bodyContentColor,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun ModelSection(
    readyStates: Map<Int, Boolean>,
    currentMode: Int,
    modes: List<Triple<Int, org.jetbrains.compose.resources.StringResource, org.jetbrains.compose.resources.StringResource>>,
    accentColor: Color,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        modes.forEach { (mode, titleRes, subtitleRes) ->
            SpeechModeCard(
                title = stringResource(titleRes),
                subtitle = stringResource(subtitleRes),
                statusText = if (readyStates[mode] == true) stringResource(Res.string.speech_mode_status_ready)
                else stringResource(Res.string.speech_mode_status_download),
                statusReady = readyStates[mode] == true,
                isSelected = currentMode == mode,
                accentColor = accentColor,
                onClick = { onSelect(mode) }
            )
        }
    }
}

@Composable
private fun SpeechModeCard(
    title: String,
    subtitle: String,
    statusText: String,
    statusReady: Boolean,
    isSelected: Boolean,
    accentColor: Color,
    onClick: (() -> Unit)?,
    expandedContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
                } else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = LocalCustomColors.current.modelSelectionBgColor
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(2.dp, accentColor)
        } else {
            androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalCustomColors.current.bodyContentColor,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = LocalCustomColors.current.modelSelectionDescColor,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.End) {
                    StatusBadge(text = statusText, isReady = statusReady)
                    if (onClick != null) {
                        RadioButton(
                            selected = isSelected,
                            onClick = onClick,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = accentColor,
                                unselectedColor = Color.Gray
                            ),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            if (expandedContent != null) {
                expandedContent()
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, isReady: Boolean) {
    val bgColor = if (isReady) Color(0xFF1B5E20).copy(alpha = 0.1f) else Color(0xFF1565C0).copy(alpha = 0.1f)
    val textColor = if (isReady) Color(0xFF2E7D32) else Color(0xFF1565C0)
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = text, fontSize = 12.sp, color = textColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SubOptionRow(
    label: String,
    isSelected: Boolean,
    isReady: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color(0xFF546E7A),
                unselectedColor = Color.Gray
            )
        )
        Text(
            text = label,
            fontSize = 14.sp,
            color = LocalCustomColors.current.bodyContentColor,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp)
        )
        if (!isReady) {
            StatusBadge(
                text = "⬇",
                isReady = false
            )
        }
    }
}

@Composable
private fun ManageModelsSection(
    showManageModels: Boolean,
    onToggle: () -> Unit,
    readyStates: Map<Int, Boolean>,
    modelSizes: Map<Int, Long>,
    modelSelectionHelper: ModelSelection,
    onDelete: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.manage_models),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = LocalCustomColors.current.bodyContentColor
                )
                Text(
                    text = stringResource(Res.string.manage_models_desc),
                    fontSize = 13.sp,
                    color = LocalCustomColors.current.modelSelectionDescColor
                )
            }
            Text(
                text = if (showManageModels) "▲" else "▼",
                color = LocalCustomColors.current.modelSelectionDescColor
            )
        }

        AnimatedVisibility(
            visible = showManageModels,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                readyStates.filter { it.value }.keys.forEach { mode ->
                    val model = modelSelectionHelper.getModelBySelection(mode)
                    val labelRes = when (mode) {
                        MODE_GERMAN_QUICK -> Res.string.model_label_german_quick
                        MODE_GERMAN_ACCURATE -> Res.string.model_label_german_accurate
                        MODE_MULTILINGUAL_EXTENDED -> Res.string.model_label_multilingual_extended
                        MODE_ENGLISH_ACCURATE -> Res.string.model_label_english_accurate
                        MODE_ENGLISH_FAST -> Res.string.model_label_english_fast
                        MODE_RUSSIAN_ACCURATE -> Res.string.model_label_russian_accurate
                        MODE_RUSSIAN_FAST -> Res.string.model_label_russian_fast
                        MODE_FRENCH_ACCURATE -> Res.string.model_label_french_accurate
                        MODE_FRENCH_FAST -> Res.string.model_label_french_fast
                        MODE_ITALIAN_ACCURATE -> Res.string.model_label_italian_accurate
                        MODE_ITALIAN_FAST -> Res.string.model_label_italian_fast
                        MODE_SPANISH_ACCURATE -> Res.string.model_label_spanish_accurate
                        MODE_SPANISH_FAST -> Res.string.model_label_spanish_fast
                        MODE_UKRAINIAN_ACCURATE -> Res.string.model_label_ukrainian_accurate
                        MODE_UKRAINIAN_FAST -> Res.string.model_label_ukrainian_fast
                        MODE_IRISH_ACCURATE -> Res.string.model_label_irish_accurate
                        MODE_IRISH_FAST -> Res.string.model_label_irish_fast
                        else -> Res.string.app_name // fallback
                    }
                    ModelManagementRow(
                        name = stringResource(labelRes),
                        sizeMB = modelSizes[mode] ?: 0L,
                        isDeletable = true,
                        onDelete = { onDelete(mode) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModelManagementRow(
    name: String,
    sizeMB: Long,
    isDeletable: Boolean,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 14.sp, color = LocalCustomColors.current.bodyContentColor)
            if (sizeMB > 0) {
                Text(
                    text = stringResource(Res.string.model_info_size, sizeMB.toString()),
                    fontSize = 12.sp,
                    color = LocalCustomColors.current.modelSelectionDescColor
                )
            }
        }
        if (isDeletable) {
            TextButton(onClick = onDelete) {
                Text(
                    text = stringResource(Res.string.delete_model),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }
        } else {
            Text(
                text = stringResource(Res.string.model_cannot_delete),
                fontSize = 12.sp,
                color = LocalCustomColors.current.modelSelectionDescColor,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}
