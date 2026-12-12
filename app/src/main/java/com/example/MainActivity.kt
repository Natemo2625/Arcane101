package com.example

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.ArcaneAudioManager
import com.example.data.CoopBattleRepository
import com.example.data.SocialRepository
import com.example.data.WizardRepository
import com.example.input.GameActionEvent
import com.example.input.GameInputManager
import com.example.model.SpiralZone
import com.example.settings.GameSettingsManager
import com.example.ui.AuthScreen
import com.example.ui.DuelCombatScreen
import com.example.ui.SettingsDialog
import com.example.ui.SocialHubScreen
import com.example.ui.SpellbookScreen
import com.example.ui.WizardCreationScreen
import com.example.ui.WizardSelectScreen
import com.example.ui.WorldExplorationScreen
import com.example.ui.theme.ArcaneTheme
import com.example.viewmodel.SocialViewModel
import com.example.viewmodel.UiState
import com.example.viewmodel.WizardViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class GameTab {
    WORLD,
    SPELLBOOK,
    SOCIAL_HUB
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameSettingsManager.init(applicationContext)
        GameInputManager.init(applicationContext)
        ArcaneAudioManager.init(applicationContext)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ArcaneTheme {
                AppContent()
            }
        }
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        if (GameInputManager.onGenericMotionEvent(ev)) {
            return true
        }
        if ((ev.source and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE &&
            (ev.actionMasked == MotionEvent.ACTION_HOVER_MOVE || ev.actionMasked == MotionEvent.ACTION_SCROLL)
        ) {
            GameInputManager.markKeyboardMouseActive()
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (GameInputManager.handleGamepadKeyEvent(event)) {
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_ESCAPE && event.repeatCount == 0) {
            GameInputManager.markKeyboardMouseActive()
            GameInputManager.emitAction(GameActionEvent.ToggleSettings)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (GameInputManager.handleGamepadKeyEvent(event)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authSessionNonce by remember { mutableIntStateOf(0) }
    var isSigningOut by remember { mutableStateOf(false) }
    var onBeforeSignOutCleanup by remember { mutableStateOf<(suspend () -> Unit)?>(null) }

    val appLifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(appLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> ArcaneAudioManager.setAppForeground(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> ArcaneAudioManager.setAppForeground(false)
                else -> Unit
            }
        }
        appLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { appLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val next = auth.currentUser
            if (next != null && currentUser?.uid != next.uid) {
                authSessionNonce += 1
            }
            currentUser = next
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    fun performCleanSignOut() {
        if (isSigningOut) return
        isSigningOut = true
        scope.launch {
            withContext(NonCancellable) {
                try {
                    onBeforeSignOutCleanup?.invoke()
                } catch (e: Exception) {
                    Log.w("Auth", "Pre-signout cleanup note: ${e.message}")
                }
                delay(120L)
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed to clear credential state: ${e.message}")
                } finally {
                    Firebase.auth.signOut()
                    authSessionNonce += 1
                    currentUser = null
                    isSigningOut = false
                }
            }
        }
    }

    val user = currentUser
    if (isSigningOut) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text("Closing Wizard Pass...", style = MaterialTheme.typography.titleMedium)
            }
        }
    } else if (user == null) {
        LaunchedEffect(Unit) {
            ArcaneAudioManager.setSceneMusic(
                inAuthOrMenu = true,
                inDuel = false,
                duelIsBoss = false,
                duelIsPvp = false,
                zone = SpiralZone.WIZARD_COMMONS,
                equippedCastleId = "castle_dorm"
            )
        }
        AuthScreen(
            onAuthSuccess = {
                val next = Firebase.auth.currentUser
                if (next != null && currentUser?.uid != next.uid) {
                    authSessionNonce += 1
                }
                currentUser = next
            }
        )
    } else {
        key(user.uid, authSessionNonce) {
            AuthenticatedGameHost(
                currentUserId = user.uid,
                sessionNonce = authSessionNonce,
                onRegisterSignOutCleanup = { cleanup -> onBeforeSignOutCleanup = cleanup },
                onRequestSignOut = { performCleanSignOut() }
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    currentUserId: String,
    sessionNonce: Int,
    onRegisterSignOutCleanup: ((suspend () -> Unit)?) -> Unit,
    onRequestSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val wizardViewModel: WizardViewModel = viewModel(
        key = "wizard_${currentUserId}_$sessionNonce",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                WizardViewModel(
                    repository = WizardRepository(db),
                    coopRepository = CoopBattleRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val loginSessionStartMs = remember(currentUserId, sessionNonce) {
        System.currentTimeMillis() - 5_000L
    }
    val socialViewModel: SocialViewModel = viewModel(
        key = "social_${currentUserId}_$sessionNonce",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                SocialViewModel(
                    repository = SocialRepository(db),
                    currentUserId = currentUserId,
                    loginSessionStartMs = loginSessionStartMs
                )
            }
        }
    )

    val accountSettingsState by wizardViewModel.accountSettingsState.collectAsStateWithLifecycle()
    val wizardsState by wizardViewModel.wizardsState.collectAsStateWithLifecycle()
    val wizardState by wizardViewModel.wizardState.collectAsStateWithLifecycle()
    val isInWizardSelect by wizardViewModel.isInWizardSelect.collectAsStateWithLifecycle()
    val isCreatingWizard by wizardViewModel.isCreatingWizard.collectAsStateWithLifecycle()
    val requiresDeletionReauth by wizardViewModel.requiresDeletionReauth.collectAsStateWithLifecycle()
    val accountDeletedSignOut by wizardViewModel.accountDeletedSignOut.collectAsStateWithLifecycle()
    val showTutorial by wizardViewModel.showTutorial.collectAsStateWithLifecycle()

    val activeDuel by wizardViewModel.activeDuel.collectAsStateWithLifecycle()
    val openBattlesState by wizardViewModel.openBattlesState.collectAsStateWithLifecycle()
    val bannerMessage by wizardViewModel.bannerMessage.collectAsStateWithLifecycle()
    val isBusy by wizardViewModel.isBusy.collectAsStateWithLifecycle()
    val trackedQuestId by wizardViewModel.trackedQuestId.collectAsStateWithLifecycle()

    val publicWizardsState by socialViewModel.publicWizards.collectAsStateWithLifecycle()
    val commonsMessagesState by socialViewModel.commonsMessages.collectAsStateWithLifecycle()
    val friendshipsState by socialViewModel.friendships.collectAsStateWithLifecycle()
    val bazaarOffersState by socialViewModel.bazaarOffers.collectAsStateWithLifecycle()
    val tradesState by socialViewModel.trades.collectAsStateWithLifecycle()
    val petHatchSessionsState by socialViewModel.petHatchSessions.collectAsStateWithLifecycle()
    val socialFeedback by socialViewModel.feedback.collectAsStateWithLifecycle()
    val isAudioMuted by ArcaneAudioManager.isMuted.collectAsStateWithLifecycle()
    val gameSettings by GameSettingsManager.settings.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(GameTab.WORLD) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        GameInputManager.actions.collect { action ->
            if (action == GameActionEvent.ToggleSettings) {
                showSettingsDialog = !showSettingsDialog
            }
        }
    }

    LaunchedEffect(accountDeletedSignOut) {
        if (accountDeletedSignOut) {
            delay(250L)
            onRequestSignOut()
        }
    }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            wizardViewModel.clearBanner()
        }
    }
    LaunchedEffect(socialFeedback) {
        val msg = socialFeedback
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            socialViewModel.clearFeedback()
        }
    }
    LaunchedEffect(publicWizardsState) {
        val list = (publicWizardsState as? UiState.Success)?.data
        if (list != null) {
            wizardViewModel.syncRemoteWorldPlayers(list)
        }
    }

    DisposableEffect(wizardViewModel) {
        onRegisterSignOutCleanup { wizardViewModel.prepareSignOutCleanup() }
        onDispose { onRegisterSignOutCleanup(null) }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, wizardViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> wizardViewModel.setAppForeground(true)
                Lifecycle.Event.ON_RESUME -> {
                    wizardViewModel.setAppForeground(true)
                    wizardViewModel.recheckExpiredDeletionIfDue()
                }
                Lifecycle.Event.ON_STOP -> wizardViewModel.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { ev ->
                val native = ev.nativeKeyEvent
                if (GameInputManager.handleGamepadKeyEvent(native)) {
                    true
                } else if (ev.type == KeyEventType.KeyDown &&
                    native.keyCode == KeyEvent.KEYCODE_ESCAPE &&
                    native.repeatCount == 0
                ) {
                    GameInputManager.markKeyboardMouseActive()
                    GameInputManager.emitAction(GameActionEvent.ToggleSettings)
                    true
                } else {
                    false
                }
            },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        val wizListRes = wizardsState
        val settingsRes = accountSettingsState

        when {
            wizListRes is UiState.Error -> {
                ProfileErrorScreen(
                    message = wizListRes.message,
                    onRetry = { wizardViewModel.retryObserve() },
                    onSignOut = onRequestSignOut
                )
            }

            settingsRes is UiState.Error -> {
                ProfileErrorScreen(
                    message = settingsRes.message,
                    onRetry = { wizardViewModel.retryObserve() },
                    onSignOut = onRequestSignOut
                )
            }

            wizListRes is UiState.Loading || settingsRes is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text("Entering the Astral Reach...", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            wizListRes is UiState.Success && settingsRes is UiState.Success -> {
                val wizards = wizListRes.data
                val settings = settingsRes.data
                val activeWizard = (wizardState as? UiState.Success)?.data ?: wizards.firstOrNull()

                LaunchedEffect(
                    wizards.isEmpty(),
                    isCreatingWizard,
                    isInWizardSelect,
                    activeWizard?.userId,
                    activeWizard?.equippedCastleId,
                    activeDuel != null,
                    activeDuel?.isPvp
                ) {
                    while (true) {
                        val inMenu = wizards.isEmpty() || isCreatingWizard || isInWizardSelect || activeWizard == null
                        val duelNow = activeDuel
                        val castleId = wizardViewModel.worldState.equippedCastleId
                            .ifBlank { activeWizard?.equippedCastleId ?: "castle_dorm" }
                        ArcaneAudioManager.setSceneMusic(
                            inAuthOrMenu = inMenu,
                            inDuel = duelNow != null,
                            duelIsBoss = duelNow?.enemies?.any { it.isBoss } == true,
                            duelIsPvp = duelNow?.isPvp == true,
                            zone = wizardViewModel.worldState.zone,
                            equippedCastleId = castleId
                        )
                        delay(150L)
                    }
                }

                if (wizards.isEmpty() || isCreatingWizard) {
                    BackHandler(enabled = isCreatingWizard && wizards.isNotEmpty()) {
                        wizardViewModel.cancelCreateWizard()
                    }
                    WizardCreationScreen(
                        requiresDeletionCodeSetup = (settings == null),
                        hasCompletedTutorialBefore = (settings?.tutorialCompleted == true),
                        canCancel = wizards.isNotEmpty(),
                        isBusy = isBusy,
                        errorBanner = bannerMessage,
                        onCreateWizard = { name, school, appearance, deletionCode, replayTutorial ->
                            wizardViewModel.createWizard(name, school, appearance, deletionCode, replayTutorial)
                        },
                        onCancel = { wizardViewModel.cancelCreateWizard() },
                        onSignOut = onRequestSignOut
                    )
                } else if (isInWizardSelect || activeWizard == null) {
                    WizardSelectScreen(
                        wizards = wizards,
                        selectedWizard = activeWizard,
                        accountSettings = settings,
                        isBusy = isBusy,
                        onHighlightWizard = { id -> wizardViewModel.highlightWizard(id) },
                        onPlayWizard = { wiz ->
                            currentTab = GameTab.WORLD
                            wizardViewModel.selectWizardAndPlay(wiz)
                        },
                        onCreateNewWizard = { wizardViewModel.openCreateNewWizard() },
                        onDeleteWizard = { wiz -> wizardViewModel.deleteWizard(wiz) },
                        onRequestFullDeletion = { code -> wizardViewModel.requestFullDataDeletion(code) },
                        onCancelFullDeletion = { wizardViewModel.cancelFullDataDeletion() },
                        onExecuteExpiredDeletion = { wizardViewModel.executeExpiredDeletionNow() },
                        onSignOut = onRequestSignOut,
                        onOpenSettings = { showSettingsDialog = true },
                        onUpdateCustomization = { targetId, name, app, hatId, robeId, wandId, petNames ->
                            wizardViewModel.updateWizardCustomization(
                                targetWizardId = targetId,
                                wizardName = name,
                                appearance = app,
                                cosmeticHatId = hatId,
                                cosmeticRobeId = robeId,
                                cosmeticWandId = wandId,
                                petNames = petNames
                            )
                        }
                    )
                } else {
                    val duel = activeDuel
                    if (duel != null) {
                        DuelCombatScreen(
                            duel = duel,
                            worldState = wizardViewModel.worldState,
                            onSelectCard = { idx -> wizardViewModel.selectHandCard(idx) },
                            onTargetEnemy = { enemyIdx -> wizardViewModel.castSelectedOnTarget(enemyIdx) },
                            onTargetAlly = { allyUid -> wizardViewModel.castSelectedOnAlly(allyUid) },
                            onUseWillCast = { willCastId, enemyIdx, allyUid ->
                                wizardViewModel.useWillCastAbility(willCastId, enemyIdx, allyUid)
                            },
                            onToggleDiscard = { wizardViewModel.toggleDiscardMode() },
                            onDrawTreasureCard = { wizardViewModel.drawTreasureCardInDuel() },
                            onPassTurn = { wizardViewModel.passDuelTurn() },
                            onCancelSubmittedSpell = { wizardViewModel.cancelSubmittedSpell() },
                            onForceResolveRound = { wizardViewModel.forceResolveCoopRoundNow() },
                            onAdvanceGauntletRoom = { wizardViewModel.advanceGauntletNextRoom() },
                            onEquipGear = { gear -> wizardViewModel.buyAndEquipGear(gear) },
                            onExitDuel = { fled -> wizardViewModel.exitDuel(fled) },
                            isAudioMuted = isAudioMuted,
                            onToggleAudioMute = { ArcaneAudioManager.toggleMute() },
                            onOpenSettings = { showSettingsDialog = true },
                            isSettingsOpen = showSettingsDialog
                        )
                    } else {
                        when (currentTab) {
                            GameTab.WORLD -> WorldExplorationScreen(
                                wizard = activeWizard,
                                worldState = wizardViewModel.worldState,
                                trackedQuestId = trackedQuestId,
                                onSelectTrackedQuest = { qId -> wizardViewModel.selectTrackedQuest(qId) },
                                onUpdateAppearance = { app -> wizardViewModel.updateAppearance(app) },
                                onLearnSpell = { spell -> wizardViewModel.learnSpell(spell) },
                                onCollectWisp = { isHp -> wizardViewModel.onWispCollected(isHp) },
                                onZoneChanged = { zone -> wizardViewModel.onZoneChanged(zone) },
                                onStartDuel = { enemy -> wizardViewModel.startDuel(enemy) },
                                onBuyGear = { gear -> wizardViewModel.buyAndEquipGear(gear) },
                                onBuyOrEquipCastle = { castle -> wizardViewModel.buyOrEquipCastle(castle) },
                                onBuyFurniture = { furn -> wizardViewModel.buyFurniture(furn) },
                                onTogglePlaceFurniture = { id -> wizardViewModel.togglePlaceFurniture(id) },
                                onSellGear = { id -> wizardViewModel.sellGear(id) },
                                onSellTreasureCard = { id -> wizardViewModel.sellTreasureCard(id) },
                                onSellFurniture = { id -> wizardViewModel.sellFurniture(id) },
                                onSellCastle = { id -> wizardViewModel.sellCastle(id) },
                                onRestAtCommons = { wizardViewModel.restAtCommons() },
                                onOpenSpellbook = { currentTab = GameTab.SPELLBOOK },
                                onOpenSocialHub = { currentTab = GameTab.SOCIAL_HUB },
                                onSwitchWizard = { wizardViewModel.enterWizardSelect() },
                                onSignOut = onRequestSignOut,
                                openBattlesState = openBattlesState,
                                onJoinBattle = { battle -> wizardViewModel.joinCoopBattle(battle) },
                                showTutorial = showTutorial,
                                tutorialAlreadyCompleted = (settings?.tutorialCompleted == true),
                                onOpenTutorial = { wizardViewModel.openTutorialOptional() },
                                onCompleteTutorial = { wizardViewModel.completeTutorial() },
                                onDismissTutorialOptional = { wizardViewModel.dismissTutorialOptional() },
                                onInteractEstateBuff = { furnName, isFountain -> wizardViewModel.interactWithEstateBuff(furnName, isFountain) },
                                onStartTrainingDummyDuel = { wizardViewModel.startTrainingDummyDuel() },
                                onStartCastlePvp = { wizardViewModel.startCastlePvpBattle() },
                                onStartGauntletRun = { gauntletId -> wizardViewModel.startGauntletRun(gauntletId) },
                                publicWizardsState = publicWizardsState,
                                friendshipsState = friendshipsState,
                                onSendFriendRequest = { target -> socialViewModel.sendFriendRequest(activeWizard, target) },
                                onRespondFriendRequest = { id, accept -> socialViewModel.respondFriendRequest(id, accept) },
                                onUnfriend = { id -> socialViewModel.unfriend(id) },
                                onTeleportToFriend = { target -> wizardViewModel.teleportToFriend(target) },
                                onSyncWorldPresence = { force -> wizardViewModel.syncWorldPresence(force) },
                                isAudioMuted = isAudioMuted,
                                onToggleAudioMute = { ArcaneAudioManager.toggleMute() },
                                onOpenSettings = { showSettingsDialog = true },
                                isExternalModalOpen = showSettingsDialog,
                                onUpdateCustomization = { targetId, name, app, hatId, robeId, wandId, petNames ->
                                    wizardViewModel.updateWizardCustomization(
                                        targetWizardId = targetId,
                                        wizardName = name,
                                        appearance = app,
                                        cosmeticHatId = hatId,
                                        cosmeticRobeId = robeId,
                                        cosmeticWandId = wandId,
                                        petNames = petNames
                                    )
                                }
                            )

                            GameTab.SPELLBOOK -> SpellbookScreen(
                                wizard = activeWizard,
                                trackedQuestId = trackedQuestId,
                                onSelectTrackedQuest = { qId -> wizardViewModel.selectTrackedQuest(qId) },
                                onAddSpellCopy = { id -> wizardViewModel.toggleSpellInDeck(id) },
                                onRemoveSpellCopy = { id -> wizardViewModel.removeOneSpellCopyFromDeck(id) },
                                onLearnSpell = { spell -> wizardViewModel.learnSpell(spell) },
                                onBuyOrEquipGear = { gear -> wizardViewModel.buyAndEquipGear(gear) },
                                onBuyOrEquipCastle = { castle -> wizardViewModel.buyOrEquipCastle(castle) },
                                onBuyFurniture = { furn -> wizardViewModel.buyFurniture(furn) },
                                onTogglePlaceFurniture = { id -> wizardViewModel.togglePlaceFurniture(id) },
                                onSellGear = { id -> wizardViewModel.sellGear(id) },
                                onSellTreasureCard = { id -> wizardViewModel.sellTreasureCard(id) },
                                onSellFurniture = { id -> wizardViewModel.sellFurniture(id) },
                                onSellCastle = { id -> wizardViewModel.sellCastle(id) },
                                onFeedPetSnack = { wizardViewModel.feedPetSnack() },
                                onCraftRecipe = { recipeId -> wizardViewModel.craftRecipe(recipeId) },
                                onEquipBadge = { badgeId -> wizardViewModel.equipCosmeticBadge(badgeId) },
                                onBackToWorld = { currentTab = GameTab.WORLD },
                                onOpenSocialHub = { currentTab = GameTab.SOCIAL_HUB },
                                onUpdateCustomization = { targetId, name, app, hatId, robeId, wandId, petNames ->
                                    wizardViewModel.updateWizardCustomization(
                                        targetWizardId = targetId,
                                        wizardName = name,
                                        appearance = app,
                                        cosmeticHatId = hatId,
                                        cosmeticRobeId = robeId,
                                        cosmeticWandId = wandId,
                                        petNames = petNames
                                    )
                                }
                            )

                            GameTab.SOCIAL_HUB -> SocialHubScreen(
                                wizard = activeWizard,
                                publicWizardsState = publicWizardsState,
                                commonsMessagesState = commonsMessagesState,
                                friendshipsState = friendshipsState,
                                bazaarOffersState = bazaarOffersState,
                                tradesState = tradesState,
                                onPostChat = { text, tag -> socialViewModel.postChat(activeWizard, text, tag) },
                                onSendFriendRequest = { target -> socialViewModel.sendFriendRequest(activeWizard, target) },
                                onRespondFriendRequest = { id, accept -> socialViewModel.respondFriendRequest(id, accept) },
                                onUnfriend = { id -> socialViewModel.unfriend(id) },
                                onPostBazaarOffer = { offeredId, reqId, price ->
                                    socialViewModel.postBazaarOffer(activeWizard, offeredId, reqId, price)
                                },
                                onClaimBazaarOffer = { offer -> socialViewModel.claimBazaarOffer(activeWizard, offer) },
                                onCancelBazaarOffer = { offer -> socialViewModel.cancelBazaarOffer(activeWizard, offer) },
                                onStartLiveTrade = { target, cards, gold, gearIds ->
                                    socialViewModel.startTrade(activeWizard, target, cards, gold, gearIds)
                                },
                                onUpdateLiveTrade = { session, cards, gold, gearIds ->
                                    socialViewModel.updateTradeOffer(activeWizard, session, cards, gold, gearIds)
                                },
                                onAcceptLiveTrade = { session -> socialViewModel.acceptTrade(activeWizard, session) },
                                onCancelLiveTrade = { id -> socialViewModel.cancelTrade(id) },
                                onClaimCompletedTrade = { session -> socialViewModel.claimCompletedTradeIfNeeded(activeWizard, session) },
                                onBackToWorld = { currentTab = GameTab.WORLD },
                                onOpenSpellbook = { currentTab = GameTab.SPELLBOOK },
                                openBattlesState = openBattlesState,
                                onJoinBattle = { battle -> wizardViewModel.joinCoopBattle(battle) },
                                petHatchSessionsState = petHatchSessionsState,
                                onStartPetHatch = { partner, myPetId, mcId, wcId, statKey ->
                                    socialViewModel.startPetHatch(activeWizard, partner, myPetId, mcId, wcId, statKey)
                                },
                                onUpdatePetHatch = { session, myPetId, mcId, wcId, statKey ->
                                    socialViewModel.updatePetHatch(activeWizard, session, myPetId, mcId, wcId, statKey)
                                },
                                onAcceptPetHatch = { session -> socialViewModel.acceptPetHatch(activeWizard, session) },
                                onClaimPetHatch = { session -> socialViewModel.claimCompletedPetHatchIfNeeded(activeWizard, session) },
                                onCancelPetHatch = { hatchId -> socialViewModel.cancelPetHatch(hatchId) },
                                onTeleportToFriend = { target ->
                                    currentTab = GameTab.WORLD
                                    wizardViewModel.teleportToFriend(target)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = gameSettings,
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (requiresDeletionReauth) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Verify identity",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text("Confirm Account Deletion")
                }
            },
            text = {
                Text(
                    "Your 24-hour deletion timer has expired. Re-verify your Google Sign-In to permanently delete all wizards, cloud saves, and your account credential."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val activity = context as? Activity
                                if (activity == null) {
                                    wizardViewModel.showBanner("Unable to launch Google verification from this context.")
                                    return@launch
                                }
                                val clientId = context.getString(R.string.default_web_client_id)
                                val option = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                                val req = GetCredentialRequest.Builder().addCredentialOption(option).build()
                                val cred = credentialManager.getCredential(activity, req).credential
                                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                                    wizardViewModel.completeReauthDeletionWithToken(token)
                                } else {
                                    wizardViewModel.showBanner("Unexpected Google credential response.")
                                }
                            } catch (_: NoCredentialException) {
                                wizardViewModel.showBanner("No Google credentials available on this device.")
                            } catch (e: Exception) {
                                wizardViewModel.showBanner(e.localizedMessage ?: "Google verification cancelled.")
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("verify_reauth_delete_button")
                ) {
                    Text("Verify Google & Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { wizardViewModel.cancelFullDataDeletion() },
                    enabled = !isBusy,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancel Deletion")
                }
            }
        )
    }
}

@Composable
private fun ProfileErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Unable to load your Wizard profile",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error
            )
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag("retry_profile_button")
                ) {
                    Text("Retry")
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("error_sign_out_button")
                ) {
                    Text("Sign Out")
                }
            }
        }
    }
}
