package com.module.notelycompose.notes.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.module.notelycompose.github.SshKeyGenerator
import com.module.notelycompose.notes.ui.theme.LocalCustomColors
import com.module.notelycompose.onboarding.data.PreferencesRepository
import com.module.notelycompose.platform.PlatformUtils
import de.molyecho.notlyvoice.resources.Res
import de.molyecho.notlyvoice.resources.github_storage_branch
import de.molyecho.notlyvoice.resources.github_storage_branch_hint
import de.molyecho.notlyvoice.resources.github_storage_copy_public_key
import de.molyecho.notlyvoice.resources.github_storage_description
import de.molyecho.notlyvoice.resources.github_storage_generate_key_pair
import de.molyecho.notlyvoice.resources.github_storage_key_generation_failed
import de.molyecho.notlyvoice.resources.github_storage_public_key
import de.molyecho.notlyvoice.resources.github_storage_public_key_hint
import de.molyecho.notlyvoice.resources.github_storage_repository
import de.molyecho.notlyvoice.resources.github_storage_repository_hint
import de.molyecho.notlyvoice.resources.github_storage_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun GitHubStorageSection(
    preferencesRepository: PreferencesRepository = koinInject(),
    sshKeyGenerator: SshKeyGenerator = koinInject(),
    platformUtils: PlatformUtils = koinInject()
) {
    val repositoryUrl by preferencesRepository.getGitHubRepositoryUrl().collectAsState("")
    val branch by preferencesRepository.getGitHubBranch().collectAsState("main")
    val publicKey by preferencesRepository.getGitHubSshPublicKey().collectAsState("")
    val privateKeyPath by preferencesRepository.getGitHubSshPrivateKeyPath().collectAsState("")
    val coroutineScope = rememberCoroutineScope()
    var isGenerating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val keyGenerationFailed = stringResource(Res.string.github_storage_key_generation_failed)

    LaunchedEffect(privateKeyPath) {
        if (privateKeyPath.isNotBlank()) {
            sshKeyGenerator.ensureConfigured(privateKeyPath)
        }
    }

    Column {
        Text(
            text = stringResource(Res.string.github_storage_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = LocalCustomColors.current.bodyContentColor,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
            text = stringResource(Res.string.github_storage_description),
            fontSize = 14.sp,
            color = LocalCustomColors.current.settingsBodyTextColor,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    LocalCustomColors.current.settingsBodyBorderColor,
                    RoundedCornerShape(12.dp)
                ),
            colors = CardDefaults.cardColors(
                containerColor = LocalCustomColors.current.bodyBackgroundColor
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GitHubPreferenceTextField(
                    savedValue = repositoryUrl,
                    onPersist = preferencesRepository::setGitHubRepositoryUrl,
                    label = { Text(stringResource(Res.string.github_storage_repository)) },
                    placeholder = { Text(stringResource(Res.string.github_storage_repository_hint)) }
                )

                GitHubPreferenceTextField(
                    savedValue = branch,
                    onPersist = preferencesRepository::setGitHubBranch,
                    label = { Text(stringResource(Res.string.github_storage_branch)) },
                    placeholder = { Text(stringResource(Res.string.github_storage_branch_hint)) }
                )

                Button(
                    onClick = {
                        coroutineScope.launch {
                            isGenerating = true
                            errorMessage = null
                            sshKeyGenerator.generateKeyPair()
                                .onSuccess { result ->
                                    preferencesRepository.setGitHubSshPublicKey(result.publicKey)
                                    preferencesRepository.setGitHubSshPrivateKeyPath(result.privateKeyPath)
                                }
                                .onFailure {
                                    errorMessage = it.message ?: keyGenerationFailed
                                }
                            isGenerating = false
                        }
                    },
                    enabled = !isGenerating,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(Res.string.github_storage_generate_key_pair))
                    }
                }

                errorMessage?.let { message ->
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        color = LocalCustomColors.current.bodyContentColor
                    )
                }

                if (publicKey.isNotBlank()) {
                    Text(
                        text = stringResource(Res.string.github_storage_public_key),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = LocalCustomColors.current.bodyContentColor
                    )

                    Text(
                        text = stringResource(Res.string.github_storage_public_key_hint),
                        fontSize = 13.sp,
                        color = LocalCustomColors.current.settingsBodyTextColor
                    )

                    Text(
                        text = publicKey,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = LocalCustomColors.current.settingsBodyTextColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                LocalCustomColors.current.settingsBodyBorderColor.copy(alpha = 0.1f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                platformUtils.copyTextToClipboard(publicKey) { _, _ -> }
                            }
                        ) {
                            Text(stringResource(Res.string.github_storage_copy_public_key))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GitHubPreferenceTextField(
    savedValue: String,
    onPersist: suspend (String) -> Unit,
    label: @Composable () -> Unit,
    placeholder: @Composable () -> Unit
) {
    var text by remember { mutableStateOf(savedValue) }
    var isFocused by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(savedValue) {
        if (!isFocused && text != savedValue) {
            text = savedValue
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                val wasFocused = isFocused
                isFocused = focusState.isFocused
                if (wasFocused && !focusState.isFocused) {
                    coroutineScope.launch { onPersist(text) }
                }
            },
        label = label,
        placeholder = placeholder,
        singleLine = true,
        colors = githubTextFieldColors()
    )
}

@Composable
private fun githubTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = LocalCustomColors.current.languageSearchUnfocusedColor,
    unfocusedTextColor = LocalCustomColors.current.languageSearchUnfocusedColor,
    focusedBorderColor = LocalCustomColors.current.settingsBodyBorderColor,
    unfocusedBorderColor = LocalCustomColors.current.settingsBodyBorderColor,
    cursorColor = LocalCustomColors.current.languageSearchUnfocusedColor
)
