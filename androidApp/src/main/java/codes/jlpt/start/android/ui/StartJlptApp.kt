package codes.jlpt.start.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import codes.jlpt.start.android.analytics.AppAnalytics
import codes.jlpt.start.android.ui.theme.StartJlptTheme
import codes.jlpt.start.app.SharedApp
import codes.jlpt.start.core.designtoken.ColorTokens
import codes.jlpt.start.core.designtoken.RadiusTokens
import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.presentation.contract.AuthEffect
import codes.jlpt.start.features.auth.presentation.contract.AuthIntent
import codes.jlpt.start.features.auth.presentation.contract.AuthState
import codes.jlpt.start.features.auth.presentation.contract.AuthStep
import codes.jlpt.start.features.content.domain.model.CoursesAvailability
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.presentation.contract.LearningEffect
import codes.jlpt.start.features.learning.presentation.contract.LearningIntent
import codes.jlpt.start.features.learning.presentation.contract.LearningScreen
import codes.jlpt.start.features.learning.presentation.contract.LearningState
import codes.jlpt.start.features.practice.presentation.contract.PracticeEffect
import codes.jlpt.start.features.practice.presentation.contract.PracticeIntent
import codes.jlpt.start.features.practice.presentation.contract.PracticeState
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import codes.jlpt.start.features.user.domain.model.UserStats
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private enum class ContentFeedType {
    Vocabulary,
    Grammar,
    Kanji,
    Example,
}

@Composable
fun StartJlptApp() {
    StartJlptTheme {
        val authStore = remember { SharedApp.authStore() }
        val learningStore = remember { SharedApp.learningStore() }
        val practiceStore = remember { SharedApp.practiceStore() }
        val snackbarHostState = remember { SnackbarHostState() }

        var authState by remember { mutableStateOf(AuthState()) }

        LaunchedEffect(authStore) {
            authStore.state.collectLatest { state ->
                authState = state
            }
        }

        LaunchedEffect(authStore) {
            authStore.effects.collectLatest { effect ->
                when (effect) {
                    AuthEffect.NavigateHome -> {
                        AppAnalytics.trackEvent("auth_login_success")
                        learningStore.dispatch(LearningIntent.LoadHome())
                    }

                    AuthEffect.NavigateLogin -> {
                        AppAnalytics.trackEvent("auth_logout_success")
                    }

                    is AuthEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
                }
            }
        }

        LaunchedEffect(learningStore) {
            learningStore.effects.collectLatest { effect ->
                when (effect) {
                    is LearningEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
                    is LearningEffect.NavigateToUnit -> Unit
                    LearningEffect.NavigateToHome -> Unit
                }
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color(ColorTokens.bg),
        ) { padding ->
            if (authState.step == AuthStep.Authenticated) {
                HomeScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    userName = authState.user?.displayName?.ifBlank { authState.user?.email ?: "" }
                        ?: "Learner",
                    learningStore = learningStore,
                    practiceStore = practiceStore,
                    onLogout = {
                        authStore.dispatch(AuthIntent.Logout)
                    },
                )
            } else {
                AuthScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    state = authState,
                    onIntent = authStore::dispatch,
                )
            }
        }
    }
}

@Composable
private fun AuthScreen(
    modifier: Modifier,
    state: AuthState,
    onIntent: (AuthIntent) -> Unit,
) {
    var email by remember { mutableStateOf(state.email) }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }

    val verticalState = rememberScrollState()

    Column(
        modifier = modifier
            .background(Color(ColorTokens.bg))
            .verticalScroll(verticalState)
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "JLPT Start",
            fontWeight = FontWeight.Bold,
            color = Color(ColorTokens.ink),
        )
        Text(
            text = "Learn Japanese with a clean, consistent KMP stack",
            color = Color(ColorTokens.muted),
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
            shape = RoundedCornerShape(RadiusTokens.card.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.step == AuthStep.VerifyOtp) {
                    Text(text = "Verify OTP", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                    )
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = otp,
                        onValueChange = { otp = it },
                        label = { Text("OTP code") },
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientButton(
                            text = "Verify",
                            loading = state.loading,
                            onClick = {
                                onIntent(AuthIntent.VerifyOtp(email = email, otp = otp))
                                AppAnalytics.trackEvent("auth_verify_otp_submit")
                            },
                        )
                        OutlinedButton(onClick = { onIntent(AuthIntent.ResendOtp(email = email)) }) {
                            Text("Resend")
                        }
                    }
                } else {
                    Text(text = "Sign in", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                    )
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                    )
                    GradientButton(
                        text = "Login",
                        loading = state.loading,
                        onClick = {
                            onIntent(AuthIntent.Login(email = email, password = password))
                            AppAnalytics.trackEvent("auth_login_submit")
                        },
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "New account", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display name") },
                    )
                    OutlinedButton(
                        onClick = {
                            onIntent(
                                AuthIntent.Register(
                                    email = email,
                                    password = password,
                                    displayName = displayName,
                                )
                            )
                            AppAnalytics.trackEvent("auth_register_submit")
                        }
                    ) {
                        Text("Register and receive OTP")
                    }
                }

                val uiError = state.error
                if (uiError != null) {
                    Text(text = uiError.message, color = Color(ColorTokens.error))
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    userName: String,
    learningStore: codes.jlpt.start.features.learning.presentation.store.LearningStore,
    practiceStore: codes.jlpt.start.features.practice.presentation.store.PracticeStore,
    onLogout: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    var loadingStats by remember { mutableStateOf(true) }
    var stats by remember { mutableStateOf<UserStats?>(null) }
    var statsError by remember { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loadingProfile by remember { mutableStateOf(true) }
    var profileMessage by remember { mutableStateOf<String?>(null) }
    var profileDisplayNameInput by remember { mutableStateOf("") }
    var profileFirstNameInput by remember { mutableStateOf("") }
    var profileLastNameInput by remember { mutableStateOf("") }
    var profileLevelInput by remember { mutableStateOf("") }
    var profileAvatarContentTypeInput by remember { mutableStateOf("image/png") }
    var profileAvatarFilenameInput by remember { mutableStateOf("avatar.png") }
    var profileAvatarImageIdInput by remember { mutableStateOf("") }
    var updatingProfile by remember { mutableStateOf(false) }
    var requestingAvatarUploadUrl by remember { mutableStateOf(false) }
    var confirmingAvatarUpload by remember { mutableStateOf(false) }
    var clearingAvatar by remember { mutableStateOf(false) }
    var avatarUploadSession by remember { mutableStateOf<AvatarUploadSession?>(null) }

    var selectedContentFeed by remember { mutableStateOf(ContentFeedType.Vocabulary) }
    var contentLevelInput by remember { mutableStateOf("N5") }
    var contentSearchInput by remember { mutableStateOf("") }
    var contentOrderingInput by remember { mutableStateOf("") }
    var contentPageInput by remember { mutableStateOf("1") }
    var contentPageSizeInput by remember { mutableStateOf("20") }
    var loadingContent by remember { mutableStateOf(false) }
    var contentMessage by remember { mutableStateOf<String?>(null) }
    var contentTotal by remember { mutableStateOf(0) }
    var contentPreview by remember { mutableStateOf<List<String>>(emptyList()) }
    var loadingCoursesAvailability by remember { mutableStateOf(false) }
    var coursesAvailability by remember { mutableStateOf<CoursesAvailability?>(null) }

    var learningState by remember { mutableStateOf(LearningState()) }
    var practiceState by remember { mutableStateOf(PracticeState()) }
    var practiceMessage by remember { mutableStateOf<String?>(null) }
    var pendingSubmitAttemptId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        loadingStats = true
        when (val result = SharedApp.fetchUserStats()) {
            is DomainResult.Success -> {
                stats = result.value
                statsError = null
                AppAnalytics.trackEvent("user_stats_load_success")
            }

            is DomainResult.Failure -> {
                statsError = result.error.toString()
                AppAnalytics.trackEvent("user_stats_load_failed")
            }
        }
        loadingStats = false

        loadingProfile = true
        when (val result = SharedApp.fetchUserProfile()) {
            is DomainResult.Success -> {
                profile = result.value
                profileDisplayNameInput = result.value.displayName
                profileFirstNameInput = result.value.firstName
                profileLastNameInput = result.value.lastName
                profileLevelInput = result.value.level
                profileAvatarImageIdInput = result.value.avatarImageId.orEmpty()
                profileMessage = null
                AppAnalytics.trackEvent("user_profile_load_success")
            }

            is DomainResult.Failure -> {
                profileMessage = result.error.toString()
                AppAnalytics.trackEvent("user_profile_load_failed")
            }
        }
        loadingProfile = false
    }

    LaunchedEffect(learningStore) {
        learningStore.state.collectLatest { state ->
            learningState = state
        }
    }

    LaunchedEffect(learningStore) {
        learningStore.dispatch(LearningIntent.LoadHome())
    }

    LaunchedEffect(practiceStore) {
        practiceStore.state.collectLatest { state ->
            practiceState = state
        }
    }

    LaunchedEffect(practiceStore) {
        practiceStore.effects.collectLatest { effect ->
            when (effect) {
                is PracticeEffect.NavigateToResult -> {
                    practiceMessage = "Attempt #${effect.attemptId} submitted."
                    pendingSubmitAttemptId = null
                    AppAnalytics.trackEvent("practice_submit_success")
                }

                is PracticeEffect.ShowError -> {
                    practiceMessage = effect.message
                    AppAnalytics.trackEvent("practice_submit_failed")
                }

                PracticeEffect.ShowSubmitConfirm -> {
                    pendingSubmitAttemptId = practiceState.attemptId
                }
            }
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Xin chao, $userName",
            fontWeight = FontWeight.Bold,
            color = Color(ColorTokens.ink),
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
            shape = RoundedCornerShape(RadiusTokens.card.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (loadingStats) {
                    CircularProgressIndicator()
                } else if (statsError != null) {
                    Text(text = statsError ?: "Unknown error", color = Color(ColorTokens.error))
                } else {
                    Text(text = "Level: ${stats?.level ?: "-"}")
                    Text(text = "Streak: ${stats?.streak ?: 0}")
                    Text(text = "Last study: ${stats?.lastStudyDate ?: "-"}")
                    Text(text = "Display name: ${stats?.displayName ?: "-"}")
                }
            }
        }

        LearningHomeSection(
            state = learningState,
            onIntent = learningStore::dispatch,
        )

        if (learningState.screen == LearningScreen.UnitDetail && learningState.selectedUnit != null) {
            UnitDetailSection(
                state = learningState,
                onIntent = learningStore::dispatch,
            )
        }

        PracticeAttemptSection(
            state = practiceState,
            message = practiceMessage,
            pendingSubmitAttemptId = pendingSubmitAttemptId,
            onIntent = practiceStore::dispatch,
            onConsumeMessage = { practiceMessage = null },
            onDismissSubmitConfirm = { pendingSubmitAttemptId = null },
            onConfirmSubmit = { attemptId ->
                pendingSubmitAttemptId = null
                practiceStore.dispatch(PracticeIntent.ConfirmSubmit(attemptId))
            },
        )

        ProfileManagementSection(
            profile = profile,
            loadingProfile = loadingProfile,
            profileMessage = profileMessage,
            profileDisplayNameInput = profileDisplayNameInput,
            onProfileDisplayNameChange = { profileDisplayNameInput = it },
            profileFirstNameInput = profileFirstNameInput,
            onProfileFirstNameChange = { profileFirstNameInput = it },
            profileLastNameInput = profileLastNameInput,
            onProfileLastNameChange = { profileLastNameInput = it },
            profileLevelInput = profileLevelInput,
            onProfileLevelChange = { profileLevelInput = it },
            profileAvatarContentTypeInput = profileAvatarContentTypeInput,
            onProfileAvatarContentTypeChange = { profileAvatarContentTypeInput = it },
            profileAvatarFilenameInput = profileAvatarFilenameInput,
            onProfileAvatarFilenameChange = { profileAvatarFilenameInput = it },
            profileAvatarImageIdInput = profileAvatarImageIdInput,
            onProfileAvatarImageIdChange = { profileAvatarImageIdInput = it },
            avatarUploadSession = avatarUploadSession,
            updatingProfile = updatingProfile,
            requestingAvatarUploadUrl = requestingAvatarUploadUrl,
            confirmingAvatarUpload = confirmingAvatarUpload,
            clearingAvatar = clearingAvatar,
            onRefreshProfile = {
                coroutineScope.launch {
                    loadingProfile = true
                    when (val result = SharedApp.fetchUserProfile()) {
                        is DomainResult.Success -> {
                            profile = result.value
                            profileDisplayNameInput = result.value.displayName
                            profileFirstNameInput = result.value.firstName
                            profileLastNameInput = result.value.lastName
                            profileLevelInput = result.value.level
                            profileAvatarImageIdInput = result.value.avatarImageId.orEmpty()
                            profileMessage = "Profile refreshed."
                            AppAnalytics.trackEvent("user_profile_refresh_success")
                        }

                        is DomainResult.Failure -> {
                            profileMessage = result.error.toString()
                            AppAnalytics.trackEvent("user_profile_refresh_failed")
                        }
                    }
                    loadingProfile = false
                }
            },
            onUpdateProfile = {
                coroutineScope.launch {
                    updatingProfile = true
                    profileMessage = null
                    val update = UserProfileUpdate(
                        displayName = profileDisplayNameInput.trim().ifBlank { null },
                        firstName = profileFirstNameInput.trim().ifBlank { null },
                        lastName = profileLastNameInput.trim().ifBlank { null },
                        level = profileLevelInput.trim().ifBlank { null },
                    )

                    when (val result = SharedApp.updateUserProfile(update)) {
                        is DomainResult.Success -> {
                            profile = result.value
                            profileDisplayNameInput = result.value.displayName
                            profileFirstNameInput = result.value.firstName
                            profileLastNameInput = result.value.lastName
                            profileLevelInput = result.value.level
                            profileAvatarImageIdInput = result.value.avatarImageId.orEmpty()
                            profileMessage = "Profile updated."
                            AppAnalytics.trackEvent("user_profile_update_success")
                        }

                        is DomainResult.Failure -> {
                            profileMessage = result.error.toString()
                            AppAnalytics.trackEvent("user_profile_update_failed")
                        }
                    }
                    updatingProfile = false
                }
            },
            onRequestAvatarUploadUrl = {
                coroutineScope.launch {
                    requestingAvatarUploadUrl = true
                    profileMessage = null
                    when (
                        val result = SharedApp.requestAvatarUploadUrl(
                            contentType = profileAvatarContentTypeInput.trim().ifBlank { null },
                            filename = profileAvatarFilenameInput.trim().ifBlank { null },
                        )
                    ) {
                        is DomainResult.Success -> {
                            avatarUploadSession = result.value
                            profileAvatarImageIdInput = result.value.imageId
                            profileMessage = "Upload URL generated. Upload bytes, then confirm."
                            AppAnalytics.trackEvent("avatar_upload_url_success")
                        }

                        is DomainResult.Failure -> {
                            profileMessage = result.error.toString()
                            AppAnalytics.trackEvent("avatar_upload_url_failed")
                        }
                    }
                    requestingAvatarUploadUrl = false
                }
            },
            onConfirmAvatarUpload = {
                coroutineScope.launch {
                    val imageId = profileAvatarImageIdInput.trim()
                    if (imageId.isEmpty()) {
                        profileMessage = "Image ID is required."
                        return@launch
                    }

                    confirmingAvatarUpload = true
                    profileMessage = null
                    when (val result = SharedApp.confirmAvatarUpload(imageId)) {
                        is DomainResult.Success -> {
                            profileMessage = "Avatar confirmed."
                            profile = profile?.copy(
                                avatar = result.value.avatar,
                                avatarImageId = result.value.avatarImageId,
                            )
                            profileAvatarImageIdInput = result.value.avatarImageId.orEmpty()
                            AppAnalytics.trackEvent("avatar_confirm_success")
                        }

                        is DomainResult.Failure -> {
                            profileMessage = result.error.toString()
                            AppAnalytics.trackEvent("avatar_confirm_failed")
                        }
                    }
                    confirmingAvatarUpload = false
                }
            },
            onClearAvatar = {
                coroutineScope.launch {
                    clearingAvatar = true
                    profileMessage = null
                    when (val result = SharedApp.clearAvatar()) {
                        is DomainResult.Success -> {
                            profileMessage = "Avatar cleared."
                            profile = profile?.copy(avatar = null, avatarImageId = null)
                            profileAvatarImageIdInput = ""
                            AppAnalytics.trackEvent("avatar_clear_success")
                        }

                        is DomainResult.Failure -> {
                            profileMessage = result.error.toString()
                            AppAnalytics.trackEvent("avatar_clear_failed")
                        }
                    }
                    clearingAvatar = false
                }
            },
        )

        ContentReadSection(
            selectedContentFeed = selectedContentFeed,
            onSelectFeed = { selectedContentFeed = it },
            contentLevelInput = contentLevelInput,
            onContentLevelChange = { contentLevelInput = it },
            contentSearchInput = contentSearchInput,
            onContentSearchChange = { contentSearchInput = it },
            contentOrderingInput = contentOrderingInput,
            onContentOrderingChange = { contentOrderingInput = it },
            contentPageInput = contentPageInput,
            onContentPageChange = { contentPageInput = it },
            contentPageSizeInput = contentPageSizeInput,
            onContentPageSizeChange = { contentPageSizeInput = it },
            loadingContent = loadingContent,
            contentMessage = contentMessage,
            contentTotal = contentTotal,
            contentPreview = contentPreview,
            loadingCoursesAvailability = loadingCoursesAvailability,
            coursesAvailability = coursesAvailability,
            onLoadFeed = {
                coroutineScope.launch {
                    val page = contentPageInput.trim().toIntOrNull()
                    val pageSize = contentPageSizeInput.trim().toIntOrNull()
                    if (page == null || page <= 0) {
                        contentMessage = "Page must be a positive number."
                        return@launch
                    }
                    if (pageSize == null || pageSize <= 0) {
                        contentMessage = "Page size must be a positive number."
                        return@launch
                    }

                    loadingContent = true
                    contentMessage = null
                    val level = parseJlptLevelOrNull(contentLevelInput)
                    val search = contentSearchInput.trim().ifBlank { null }
                    val ordering = contentOrderingInput.trim().ifBlank { null }

                    when (selectedContentFeed) {
                        ContentFeedType.Vocabulary -> {
                            when (
                                val result = SharedApp.fetchVocabulary(
                                    level = level,
                                    search = search,
                                    ordering = ordering,
                                    page = page,
                                    pageSize = pageSize,
                                )
                            ) {
                                is DomainResult.Success -> {
                                    contentTotal = result.value.total
                                    contentPreview = result.value.items.take(8).map { item ->
                                        "${item.word} • ${item.meaning ?: "-"} • ${item.level.name}"
                                    }
                                    contentMessage = "Vocabulary loaded."
                                    AppAnalytics.trackEvent("content_vocabulary_load_success")
                                }

                                is DomainResult.Failure -> {
                                    contentMessage = result.error.toString()
                                    contentPreview = emptyList()
                                    AppAnalytics.trackEvent("content_vocabulary_load_failed")
                                }
                            }
                        }

                        ContentFeedType.Grammar -> {
                            when (
                                val result = SharedApp.fetchGrammar(
                                    level = level,
                                    search = search,
                                    ordering = ordering,
                                    page = page,
                                    pageSize = pageSize,
                                )
                            ) {
                                is DomainResult.Success -> {
                                    contentTotal = result.value.total
                                    contentPreview = result.value.items.take(8).map { item ->
                                        "${item.title} • ${item.meaning ?: "-"} • ${item.level.name}"
                                    }
                                    contentMessage = "Grammar loaded."
                                    AppAnalytics.trackEvent("content_grammar_load_success")
                                }

                                is DomainResult.Failure -> {
                                    contentMessage = result.error.toString()
                                    contentPreview = emptyList()
                                    AppAnalytics.trackEvent("content_grammar_load_failed")
                                }
                            }
                        }

                        ContentFeedType.Kanji -> {
                            when (
                                val result = SharedApp.fetchKanjis(
                                    level = level,
                                    search = search,
                                    ordering = ordering,
                                    page = page,
                                    pageSize = pageSize,
                                )
                            ) {
                                is DomainResult.Success -> {
                                    contentTotal = result.value.total
                                    contentPreview = result.value.items.take(8).map { item ->
                                        "${item.symbol} • ${item.meaning ?: "-"} • ${item.level.name}"
                                    }
                                    contentMessage = "Kanjis loaded."
                                    AppAnalytics.trackEvent("content_kanji_load_success")
                                }

                                is DomainResult.Failure -> {
                                    contentMessage = result.error.toString()
                                    contentPreview = emptyList()
                                    AppAnalytics.trackEvent("content_kanji_load_failed")
                                }
                            }
                        }

                        ContentFeedType.Example -> {
                            when (
                                val result = SharedApp.fetchExamples(
                                    search = search,
                                    ordering = ordering,
                                    page = page,
                                    pageSize = pageSize,
                                )
                            ) {
                                is DomainResult.Success -> {
                                    contentTotal = result.value.total
                                    contentPreview = result.value.items.take(8).map { item ->
                                        "${item.content} • ${item.meaning ?: "-"}"
                                    }
                                    contentMessage = "Examples loaded."
                                    AppAnalytics.trackEvent("content_example_load_success")
                                }

                                is DomainResult.Failure -> {
                                    contentMessage = result.error.toString()
                                    contentPreview = emptyList()
                                    AppAnalytics.trackEvent("content_example_load_failed")
                                }
                            }
                        }
                    }

                    loadingContent = false
                }
            },
            onCheckCourses = {
                coroutineScope.launch {
                    loadingCoursesAvailability = true
                    when (val result = SharedApp.fetchCoursesAvailability()) {
                        is DomainResult.Success -> {
                            coursesAvailability = result.value
                            AppAnalytics.trackEvent("content_courses_status_success")
                        }

                        is DomainResult.Failure -> {
                            contentMessage = result.error.toString()
                            AppAnalytics.trackEvent("content_courses_status_failed")
                        }
                    }
                    loadingCoursesAvailability = false
                }
            },
        )

        OutlinedButton(onClick = onLogout) {
            Text("Logout")
        }
    }
}

@Composable
private fun LearningHomeSection(
    state: LearningState,
    onIntent: (LearningIntent) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
        shape = RoundedCornerShape(RadiusTokens.card.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val learningError = state.error
            Text("Lessons", fontWeight = FontWeight.SemiBold, color = Color(ColorTokens.ink))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.bg)),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Progress summary",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(ColorTokens.ink),
                    )
                    if (state.progressSummary.totalTrackedUnits == 0) {
                        Text(
                            text = "No progress records yet.",
                            color = Color(ColorTokens.muted),
                        )
                    } else {
                        Text("Tracked units: ${state.progressSummary.totalTrackedUnits}")
                        Text("Completed: ${state.progressSummary.completedUnits}")
                        Text("In progress: ${state.progressSummary.inProgressUnits}")
                        Text("Average: ${state.progressSummary.averagePercent}%")
                    }
                }
            }

            if (state.loadingHome) {
                CircularProgressIndicator()
            } else if (learningError != null && state.lessons.isEmpty()) {
                Text(text = learningError.message, color = Color(ColorTokens.error))
            } else if (state.lessons.isEmpty()) {
                Text(text = "No lessons available.", color = Color(ColorTokens.muted))
            } else {
                state.lessons.forEach { lesson ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.bg)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(text = lesson.title, fontWeight = FontWeight.SemiBold)
                            Text(text = "${lesson.level} • ${lesson.progressPercent}%")
                            Text(text = "${lesson.completedUnits}/${lesson.totalUnits} units completed")
                            OutlinedButton(onClick = { onIntent(LearningIntent.OpenLesson(lesson.id)) }) {
                                Text("Load units")
                            }
                        }
                    }
                }
            }

            if (state.loadingUnits) {
                CircularProgressIndicator()
            }

            if (state.selectedLessonId != null && state.units.isNotEmpty()) {
                Text(
                    text = "Units of lesson #${state.selectedLessonId}",
                    fontWeight = FontWeight.SemiBold,
                )
                state.units.forEach { unit ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(unit.title)
                            Text(
                                text = "${unit.type} • ${unit.status}",
                                color = Color(ColorTokens.muted),
                            )
                        }
                        OutlinedButton(onClick = { onIntent(LearningIntent.OpenUnit(unit.id, unit.type)) }) {
                            Text("Open")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeAttemptSection(
    state: PracticeState,
    message: String?,
    pendingSubmitAttemptId: Long?,
    onIntent: (PracticeIntent) -> Unit,
    onConsumeMessage: () -> Unit,
    onDismissSubmitConfirm: () -> Unit,
    onConfirmSubmit: (Long) -> Unit,
) {
    var levelInput by remember { mutableStateOf("N5") }
    var examIdInput by remember { mutableStateOf("1") }
    var questionItemIdInput by remember { mutableStateOf("") }
    var selectedAnswerInput by remember { mutableStateOf("1") }
    var responseTimeMsInput by remember { mutableStateOf("") }
    var localInputError by remember { mutableStateOf<String?>(null) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
        shape = RoundedCornerShape(RadiusTokens.card.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Practice attempts",
                fontWeight = FontWeight.SemiBold,
                color = Color(ColorTokens.ink),
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = levelInput,
                onValueChange = { levelInput = it },
                label = { Text("Level (e.g. N5)") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = examIdInput,
                onValueChange = { examIdInput = it },
                label = { Text("Exam ID") },
            )

            OutlinedButton(
                onClick = {
                    val level = levelInput.trim().uppercase()
                    val examId = examIdInput.trim().toLongOrNull()
                    onConsumeMessage()
                    if (level !in setOf("N1", "N2", "N3", "N4", "N5")) {
                        localInputError = "Level must be one of N1..N5."
                        return@OutlinedButton
                    }
                    if (examId == null) {
                        localInputError = "Exam ID must be a number."
                        return@OutlinedButton
                    }
                    localInputError = null
                    onIntent(PracticeIntent.ClearError)
                    AppAnalytics.trackEvent("practice_attempt_create_resume")
                    onIntent(
                        PracticeIntent.CreateOrResumeAttempt(
                            level = level,
                            examId = examId,
                            resume = true,
                        )
                    )
                },
                enabled = !state.isLoadingAttempt,
            ) {
                Text(if (state.isLoadingAttempt) "Loading attempt..." else "Create / Resume attempt")
            }

            if (state.attemptId != null) {
                Text("Attempt ID: ${state.attemptId}")
            }
            state.submittedAttempt?.let { submitted ->
                Text("Submitted score: ${submitted.score ?: "-"}")
                Text("Answered: ${submitted.answeredItems}/${submitted.totalItems}")
            }

            if (state.attemptId != null) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = questionItemIdInput,
                    onValueChange = { questionItemIdInput = it },
                    label = { Text("Question Item ID") },
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = selectedAnswerInput,
                    onValueChange = { selectedAnswerInput = it },
                    label = { Text("Selected answer index") },
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = responseTimeMsInput,
                    onValueChange = { responseTimeMsInput = it },
                    label = { Text("Response time ms (optional)") },
                )

                OutlinedButton(
                    onClick = {
                        val attemptId = state.attemptId ?: return@OutlinedButton
                        onConsumeMessage()
                        val questionItemId = questionItemIdInput.trim().toLongOrNull()
                            ?: run {
                                localInputError = "Question Item ID must be a number."
                                return@OutlinedButton
                            }
                        val selectedAnswer = selectedAnswerInput.trim().toIntOrNull()
                            ?: run {
                                localInputError = "Selected answer must be a number."
                                return@OutlinedButton
                            }
                        val responseTimeMs = responseTimeMsInput.trim().toLongOrNull()
                        localInputError = null
                        onIntent(PracticeIntent.ClearError)
                        AppAnalytics.trackEvent("practice_answer_save")
                        onIntent(
                            PracticeIntent.SaveAnswer(
                                attemptId = attemptId,
                                questionItemId = questionItemId,
                                selectedAnswer = selectedAnswer,
                                responseTimeMs = responseTimeMs,
                            )
                        )
                    },
                    enabled = !state.isSavingAnswer,
                ) {
                    Text(if (state.isSavingAnswer) "Saving answer..." else "Save answer")
                }

                OutlinedButton(
                    onClick = { onIntent(PracticeIntent.RequestSubmit) },
                    enabled = !state.isSubmitting,
                ) {
                    Text(if (state.isSubmitting) "Submitting..." else "Request submit")
                }
            }

            if (pendingSubmitAttemptId != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.bg)),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Confirm submit attempt #$pendingSubmitAttemptId?")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onConfirmSubmit(pendingSubmitAttemptId) },
                                enabled = !state.isSubmitting,
                            ) {
                                Text("Confirm")
                            }
                            OutlinedButton(onClick = onDismissSubmitConfirm) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }

            if (state.selectedAnswers.isNotEmpty()) {
                Text(
                    text = "Saved answers: ${state.selectedAnswers.size}",
                    color = Color(ColorTokens.muted),
                )
            }

            state.error?.let { uiError ->
                Text(uiError.message, color = Color(ColorTokens.error))
            }
            localInputError?.let { error ->
                Text(error, color = Color(ColorTokens.error))
            }
            if (!message.isNullOrBlank()) {
                Text(message, color = Color(ColorTokens.muted))
            }
        }
    }
}

@Composable
private fun ProfileManagementSection(
    profile: UserProfile?,
    loadingProfile: Boolean,
    profileMessage: String?,
    profileDisplayNameInput: String,
    onProfileDisplayNameChange: (String) -> Unit,
    profileFirstNameInput: String,
    onProfileFirstNameChange: (String) -> Unit,
    profileLastNameInput: String,
    onProfileLastNameChange: (String) -> Unit,
    profileLevelInput: String,
    onProfileLevelChange: (String) -> Unit,
    profileAvatarContentTypeInput: String,
    onProfileAvatarContentTypeChange: (String) -> Unit,
    profileAvatarFilenameInput: String,
    onProfileAvatarFilenameChange: (String) -> Unit,
    profileAvatarImageIdInput: String,
    onProfileAvatarImageIdChange: (String) -> Unit,
    avatarUploadSession: AvatarUploadSession?,
    updatingProfile: Boolean,
    requestingAvatarUploadUrl: Boolean,
    confirmingAvatarUpload: Boolean,
    clearingAvatar: Boolean,
    onRefreshProfile: () -> Unit,
    onUpdateProfile: () -> Unit,
    onRequestAvatarUploadUrl: () -> Unit,
    onConfirmAvatarUpload: () -> Unit,
    onClearAvatar: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
        shape = RoundedCornerShape(RadiusTokens.card.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Profile & Avatar",
                fontWeight = FontWeight.SemiBold,
                color = Color(ColorTokens.ink),
            )

            if (loadingProfile) {
                CircularProgressIndicator()
            } else {
                Text("Email: ${profile?.email ?: "-"}")
                Text("Avatar URL: ${profile?.avatar ?: "-"}")
                Text("Avatar Image ID: ${profile?.avatarImageId ?: "-"}")
            }

            OutlinedButton(
                onClick = onRefreshProfile,
                enabled = !loadingProfile,
            ) {
                Text(if (loadingProfile) "Refreshing profile..." else "Refresh profile")
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileDisplayNameInput,
                onValueChange = onProfileDisplayNameChange,
                label = { Text("Display name") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileFirstNameInput,
                onValueChange = onProfileFirstNameChange,
                label = { Text("First name") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileLastNameInput,
                onValueChange = onProfileLastNameChange,
                label = { Text("Last name") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileLevelInput,
                onValueChange = onProfileLevelChange,
                label = { Text("Level (N1..N6)") },
            )

            OutlinedButton(
                onClick = onUpdateProfile,
                enabled = !updatingProfile,
            ) {
                Text(if (updatingProfile) "Updating profile..." else "Update profile")
            }

            Text(
                text = "Avatar upload URL flow",
                fontWeight = FontWeight.SemiBold,
                color = Color(ColorTokens.ink),
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileAvatarContentTypeInput,
                onValueChange = onProfileAvatarContentTypeChange,
                label = { Text("Content type") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileAvatarFilenameInput,
                onValueChange = onProfileAvatarFilenameChange,
                label = { Text("Filename") },
            )
            OutlinedButton(
                onClick = onRequestAvatarUploadUrl,
                enabled = !requestingAvatarUploadUrl,
            ) {
                Text(
                    if (requestingAvatarUploadUrl) {
                        "Requesting upload URL..."
                    } else {
                        "Request upload URL"
                    }
                )
            }

            if (avatarUploadSession != null) {
                Text("Upload URL: ${avatarUploadSession.uploadUrl}")
                Text("Upload method: ${avatarUploadSession.method}")
                Text("Max bytes: ${avatarUploadSession.maxBytes ?: "-"}")
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = profileAvatarImageIdInput,
                onValueChange = onProfileAvatarImageIdChange,
                label = { Text("Image ID for confirm") },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onConfirmAvatarUpload,
                    enabled = !confirmingAvatarUpload,
                ) {
                    Text(if (confirmingAvatarUpload) "Confirming..." else "Confirm avatar")
                }
                OutlinedButton(
                    onClick = onClearAvatar,
                    enabled = !clearingAvatar,
                ) {
                    Text(if (clearingAvatar) "Clearing..." else "Clear avatar")
                }
            }

            if (!profileMessage.isNullOrBlank()) {
                Text(profileMessage, color = Color(ColorTokens.muted))
            }
        }
    }
}

@Composable
private fun ContentReadSection(
    selectedContentFeed: ContentFeedType,
    onSelectFeed: (ContentFeedType) -> Unit,
    contentLevelInput: String,
    onContentLevelChange: (String) -> Unit,
    contentSearchInput: String,
    onContentSearchChange: (String) -> Unit,
    contentOrderingInput: String,
    onContentOrderingChange: (String) -> Unit,
    contentPageInput: String,
    onContentPageChange: (String) -> Unit,
    contentPageSizeInput: String,
    onContentPageSizeChange: (String) -> Unit,
    loadingContent: Boolean,
    contentMessage: String?,
    contentTotal: Int,
    contentPreview: List<String>,
    loadingCoursesAvailability: Boolean,
    coursesAvailability: CoursesAvailability?,
    onLoadFeed: () -> Unit,
    onCheckCourses: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
        shape = RoundedCornerShape(RadiusTokens.card.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Content APIs",
                fontWeight = FontWeight.SemiBold,
                color = Color(ColorTokens.ink),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeedChip(
                    title = "Vocabulary",
                    active = selectedContentFeed == ContentFeedType.Vocabulary,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFeed(ContentFeedType.Vocabulary) },
                )
                FeedChip(
                    title = "Grammar",
                    active = selectedContentFeed == ContentFeedType.Grammar,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFeed(ContentFeedType.Grammar) },
                )
                FeedChip(
                    title = "Kanji",
                    active = selectedContentFeed == ContentFeedType.Kanji,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFeed(ContentFeedType.Kanji) },
                )
                FeedChip(
                    title = "Example",
                    active = selectedContentFeed == ContentFeedType.Example,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFeed(ContentFeedType.Example) },
                )
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = contentLevelInput,
                onValueChange = onContentLevelChange,
                label = { Text("Level (N1..N6; ignored for examples)") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = contentSearchInput,
                onValueChange = onContentSearchChange,
                label = { Text("Search") },
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = contentOrderingInput,
                onValueChange = onContentOrderingChange,
                label = { Text("Ordering") },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = contentPageInput,
                    onValueChange = onContentPageChange,
                    label = { Text("Page") },
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = contentPageSizeInput,
                    onValueChange = onContentPageSizeChange,
                    label = { Text("Page size") },
                )
            }

            OutlinedButton(
                onClick = onLoadFeed,
                enabled = !loadingContent,
            ) {
                Text(if (loadingContent) "Loading content..." else "Load selected feed")
            }

            Text("Total records: $contentTotal")
            if (contentPreview.isEmpty()) {
                Text("No data preview.", color = Color(ColorTokens.muted))
            } else {
                contentPreview.forEach { line ->
                    Text(line)
                }
            }

            OutlinedButton(
                onClick = onCheckCourses,
                enabled = !loadingCoursesAvailability,
            ) {
                Text(
                    if (loadingCoursesAvailability) {
                        "Checking courses..."
                    } else {
                        "Check courses availability"
                    }
                )
            }

            if (coursesAvailability != null) {
                Text("Courses status: ${coursesAvailability.status}")
                Text("Courses message: ${coursesAvailability.message}")
                Text("Courses code: ${coursesAvailability.code ?: "-"}")
            }

            if (!contentMessage.isNullOrBlank()) {
                Text(contentMessage, color = Color(ColorTokens.muted))
            }
        }
    }
}

@Composable
private fun FeedChip(
    title: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(
            text = title,
            color = if (active) Color(ColorTokens.accentStrong) else Color(ColorTokens.ink),
        )
    }
}

@Composable
private fun UnitDetailSection(
    state: LearningState,
    onIntent: (LearningIntent) -> Unit,
) {
    val unit = state.selectedUnit ?: return

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.surface)),
        shape = RoundedCornerShape(RadiusTokens.card.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val unitError = state.error
            Text(text = "Unit Detail", fontWeight = FontWeight.SemiBold)
            Text(text = unit.title)
            Text(text = "Type: ${unit.type}")
            Text(text = "Items: ${unit.items.size}")

            if (state.loadingUnitDetail) {
                CircularProgressIndicator()
            } else {
                unit.items.take(3).forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(ColorTokens.bg)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(item.title, fontWeight = FontWeight.SemiBold)
                            Text(item.prompt)
                            item.answer?.let { Text("Answer: $it") }
                            item.meaning?.let { Text("Meaning: $it") }
                        }
                    }
                }
            }

            if (unitError != null) {
                Text(text = unitError.message, color = Color(ColorTokens.error))
            }

            if (state.savingProgress) {
                CircularProgressIndicator()
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        onIntent(
                            LearningIntent.SaveProgress(
                                unitId = unit.unitId,
                                status = LearningProgressStatus.InProgress,
                            )
                        )
                    }
                ) {
                    Text("Mark In Progress")
                }
                OutlinedButton(
                    onClick = {
                        onIntent(
                            LearningIntent.SaveProgress(
                                unitId = unit.unitId,
                                status = LearningProgressStatus.Completed,
                                score = 100,
                            )
                        )
                    }
                ) {
                    Text("Mark Completed")
                }
            }

            OutlinedButton(onClick = { onIntent(LearningIntent.BackToHome) }) {
                Text("Back to Home")
            }
        }
    }
}

@Composable
private fun GradientButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(Color(ColorTokens.accent), Color(ColorTokens.accentStrong)),
    )

    Button(
        onClick = onClick,
        enabled = !loading,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient, shape = RoundedCornerShape(RadiusTokens.pill.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White)
            } else {
                Text(text = text, color = Color.White)
            }
        }
    }
}

private fun parseJlptLevelOrNull(raw: String): JlptLevel? {
    return when (raw.trim().uppercase()) {
        "N1", "1" -> JlptLevel.N1
        "N2", "2" -> JlptLevel.N2
        "N3", "3" -> JlptLevel.N3
        "N4", "4" -> JlptLevel.N4
        "N5", "5" -> JlptLevel.N5
        "N6", "6" -> JlptLevel.N6
        else -> null
    }
}
