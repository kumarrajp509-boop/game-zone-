package com.example.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.arrowpuzzle.ArrowPuzzleViewModel
import com.example.arrowpuzzle.ui.ArrowPuzzleHomeScreen
import com.example.arrowpuzzle.ui.ArrowPuzzlePlayScreen
import com.example.arrowpuzzle.ui.ArrowSheetHost
import com.example.arrowpuzzle.ui.ArrowSheetKind
import com.example.brickblast.BrickBlastViewModel
import com.example.brickblast.ui.BrickBlastHomeScreen
import com.example.brickblast.ui.BrickBlastPlayScreen
import com.example.brickblast.ui.BrickBlastSheetHost
import com.example.brickblast.ui.BrickSheetKind
import com.example.hub.HubGameId
import com.example.hub.HubMetricsCalculator
import com.example.hub.HubViewModel
import com.example.hub.ui.GameZoneDashboardHost
import com.example.ludo.LudoViewModel
import com.example.ludo.ui.LudoHomeScreen
import com.example.ludo.ui.LudoMatchScreen
import com.example.ludo.ui.LudoSheetHost
import com.example.ludo.ui.LudoSheetKind
import com.example.mathmaster.MathMasterViewModel
import com.example.mathmaster.ui.MathMasterHomeScreen
import com.example.mathmaster.ui.MathMasterPlayScreen
import com.example.mathmaster.ui.MathMasterResultScreen
import com.example.mathmaster.ui.MathMasterSheetHost
import com.example.mathmaster.ui.MathSheetType
import com.example.mindninja.MindNinjaViewModel
import com.example.mindninja.ui.MindNinjaDashboardScreen
import com.example.mindninja.ui.MindNinjaPlayScreen
import com.example.mindninja.ui.MindNinjaResultScreen
import com.example.mindninja.ui.MindNinjaSheetHost
import com.example.mindninja.ui.NinjaSheetType
import com.example.performance.LocalPerformanceSettings
import com.example.performance.PerformanceSettingsSheet
import com.example.performance.PerformanceViewModel
import com.example.puzzle2048.Puzzle2048ViewModel
import com.example.puzzle2048.ui.Puzzle2048Screen
import com.example.puzzle2048.ui.Puzzle2048SheetHost
import com.example.puzzle2048.ui.Puzzle2048SheetKind
import com.example.sciencemaster.ScienceMasterViewModel
import com.example.sciencemaster.ui.ScienceMasterHomeScreen
import com.example.sciencemaster.ui.ScienceMasterPlayScreen
import com.example.cubemaster.CubeMasterViewModel
import com.example.cubemaster.ui.CubeMasterScreen
import com.example.sciencemaster.ui.ScienceMasterSheetHost
import com.example.sciencemaster.ui.ScienceSheetKind
import com.example.settings.SettingsViewModel
import com.example.settings.model.LocalAppSettings
import com.example.settings.ui.SettingsDashboardScreen
import com.example.squaremaster.SquareMasterViewModel
import com.example.squaremaster.ui.SquareMasterScreen
import com.example.periodictable.PeriodicTableViewModel
import com.example.periodictable.model.PeriodicMasterTab
import com.example.periodictable.ui.PeriodicTableMasterScreen
import com.example.scienceclass8.ui.ScienceClass8MasterScreen
import com.example.scienceclass9.model.Sci9Tab
import com.example.scienceclass9.ui.ScienceClass9BookScreen
import com.example.vocabmaster.VocabMasterViewModel
import com.example.vocabmaster.ui.VocabMasterDashboardScreen
import com.example.vocabmaster.ui.VocabMasterQuizScreen
import com.example.vocabmaster.ui.VocabMasterResultScreen

enum class GameZoneDestination {
    HUB,
    SETTINGS,
    SCIENCE_CLASS_9,
    SCIENCE_CLASS_8,
    PERIODIC_TABLE_MASTER,
    VOCABULARY_MASTER,
    CUBE_MASTER,
    SQUARE_MASTER,
    SCIENCE_MASTER,
    PUZZLE_2048,
    BRICK_BLAST,
    ARROW_PUZZLE,
    MIND_NINJA,
    MATH_MASTER,
    CLASSIC_LUDO,
    HOLO_TIC_TAC_TOE,
}

@Composable
fun GameZoneRoot(
    performanceViewModel: PerformanceViewModel = viewModel(),
    hubViewModel: HubViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val perfSettings by performanceViewModel.settings.collectAsStateWithLifecycle()
    val hubSummary by performanceViewModel.hubSummary.collectAsStateWithLifecycle()
    val hubUiState by hubViewModel.uiState.collectAsStateWithLifecycle()
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    var destination by rememberSaveable { mutableStateOf(GameZoneDestination.HUB) }
    var pendingPeriodicTab by remember { mutableStateOf(PeriodicMasterTab.TABLE) }
    var pendingSci8Daily by remember { mutableStateOf(false) }
    var pendingSci9Tab by remember { mutableStateOf(Sci9Tab.BOOK) }
    var pendingResumeLudo by remember { mutableStateOf(false) }
    var showPerformanceSheet by remember { mutableStateOf(false) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var lastNavTimestampMs by remember { mutableLongStateOf(0L) }

    val appSettings = settingsUiState.settings
    val appearance = appSettings.appearance
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, appearance.fontSize) {
        Density(
            density = baseDensity.density,
            fontScale = (baseDensity.fontScale * appearance.fontSize.scale).coerceIn(0.8f, 1.5f),
        )
    }

    // Non-destructive one-way initial migration: preserve existing Hub name/avatar if Settings is still default
    LaunchedEffect(settingsUiState.isLoaded, hubUiState.isLoaded) {
        if (settingsUiState.isLoaded && hubUiState.isLoaded) {
            val profile = settingsUiState.settings.profile
            val hubPersisted = hubUiState.persisted
            val settingsIsDefault = profile.fullName == "Gamer" && profile.avatarIndex == 0
            val hubHasCustom = hubPersisted.playerName.isNotBlank() &&
                (hubPersisted.playerName != "Gamer" || hubPersisted.avatarIndex != 0)
            if (settingsIsDefault && hubHasCustom) {
                settingsViewModel.saveProfileChanges(
                    fullName = hubPersisted.playerName,
                    username = profile.username,
                    dobYear = profile.dobYear,
                    dobMonth = profile.dobMonth,
                    dobDay = profile.dobDay,
                    gender = profile.gender,
                    bio = profile.bio,
                    avatarIndex = hubPersisted.avatarIndex,
                )
            } else if (!settingsIsDefault &&
                (profile.fullName != hubPersisted.playerName || profile.avatarIndex != hubPersisted.avatarIndex)
            ) {
                hubViewModel.updateProfile(profile.fullName, profile.avatarIndex)
            }
        }
    }

    // Sync global Appearance animations/audio/haptics toggles with PerformanceViewModel
    LaunchedEffect(
        settingsUiState.isLoaded,
        appearance.animationsEnabled,
        appearance.soundEffectsEnabled,
        appearance.hapticFeedbackEnabled,
    ) {
        if (settingsUiState.isLoaded) {
            performanceViewModel.updateSettings { cur ->
                cur.copy(
                    soundEnabled = appearance.soundEffectsEnabled,
                    vibrationEnabled = appearance.hapticFeedbackEnabled,
                    reduceAnimations = !appearance.animationsEnabled,
                )
            }
        }
    }

    val totalXp = remember(hubSummary, hubUiState.persisted) {
        HubMetricsCalculator.computeTotalXp(hubSummary, hubUiState.persisted)
    }
    val playerLevel = remember(totalXp) {
        HubMetricsCalculator.computePlayerLevel(totalXp)
    }

    fun navigateTo(target: GameZoneDestination) {
        val now = SystemClock.elapsedRealtime()
        if (target != GameZoneDestination.HUB && now - lastNavTimestampMs < 240L) return
        lastNavTimestampMs = now
        if (target == GameZoneDestination.HUB) {
            performanceViewModel.refreshHubSummary()
        }
        destination = target
    }

    fun launchHubGame(gameId: HubGameId) {
        hubViewModel.recordGameLaunch(gameId)
        if (gameId == HubGameId.CLASSIC_LUDO) {
            pendingResumeLudo = hubSummary.hasSavedLudoMatch
        }
        if (gameId == HubGameId.PERIODIC_TABLE_MASTER) {
            pendingPeriodicTab = PeriodicMasterTab.TABLE
        }
        if (gameId == HubGameId.SCIENCE_CLASS_8) {
            pendingSci8Daily = false
        }
        if (gameId == HubGameId.SCIENCE_CLASS_9) {
            pendingSci9Tab = Sci9Tab.BOOK
        }
        navigateTo(gameId.destination)
    }

    fun launchPeriodicDirect(tab: PeriodicMasterTab) {
        hubViewModel.recordGameLaunch(HubGameId.PERIODIC_TABLE_MASTER)
        pendingPeriodicTab = tab
        navigateTo(GameZoneDestination.PERIODIC_TABLE_MASTER)
    }

    fun launchScienceClass8Direct(daily: Boolean) {
        hubViewModel.recordGameLaunch(HubGameId.SCIENCE_CLASS_8)
        pendingSci8Daily = daily
        navigateTo(GameZoneDestination.SCIENCE_CLASS_8)
    }

    fun launchScienceClass9Direct(tab: Sci9Tab) {
        hubViewModel.recordGameLaunch(HubGameId.SCIENCE_CLASS_9)
        pendingSci9Tab = tab
        navigateTo(GameZoneDestination.SCIENCE_CLASS_9)
    }

    CompositionLocalProvider(
        LocalPerformanceSettings provides perfSettings,
        LocalAppSettings provides appSettings,
        LocalDensity provides scaledDensity,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    if (perfSettings.reduceAnimations) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    }
                },
                label = "gameZoneRootTransition",
                modifier = Modifier.fillMaxSize(),
            ) { currentDestination ->
            when (currentDestination) {
                GameZoneDestination.HUB -> {
                    GameZoneDashboardHost(
                        hubState = hubUiState,
                        summary = hubSummary,
                        perfSettings = perfSettings,
                        onSelectTab = hubViewModel::selectTab,
                        onSelectCategory = hubViewModel::selectCategory,
                        onSelectSort = hubViewModel::selectSort,
                        onUpdateSearch = hubViewModel::updateSearchQuery,
                        onToggleFavorite = hubViewModel::toggleFavorite,
                        onLaunchGame = ::launchHubGame,
                        onClaimDailyReward = hubViewModel::claimDailyLoginReward,
                        onClaimMission = hubViewModel::claimDailyMission,
                        onClaimAchievement = { achId -> hubViewModel.claimAchievement(achId, hubSummary) },
                        onUpdateProfile = { name, avatarIdx ->
                            hubViewModel.updateProfile(name, avatarIdx)
                            val cur = settingsUiState.settings.profile
                            settingsViewModel.saveProfileChanges(
                                fullName = name,
                                username = cur.username,
                                dobYear = cur.dobYear,
                                dobMonth = cur.dobMonth,
                                dobDay = cur.dobDay,
                                gender = cur.gender,
                                bio = cur.bio,
                                avatarIndex = avatarIdx,
                            )
                        },
                        onDismissRewardToast = hubViewModel::clearRewardToast,
                        onOpenPerformanceSettings = { showPerformanceSheet = true },
                        onOpenFullSettings = { navigateTo(GameZoneDestination.SETTINGS) },
                        onExplorePeriodicTable = { launchPeriodicDirect(PeriodicMasterTab.TABLE) },
                        onPlayChemistryQuiz = { launchPeriodicDirect(PeriodicMasterTab.QUIZ) },
                        onOpenScienceClass8 = { launchScienceClass8Direct(false) },
                        onOpenScienceClass8Daily = { launchScienceClass8Direct(true) },
                        onOpenScienceClass9Book = { launchScienceClass9Direct(Sci9Tab.BOOK) },
                        onOpenScienceClass9Report = { launchScienceClass9Direct(Sci9Tab.REPORT) },
                        customPhotoPath = appSettings.profile.customPhotoPath,
                        photoVersion = appSettings.profile.photoVersion,
                    )
                }

                GameZoneDestination.SETTINGS -> {
                    SettingsDashboardScreen(
                        uiState = settingsUiState,
                        playerLevel = playerLevel,
                        totalXp = totalXp,
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                        onOpenPerformanceSettings = { showPerformanceSheet = true },
                        onSaveProfile = { fullName, username, y, m, d, gender, bio, avatarIdx ->
                            settingsViewModel.saveProfileChanges(fullName, username, y, m, d, gender, bio, avatarIdx)
                            hubViewModel.updateProfile(fullName, avatarIdx)
                        },
                        onDecodePhoto = settingsViewModel::decodePhotoForCropping,
                        onCreateCameraFile = settingsViewModel::createCameraCaptureFile,
                        onSaveCroppedPhoto = settingsViewModel::saveCroppedPhoto,
                        onSelectAvatar = { idx ->
                            settingsViewModel.selectProfileAvatar(idx)
                            hubViewModel.updateProfile(settingsUiState.settings.profile.fullName, idx)
                        },
                        onRemovePhoto = settingsViewModel::removeProfilePhoto,
                        onEnablePin = settingsViewModel::enablePrivacyPin,
                        onDisablePin = settingsViewModel::disablePrivacyPin,
                        onLogout = settingsViewModel::performSecureLogout,
                        onResumeSession = settingsViewModel::resumeLocalSession,
                        onDeleteAccount = {
                            settingsViewModel.deleteLocalAccountProfile()
                            hubViewModel.updateProfile("Gamer", 0)
                        },
                        onSetThemeMode = settingsViewModel::setThemeMode,
                        onSetAccentColor = settingsViewModel::setAccentColor,
                        onSetFontSize = settingsViewModel::setFontSize,
                        onSetLanguage = settingsViewModel::setLanguage,
                        onSetAnimations = settingsViewModel::setAnimationsEnabled,
                        onSetSoundEffects = settingsViewModel::setSoundEffectsEnabled,
                        onSetHaptics = settingsViewModel::setHapticFeedbackEnabled,
                        onSetDefaultDifficulty = settingsViewModel::setDefaultDifficulty,
                        onSetDefaultQuizTimer = settingsViewModel::setDefaultQuizTimer,
                        onSetSoundVolume = settingsViewModel::setSoundVolume,
                        onSetMusicVolume = settingsViewModel::setMusicVolume,
                        onSetAutoSave = settingsViewModel::setAutoSaveProgress,
                        onSetGameNotifications = settingsViewModel::setGameNotifications,
                        onResetGameSettings = settingsViewModel::resetGameSettingsOnly,
                        onUpdateNotificationPrefs = settingsViewModel::updateNotificationPrefs,
                        onSaveUpdateServerUrl = settingsViewModel::saveUpdateServerUrl,
                        onCheckForUpdates = settingsViewModel::checkForUpdates,
                        onDownloadUpdate = settingsViewModel::downloadAvailableUpdate,
                        onInstallUpdate = settingsViewModel::installVerifiedUpdate,
                        onOpenPlayStore = settingsViewModel::openPlayStoreForUpdates,
                        onRefreshStorage = settingsViewModel::refreshStorageStats,
                        onClearCache = settingsViewModel::clearCacheSafely,
                        onBuildDataExportSummary = settingsViewModel::buildExportableDataSummary,
                        onShowToast = settingsViewModel::showToast,
                        onClearToast = settingsViewModel::clearToast,
                    )
                }

                GameZoneDestination.SCIENCE_CLASS_9 -> {
                    ScienceClass9BookScreen(
                        initialTab = pendingSci9Tab,
                        onBackToHub = {
                            pendingSci9Tab = Sci9Tab.BOOK
                            navigateTo(GameZoneDestination.HUB)
                        },
                    )
                }

                GameZoneDestination.SCIENCE_CLASS_8 -> {
                    ScienceClass8MasterScreen(
                        startInDailyChallenge = pendingSci8Daily,
                        onBackToHub = {
                            pendingSci8Daily = false
                            navigateTo(GameZoneDestination.HUB)
                        },
                    )
                }

                GameZoneDestination.PERIODIC_TABLE_MASTER -> {
                    PeriodicTableMasterDestination(
                        initialTab = pendingPeriodicTab,
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.VOCABULARY_MASTER -> {
                    VocabMasterDestination(
                        playerName = appSettings.profile.fullName.ifBlank { hubUiState.persisted.playerName },
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.CUBE_MASTER -> {
                    CubeMasterDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.SQUARE_MASTER -> {
                    SquareMasterDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.SCIENCE_MASTER -> {
                    ScienceMasterDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.PUZZLE_2048 -> {
                    Puzzle2048Destination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.BRICK_BLAST -> {
                    BrickBlastDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.ARROW_PUZZLE -> {
                    ArrowPuzzleDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.MIND_NINJA -> {
                    MindNinjaDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.MATH_MASTER -> {
                    MathMasterDestination(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.CLASSIC_LUDO -> {
                    ClassicLudoDestination(
                        autoResumeSaved = pendingResumeLudo,
                        onConsumedAutoResume = { pendingResumeLudo = false },
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }

                GameZoneDestination.HOLO_TIC_TAC_TOE -> {
                    HoloTicTacToeScreen(
                        onBackToHub = { navigateTo(GameZoneDestination.HUB) },
                    )
                }
            }
            }

            PerformanceSettingsSheet(
                visible = showPerformanceSheet,
                settings = perfSettings,
                deviceProfile = performanceViewModel.deviceProfile,
                onDismiss = { showPerformanceSheet = false },
                onUpdateSettings = performanceViewModel::updateSettings,
                onApplyRecommended = performanceViewModel::applyRecommendedDefaults,
            )

            GameZoneSplashOverlay(
                visible = showSplash,
                onFinished = { showSplash = false },
            )
        }
    }
}

@Composable
private fun PeriodicTableMasterDestination(
    initialTab: PeriodicMasterTab,
    onBackToHub: () -> Unit,
    periodicViewModel: PeriodicTableViewModel = viewModel(),
) {
    val uiState by periodicViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialTab) {
        periodicViewModel.openTab(initialTab)
    }

    PauseOnBackgroundEffect(onBackground = periodicViewModel::pauseOnBackground)

    PeriodicTableMasterScreen(
        uiState = uiState,
        onBackToHub = onBackToHub,
        onSelectTab = periodicViewModel::openTab,
        onSelectCategory = periodicViewModel::selectCategory,
        onSelectPropertyFilter = periodicViewModel::selectPropertyFilter,
        onUpdateSearch = periodicViewModel::updateSearchQuery,
        onToggleGridOrList = periodicViewModel::toggleGridOrListMode,
        onAdjustZoom = periodicViewModel::adjustTableZoom,
        onResetZoom = periodicViewModel::resetTableZoom,
        onSelectSpotlight = periodicViewModel::selectSpotlightElement,
        onOpenDetail = periodicViewModel::openElementDetail,
        onCloseDetail = periodicViewModel::closeElementDetail,
        onStepDetail = periodicViewModel::stepDetailElement,
        onCompareElement = periodicViewModel::openCompareWithElement,
        onSetCompareElements = periodicViewModel::setCompareElements,
        onSwapCompare = periodicViewModel::swapCompareElements,
        onToggleFavorite = periodicViewModel::toggleFavorite,
        onToggleRevised = periodicViewModel::toggleRevised,
        onToggleDarkMode = periodicViewModel::toggleDarkMode,
        onCycleLanguage = periodicViewModel::cycleLanguage,
        onFlipRevisionCard = periodicViewModel::flipRevisionCard,
        onStepRevisionCard = periodicViewModel::stepRevisionCard,
        onToggleRevisionFavorites = periodicViewModel::toggleRevisionFavoritesOnly,
        onSelectQuizDifficulty = periodicViewModel::selectQuizDifficulty,
        onSelectQuizTopic = periodicViewModel::selectQuizTopic,
        onStartQuiz = { periodicViewModel.startQuiz() },
        onStartDailyChallenge = periodicViewModel::startDailyChallenge,
        onSelectQuizOption = periodicViewModel::selectQuizOption,
        onNextQuizQuestion = periodicViewModel::nextQuizQuestion,
        onToggleQuizPause = periodicViewModel::toggleQuizPause,
        onToggleWrongReview = periodicViewModel::toggleWrongAnswerReview,
        onRetryQuiz = periodicViewModel::retryLastQuiz,
        onExitQuiz = periodicViewModel::exitActiveQuiz,
        onClearToast = periodicViewModel::clearToast,
    )
}

@Composable
private fun VocabMasterDestination(
    playerName: String,
    onBackToHub: () -> Unit,
    vocabViewModel: VocabMasterViewModel = viewModel(),
) {
    val uiState by vocabViewModel.uiState.collectAsStateWithLifecycle()

    PauseOnBackgroundEffect(onBackground = vocabViewModel::pauseOnBackground)

    val activeSession = uiState.activeSession
    when {
        activeSession == null -> {
            VocabMasterDashboardScreen(
                uiState = uiState,
                playerName = playerName,
                onBackToHub = onBackToHub,
                onSelectTab = vocabViewModel::selectTab,
                onToggleDarkMode = vocabViewModel::toggleDarkMode,
                onStartLevel = vocabViewModel::startLevelQuiz,
                onStartRandom = { timed -> vocabViewModel.startRandomQuiz(timed = timed) },
                onStartDailyChallenge = vocabViewModel::startDailyChallenge,
                onStartDifficulty = vocabViewModel::startDifficultyQuiz,
                onStartTopic = vocabViewModel::startTopicQuiz,
                onStartSscExam = vocabViewModel::startSscExamMode,
                onStartRetryWrong = { vocabViewModel.startRetryWrongQuestions() },
                onUpdateSearch = vocabViewModel::updateSearchQuery,
                onSelectLearnFilter = vocabViewModel::selectLearnFilter,
                onSpeakWord = vocabViewModel::speakWord,
                onToggleBookmark = vocabViewModel::toggleBookmark,
                onToggleSaveWord = vocabViewModel::toggleSaveToMyVocab,
                onImportJsonUri = vocabViewModel::importJsonFile,
                onDeleteImportedPack = vocabViewModel::deleteImportedPack,
                onClearToast = vocabViewModel::clearToast,
            )
        }

        activeSession.isFinished -> {
            VocabMasterResultScreen(
                session = activeSession,
                progress = uiState.progress,
                onRetryQuiz = vocabViewModel::retryLastQuiz,
                onRetryWrongQuestions = { wrongList -> vocabViewModel.startRetryWrongQuestions(wrongList) },
                onToggleReviewWrong = vocabViewModel::toggleReviewWrongAnswers,
                onSpeakWord = vocabViewModel::speakWord,
                onBackToVocabHome = vocabViewModel::exitActiveSession,
            )
        }

        else -> {
            VocabMasterQuizScreen(
                session = activeSession,
                progress = uiState.progress,
                onSelectOption = vocabViewModel::selectAnswerOption,
                onNextQuestion = vocabViewModel::nextQuestion,
                onPreviousQuestion = vocabViewModel::previousQuestion,
                onTogglePause = vocabViewModel::togglePause,
                onSpeakWord = vocabViewModel::speakWord,
                onToggleBookmark = vocabViewModel::toggleBookmark,
                onToggleSaveWord = vocabViewModel::toggleSaveToMyVocab,
                onExitQuiz = vocabViewModel::exitActiveSession,
            )
        }
    }
}

@Composable
private fun PauseOnBackgroundEffect(onBackground: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                onBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun CubeMasterDestination(
    onBackToHub: () -> Unit,
    cubeViewModel: CubeMasterViewModel = viewModel(),
) {
    val uiState by cubeViewModel.uiState.collectAsStateWithLifecycle()

    PauseOnBackgroundEffect(onBackground = cubeViewModel::pauseOnBackground)

    CubeMasterScreen(
        uiState = uiState,
        onBackToHub = onBackToHub,
        onSelectMode = cubeViewModel::selectMode,
        onSelectLearnFilter = cubeViewModel::selectLearnFilter,
        onUpdateSearch = cubeViewModel::updateSearchQuery,
        onOpenNumberDetail = cubeViewModel::openNumberDetail,
        onCloseNumberDetail = cubeViewModel::closeNumberDetail,
        onStepDetailNumber = cubeViewModel::stepDetailNumber,
        onToggleFavorite = cubeViewModel::toggleFavorite,
        onToggleLearned = cubeViewModel::toggleLearned,
        onContinueLearning = cubeViewModel::continueLearning,
        onClaimDailyLogin = cubeViewModel::claimDailyLoginReward,
        onToggleSound = cubeViewModel::toggleSound,
        onSelectPracticeTier = cubeViewModel::selectPracticeTier,
        onSubmitPracticeAnswer = cubeViewModel::submitPracticeAnswer,
        onNextPracticeQuestion = cubeViewModel::nextPracticeQuestion,
        onResetPractice = cubeViewModel::resetPracticeSession,
        onSelectQuizCount = cubeViewModel::selectQuizCount,
        onSelectQuizTimeLimit = cubeViewModel::selectQuizTimeLimit,
        onSelectQuizQuestionType = cubeViewModel::selectQuizQuestionType,
        onSelectQuizTierFilter = cubeViewModel::selectQuizTierFilter,
        onStartQuiz = cubeViewModel::startQuizChallenge,
        onStartDailyQuiz = cubeViewModel::startDailyQuizChallenge,
        onSelectExamTier = cubeViewModel::selectExamTier,
        onStartExam = cubeViewModel::startExamTest,
        onSelectSessionOption = cubeViewModel::selectAnswerOption,
        onNextSessionQuestion = cubeViewModel::nextQuestion,
        onPrevExamQuestion = cubeViewModel::previousExamQuestion,
        onJumpExamQuestion = cubeViewModel::jumpToExamQuestion,
        onToggleMarkReview = cubeViewModel::toggleMarkForReview,
        onSubmitExam = cubeViewModel::submitExamTest,
        onToggleSessionPause = cubeViewModel::toggleSessionPause,
        onExitSession = cubeViewModel::exitActiveSessionToModeSetup,
        onOpenAnswerReview = cubeViewModel::openAnswerReview,
        onCloseAnswerReview = cubeViewModel::closeAnswerReview,
        onRetryQuiz = cubeViewModel::retryLastQuizOrExam,
        onNewQuiz = cubeViewModel::startNewQuizFromResult,
        onBackToCubeHome = cubeViewModel::backToCubeHomeFromResult,
        onShowToast = cubeViewModel::showToast,
        onClearToast = cubeViewModel::clearToast,
    )
}

@Composable
private fun SquareMasterDestination(
    onBackToHub: () -> Unit,
    squareViewModel: SquareMasterViewModel = viewModel(),
) {
    val uiState by squareViewModel.uiState.collectAsStateWithLifecycle()

    PauseOnBackgroundEffect(onBackground = squareViewModel::pauseOnBackground)

    SquareMasterScreen(
        uiState = uiState,
        onBackToHub = onBackToHub,
        onSelectTab = squareViewModel::selectTab,
        onSelectLearnFilter = squareViewModel::selectLearnFilter,
        onUpdateSearch = squareViewModel::updateSearchQuery,
        onOpenNumberDetail = squareViewModel::openNumberDetail,
        onCloseNumberDetail = squareViewModel::closeNumberDetail,
        onStepDetailNumber = squareViewModel::stepDetailNumber,
        onToggleFavorite = squareViewModel::toggleFavorite,
        onToggleLearned = squareViewModel::toggleLearned,
        onContinueLearning = squareViewModel::continueLearning,
        onSelectPracticeTier = squareViewModel::selectPracticeTier,
        onSubmitPracticeAnswer = squareViewModel::submitPracticeAnswer,
        onNextPracticeQuestion = squareViewModel::nextPracticeQuestion,
        onResetPractice = squareViewModel::resetPracticeSession,
        onSelectTestLength = squareViewModel::selectTestLength,
        onSelectTestTier = squareViewModel::selectTestTier,
        onStartTest = squareViewModel::startTestMode,
        onStartDailyChallenge = squareViewModel::startDailySquareChallenge,
        onSubmitTestAnswer = squareViewModel::submitTestAnswer,
        onNextTestQuestion = squareViewModel::nextTestQuestion,
        onToggleTestPause = squareViewModel::toggleTestPause,
        onExitTest = squareViewModel::exitActiveTest,
        onToggleSound = squareViewModel::toggleSound,
        onToggleDarkMode = squareViewModel::toggleDarkMode,
        onShowToast = squareViewModel::showToast,
        onClearToast = squareViewModel::clearToast,
    )
}

@Composable
private fun ScienceMasterDestination(
    onBackToHub: () -> Unit,
    scienceViewModel: ScienceMasterViewModel = viewModel(),
) {
    val scienceState by scienceViewModel.uiState.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf(ScienceSheetKind.NONE) }

    PauseOnBackgroundEffect(onBackground = scienceViewModel::pauseOnBackground)

    val activeSession = scienceState.activeSession
    if (activeSession == null) {
        ScienceMasterHomeScreen(
            uiState = scienceState,
            onBackToHub = onBackToHub,
            onSelectTier = scienceViewModel::selectTier,
            onStartLevel = scienceViewModel::startLevel,
            onContinueUnlocked = scienceViewModel::startCurrentUnlockedLevel,
            onStartSpecialMode = scienceViewModel::startSpecialMode,
            onOpenSheet = { sheet ->
                scienceViewModel.soundEngine.playTap()
                activeSheet = sheet
            },
            onClearToast = scienceViewModel::clearToast,
        )
    } else {
        ScienceMasterPlayScreen(
            session = activeSession,
            profile = scienceState.profile,
            onSelectOption = scienceViewModel::selectOption,
            onNextQuestion = scienceViewModel::proceedToNextQuestion,
            onTogglePause = scienceViewModel::togglePause,
            onRestart = scienceViewModel::restartActiveSession,
            onNextLevel = scienceViewModel::startNextLevelAfterVictory,
            onExitToHome = scienceViewModel::exitToHome,
        )
    }

    ScienceMasterSheetHost(
        sheetKind = activeSheet,
        profile = scienceState.profile,
        settings = scienceState.settings,
        achievements = scienceState.achievements,
        onDismiss = { activeSheet = ScienceSheetKind.NONE },
        onUpdateSettings = scienceViewModel::updateSettings,
    )
}

@Composable
private fun Puzzle2048Destination(
    onBackToHub: () -> Unit,
    puzzleViewModel: Puzzle2048ViewModel = viewModel(),
) {
    val uiState by puzzleViewModel.uiState.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf(Puzzle2048SheetKind.NONE) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> puzzleViewModel.pauseOnBackground()
                Lifecycle.Event.ON_RESUME -> puzzleViewModel.resumeOnForeground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            puzzleViewModel.pauseOnBackground()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Puzzle2048Screen(
        uiState = uiState,
        onBackToHub = onBackToHub,
        onSwipe = puzzleViewModel::onSwipe,
        onUndo = puzzleViewModel::onUndo,
        onNewGame = puzzleViewModel::restartCurrentGame,
        onTogglePause = puzzleViewModel::togglePause,
        onContinueAfterWin = puzzleViewModel::continueAfterWin,
        onNextLevel = puzzleViewModel::startNextChallengeLevel,
        onToggleDarkMode = {
            puzzleViewModel.updateSettings { it.copy(isDarkMode = !it.isDarkMode) }
        },
        onOpenSheet = { sheet ->
            puzzleViewModel.soundEngine.playTap()
            activeSheet = sheet
        },
        onClearToast = puzzleViewModel::clearToast,
    )

    Puzzle2048SheetHost(
        sheetKind = activeSheet,
        currentMode = uiState.game.mode,
        currentLevelNumber = uiState.game.levelDef?.levelNumber,
        settings = uiState.settings,
        stats = uiState.stats,
        achievements = uiState.achievements,
        todayDaily = uiState.todayDaily,
        onDismiss = { activeSheet = Puzzle2048SheetKind.NONE },
        onSelectMode = puzzleViewModel::startMode,
        onSelectLevel = puzzleViewModel::startChallengeLevel,
        onStartDaily = puzzleViewModel::startDailyChallenge,
        onUpdateSettings = puzzleViewModel::updateSettings,
    )
}

@Composable
private fun BrickBlastDestination(
    onBackToHub: () -> Unit,
    brickViewModel: BrickBlastViewModel = viewModel(),
) {
    val brickState by brickViewModel.uiState.collectAsStateWithLifecycle()
    var activeBrickSheet by remember { mutableStateOf(BrickSheetKind.NONE) }

    PauseOnBackgroundEffect(onBackground = brickViewModel::pauseOnBackground)

    val activeSession = brickState.activeSession
    if (activeSession == null) {
        BrickBlastHomeScreen(
            uiState = brickState,
            onBackToHub = onBackToHub,
            onSelectDifficulty = brickViewModel::selectDifficulty,
            onStartLevel = brickViewModel::startLevel,
            onContinueLevel = brickViewModel::continueHighestLevel,
            onStartMode = { mode -> brickViewModel.startMode(mode) },
            onClaimDailyReward = brickViewModel::claimDailyReward,
            onOpenSheet = { sheet ->
                brickViewModel.soundEngine.playTap()
                activeBrickSheet = sheet
            },
            onClearToast = brickViewModel::clearToast,
        )
    } else {
        BrickBlastPlayScreen(
            session = activeSession,
            profile = brickState.profile,
            settings = brickState.settings,
            toastMessage = brickState.toastMessage,
            onAimUpdate = brickViewModel::onAimUpdate,
            onAimCancel = brickViewModel::onAimCancel,
            onReleaseShoot = brickViewModel::onReleaseShoot,
            onToggleFastForward = brickViewModel::onToggleFastForward,
            onRecallAllBalls = brickViewModel::onRecallAllBalls,
            onActivatePowerUp = brickViewModel::onActivatePowerUp,
            onTogglePause = brickViewModel::onTogglePause,
            onRestart = brickViewModel::onRestart,
            onNextLevel = brickViewModel::onNextLevel,
            onExitToHome = brickViewModel::onExitToHome,
            onOpenSettings = {
                brickViewModel.soundEngine.playTap()
                activeBrickSheet = BrickSheetKind.SETTINGS
            },
            onClearToast = brickViewModel::clearToast,
        )
    }

    BrickBlastSheetHost(
        sheetKind = activeBrickSheet,
        profile = brickState.profile,
        settings = brickState.settings,
        achievements = brickState.achievements,
        onDismiss = { activeBrickSheet = BrickSheetKind.NONE },
        onSelectOrBuySkin = brickViewModel::selectOrBuyBallSkin,
        onSelectOrBuyTheme = brickViewModel::selectOrBuyTheme,
        onUpdateSettings = brickViewModel::updateSettings,
    )
}

@Composable
private fun ArrowPuzzleDestination(
    onBackToHub: () -> Unit,
    arrowViewModel: ArrowPuzzleViewModel = viewModel(),
) {
    val arrowState by arrowViewModel.uiState.collectAsStateWithLifecycle()
    var activeArrowSheet by remember { mutableStateOf(ArrowSheetKind.NONE) }

    PauseOnBackgroundEffect(onBackground = arrowViewModel::pauseOnBackground)

    val activeSession = arrowState.activeSession
    if (activeSession == null) {
        ArrowPuzzleHomeScreen(
            uiState = arrowState,
            onBackToHub = onBackToHub,
            onSelectTab = arrowViewModel::selectHomeTab,
            onStartLevel = arrowViewModel::startLevel,
            onContinueUnlocked = arrowViewModel::startNextUnlockedLevel,
            onStartDaily = arrowViewModel::startDailySpecial,
            onStartRandom = arrowViewModel::startRandomPuzzle,
            onStartAnimal = arrowViewModel::startAnimalLevel,
            onStartStyle = arrowViewModel::startStyleChallenge,
            onOpenSheet = { sheet ->
                arrowViewModel.soundEngine.playTap()
                activeArrowSheet = sheet
            },
        )
    } else {
        ArrowPuzzlePlayScreen(
            session = activeSession,
            profile = arrowState.profile,
            settings = arrowState.settings,
            toastMessage = arrowState.toastMessage,
            onBackToMap = arrowViewModel::exitToMap,
            onArrowTap = arrowViewModel::onArrowTapped,
            onUndo = arrowViewModel::onUndoTap,
            onHint = arrowViewModel::onHintTap,
            onRestart = arrowViewModel::restartCurrentLevel,
            onTogglePause = arrowViewModel::togglePause,
            onNextLevel = arrowViewModel::proceedToNextLevel,
            onSkipLevel = arrowViewModel::onSkipLevelWithCoins,
            onOpenSettings = {
                arrowViewModel.soundEngine.playTap()
                activeArrowSheet = ArrowSheetKind.SETTINGS
            },
            onClearToast = arrowViewModel::clearToast,
        )
    }

    ArrowSheetHost(
        sheetKind = activeArrowSheet,
        profile = arrowState.profile,
        settings = arrowState.settings,
        achievements = arrowState.achievements,
        onDismiss = { activeArrowSheet = ArrowSheetKind.NONE },
        onUpdateSettings = arrowViewModel::updateSettings,
        onSelectTheme = arrowViewModel::selectBoardTheme,
        onBuyHints = arrowViewModel::buyHintPack,
    )
}

@Composable
private fun MindNinjaDestination(
    onBackToHub: () -> Unit,
    mindNinjaViewModel: MindNinjaViewModel = viewModel(),
) {
    val mindNinjaState by mindNinjaViewModel.uiState.collectAsStateWithLifecycle()
    var activeNinjaSheet by remember { mutableStateOf(NinjaSheetType.NONE) }

    PauseOnBackgroundEffect(onBackground = mindNinjaViewModel::pauseOnBackground)

    val activeSession = mindNinjaState.activeSession
    when {
        activeSession == null -> {
            MindNinjaDashboardScreen(
                uiState = mindNinjaState,
                onBackToHub = onBackToHub,
                onSelectCategory = mindNinjaViewModel::selectCategory,
                onSelectDifficulty = mindNinjaViewModel::selectDifficulty,
                onSelectMode = mindNinjaViewModel::selectMode,
                onUpdateSearch = mindNinjaViewModel::updateSearchQuery,
                onLaunchActivity = { activity -> mindNinjaViewModel.launchActivity(activity) },
                onLaunchModeQuick = mindNinjaViewModel::launchModeQuick,
                onLaunchRandom = mindNinjaViewModel::launchRandomChallenge,
                onClaimDailyLogin = mindNinjaViewModel::claimDailyLoginReward,
                onOpenSheet = { sheet ->
                    mindNinjaViewModel.soundEngine.playTap()
                    activeNinjaSheet = sheet
                },
            )
        }

        activeSession.isFinished -> {
            MindNinjaResultScreen(
                session = activeSession,
                profile = mindNinjaState.profile,
                settings = mindNinjaState.settings,
                onPlayAgain = mindNinjaViewModel::replayCurrentSession,
                onNextChallenge = mindNinjaViewModel::launchNextChallenge,
                onBackToDashboard = mindNinjaViewModel::exitToDashboard,
            )
        }

        else -> {
            MindNinjaPlayScreen(
                session = activeSession,
                settings = mindNinjaState.settings,
                onTogglePause = mindNinjaViewModel::togglePause,
                onSkipMemorize = mindNinjaViewModel::skipMemorizeEarly,
                onUseHint = mindNinjaViewModel::useHint,
                onSubmitQuizAnswer = mindNinjaViewModel::submitQuizAnswer,
                onProceedNextRound = mindNinjaViewModel::proceedToNextRound,
                onSkipQuestion = mindNinjaViewModel::skipQuestion,
                onStartPlayer2Turn = mindNinjaViewModel::startPlayer2Turn,
                onFinishNow = mindNinjaViewModel::finishSessionNow,
                onReplay = mindNinjaViewModel::replayCurrentSession,
                onExitDashboard = mindNinjaViewModel::exitToDashboard,
                onSudokuSelectCell = mindNinjaViewModel::onSudokuSelectCell,
                onSudokuEnterNumber = mindNinjaViewModel::onSudokuEnterNumber,
                onSlidingTileTap = mindNinjaViewModel::onSlidingTileTap,
                onWaterTubeTap = mindNinjaViewModel::onWaterTubeTap,
                onHanoiPegTap = mindNinjaViewModel::onHanoiPegTap,
                onMazeMove = mindNinjaViewModel::onMazeMove,
                onWordSearchCellTap = mindNinjaViewModel::onWordSearchCellTap,
                onConnectDotTap = mindNinjaViewModel::onConnectDotTap,
                onSelectBlockPiece = mindNinjaViewModel::onSelectBlockPiece,
                onPlaceBlockCell = mindNinjaViewModel::onPlaceBlockCell,
                onRubikShift = mindNinjaViewModel::onRubikShift,
                onCardMatchTap = mindNinjaViewModel::onCardMatchTap,
                onMemoryGridCellTap = mindNinjaViewModel::onMemoryGridCellTap,
                onSimonPadTap = mindNinjaViewModel::onSimonPadTap,
                onVisualGridTapCell = mindNinjaViewModel::onVisualGridTapCell,
                onReactionPadTap = mindNinjaViewModel::onReactionPadTap,
                onStroopOptionTap = mindNinjaViewModel::onStroopOptionTap,
                onArenaOrbTap = mindNinjaViewModel::onArenaOrbTap,
            )
        }
    }

    MindNinjaSheetHost(
        sheetType = activeNinjaSheet,
        profile = mindNinjaState.profile,
        settings = mindNinjaState.settings,
        achievements = mindNinjaState.achievements,
        topRuns = mindNinjaState.topRuns,
        onDismiss = { activeNinjaSheet = NinjaSheetType.NONE },
        onSelectOrBuyTheme = mindNinjaViewModel::selectOrBuyTheme,
        onSelectOrBuySkin = mindNinjaViewModel::selectOrBuySkin,
        onUpdateSettings = mindNinjaViewModel::updateSettings,
    )
}

@Composable
private fun MathMasterDestination(
    onBackToHub: () -> Unit,
    mathViewModel: MathMasterViewModel = viewModel(),
) {
    val mathState by mathViewModel.uiState.collectAsStateWithLifecycle()
    var activeMathSheet by remember { mutableStateOf(MathSheetType.NONE) }

    PauseOnBackgroundEffect(onBackground = mathViewModel::pauseOnBackground)

    val activeSession = mathState.activeSession
    when {
        activeSession == null -> {
            MathMasterHomeScreen(
                uiState = mathState,
                onBackToHub = onBackToHub,
                onSelectCategory = mathViewModel::selectCategory,
                onSelectDifficulty = mathViewModel::selectDifficulty,
                onSelectQuizLength = mathViewModel::selectQuizLength,
                onStartMode = { mode -> mathViewModel.startMode(mode) },
                onClaimDailyLogin = mathViewModel::claimDailyLoginReward,
                onOpenSheet = { sheet ->
                    mathViewModel.soundEngine.playTap()
                    activeMathSheet = sheet
                },
            )
        }

        activeSession.isFinished -> {
            MathMasterResultScreen(
                session = activeSession,
                profile = mathState.profile,
                settings = mathState.settings,
                onPlayAgain = mathViewModel::replayCurrentMode,
                onBackToHub = mathViewModel::exitSessionToHome,
            )
        }

        else -> {
            MathMasterPlayScreen(
                session = activeSession,
                settings = mathState.settings,
                onSelectOption = mathViewModel::submitAnswer,
                onNextQuestion = mathViewModel::proceedToNextQuestion,
                onKeypadInput = mathViewModel::onKeypadInput,
                onSubmitTyped = mathViewModel::submitTypedAnswer,
                onToggleInputStyle = mathViewModel::toggleInputStyle,
                onUseFiftyFifty = mathViewModel::useFiftyFifty,
                onUseHint = mathViewModel::useHint,
                onUseSkip = mathViewModel::useSkip,
                onTogglePause = mathViewModel::togglePause,
                onFinishPractice = mathViewModel::finishSessionNow,
                onTogglePracticeTimer = mathViewModel::togglePracticeQuestionTimer,
                onStartPlayer2Turn = mathViewModel::startMultiplayerPlayer2Turn,
                onReplay = mathViewModel::replayCurrentMode,
                onExitHome = mathViewModel::exitSessionToHome,
            )
        }
    }

    MathMasterSheetHost(
        sheetType = activeMathSheet,
        profile = mathState.profile,
        settings = mathState.settings,
        selectedCategory = mathState.selectedCategory,
        topicBankCounts = mathState.topicBankCounts,
        totalBankQuestions = mathState.totalBankQuestions,
        achievements = mathState.achievements,
        topRuns = mathState.topRuns,
        onDismiss = {
            activeMathSheet = MathSheetType.NONE
            mathViewModel.clearDailyBanner()
        },
        onSelectCategory = { cat ->
            mathViewModel.selectCategory(cat)
            activeMathSheet = MathSheetType.NONE
        },
        onUpdateSettings = mathViewModel::updateSettings,
        onSelectTheme = mathViewModel::selectTheme,
    )
}

@Composable
private fun ClassicLudoDestination(
    autoResumeSaved: Boolean,
    onConsumedAutoResume: () -> Unit,
    onBackToHub: () -> Unit,
    ludoViewModel: LudoViewModel = viewModel(),
) {
    val ludoState by ludoViewModel.state.collectAsStateWithLifecycle()
    var activeLudoSheet by remember { mutableStateOf(LudoSheetKind.NONE) }

    PauseOnBackgroundEffect(onBackground = ludoViewModel::pauseOnBackground)

    LaunchedEffect(autoResumeSaved, ludoState.isLoaded) {
        if (autoResumeSaved && ludoState.isLoaded) {
            ludoViewModel.resumeSavedMatch()
            onConsumedAutoResume()
        }
    }

    val activeMatch = ludoState.activeMatch
    if (activeMatch != null) {
        LudoMatchScreen(
            match = activeMatch,
            profile = ludoState.profile,
            settings = ludoState.settings,
            onRollDice = ludoViewModel::onDiceTapped,
            onTokenTap = ludoViewModel::onTokenTapped,
            onTogglePause = ludoViewModel::togglePause,
            onToggleMute = ludoViewModel::toggleMuteQuick,
            onOpenSettings = { activeLudoSheet = LudoSheetKind.SETTINGS },
            onRestartMatch = ludoViewModel::replayLastMatch,
            onExitToHome = ludoViewModel::leaveMatchToHome,
        )
    } else {
        LudoHomeScreen(
            appState = ludoState,
            onBackToHub = onBackToHub,
            onResumeMatch = { ludoViewModel.resumeSavedMatch() },
            onOpenSheet = { sheet ->
                ludoViewModel.soundEngine.playButtonClick()
                activeLudoSheet = sheet
            },
        )
    }

    LudoSheetHost(
        sheetKind = activeLudoSheet,
        profile = ludoState.profile,
        dailyReward = ludoState.dailyReward,
        history = ludoState.matchHistory,
        achievements = ludoState.achievements,
        settings = ludoState.settings,
        dailyClaimMessage = ludoState.dailyClaimMessage,
        onDismiss = {
            activeLudoSheet = LudoSheetKind.NONE
            ludoViewModel.clearDailyClaimMessage()
        },
        onStartMatch = ludoViewModel::startNewMatch,
        onOpenFriendsSetup = { activeLudoSheet = LudoSheetKind.FRIENDS_SETUP },
        onSelectTheme = ludoViewModel::selectBoardTheme,
        onSelectDiceSkin = ludoViewModel::selectDiceSkin,
        onSelectTokenSkin = ludoViewModel::selectTokenSkin,
        onUpdateProfile = ludoViewModel::updatePlayerProfile,
        onClaimDailyReward = ludoViewModel::claimDailyReward,
        onUpdateSettings = ludoViewModel::updateSettings,
    )
}
