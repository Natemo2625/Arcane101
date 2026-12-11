package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BazaarOffer
import com.example.model.CommonsMessage
import com.example.model.CoopDuelBattle
import com.example.model.Friendship
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.PetHatchSession
import com.example.model.PublicWizard
import com.example.model.SpellCatalog
import com.example.model.TradeSession
import com.example.model.WizardSave
import com.example.ui.theme.AstralGold
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import com.example.viewmodel.UiState

@Composable
fun SocialHubScreen(
    wizard: WizardSave,
    publicWizardsState: UiState<List<PublicWizard>>,
    commonsMessagesState: UiState<List<CommonsMessage>>,
    friendshipsState: UiState<List<Friendship>>,
    bazaarOffersState: UiState<List<BazaarOffer>>,
    tradesState: UiState<List<TradeSession>>,
    onPostChat: (String, String?) -> Unit,
    onSendFriendRequest: (PublicWizard) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onUnfriend: (String) -> Unit,
    onPostBazaarOffer: (String, String, Long) -> Unit,
    onClaimBazaarOffer: (BazaarOffer) -> Unit,
    onCancelBazaarOffer: (BazaarOffer) -> Unit,
    onStartLiveTrade: (PublicWizard, List<String>, Long, List<String>) -> Unit,
    onUpdateLiveTrade: (TradeSession, List<String>, Long, List<String>) -> Unit,
    onAcceptLiveTrade: (TradeSession) -> Unit,
    onCancelLiveTrade: (String) -> Unit,
    onClaimCompletedTrade: (TradeSession) -> Unit = {},
    onBackToWorld: () -> Unit,
    onOpenSpellbook: () -> Unit,
    openBattlesState: UiState<List<CoopDuelBattle>> = UiState.Success(emptyList()),
    onJoinBattle: (CoopDuelBattle) -> Unit = {},
    petHatchSessionsState: UiState<List<PetHatchSession>> = UiState.Success(emptyList()),
    onStartPetHatch: (PublicWizard, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onUpdatePetHatch: (PetHatchSession, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onAcceptPetHatch: (PetHatchSession) -> Unit = {},
    onClaimPetHatch: (PetHatchSession) -> Unit = {},
    onCancelPetHatch: (String) -> Unit = {},
    onTeleportToFriend: (PublicWizard) -> Unit = {}
) {
    BackHandler { onBackToWorld() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPostBazaarDialog by remember { mutableStateOf(false) }
    var tradeTargetWizard by remember { mutableStateOf<PublicWizard?>(null) }
    var editingTradeSession by remember { mutableStateOf<TradeSession?>(null) }
    var hatchTargetWizard by remember { mutableStateOf<PublicWizard?>(null) }
    var editingHatchSession by remember { mutableStateOf<PetHatchSession?>(null) }

    LaunchedEffect(tradesState, wizard.userId, wizard.id) {
        val list = (tradesState as? UiState.Success)?.data.orEmpty()
        list.filter { it.status == "completed" && !it.appliedByIds.contains(wizard.userId) }
            .forEach { onClaimCompletedTrade(it) }
    }

    LaunchedEffect(petHatchSessionsState, wizard.userId, wizard.id) {
        val list = (petHatchSessionsState as? UiState.Success)?.data.orEmpty()
        list.filter { it.status == "completed" && !it.claimedByIds.contains(wizard.userId) }
            .forEach { onClaimPetHatch(it) }
    }

    val tabs = listOf("Plaza Chat", "Wizards", "Exchange", "Live Trades", "Active Duels", "Pet Hatchery")

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .safeDrawingPadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_social_bazaar),
                        contentDescription = "Starfall Plaza and Grand Exchange",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.74f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBackToWorld,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to 3D World",
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Social & Trading Hub",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${wizard.gold} Gold • ${wizard.treasureCards.size} Treasure Cards",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onBackToWorld,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 42.dp)
                            ) {
                                Icon(Icons.Filled.Explore, contentDescription = "Explore 3D", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("3D World", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onOpenSpellbook,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 42.dp)
                            ) {
                                Icon(Icons.Filled.AutoStories, contentDescription = "Spellbook", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Spellbook", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                ArcanePillTabs(
                    tabs = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTagPrefix = "social_tab"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> CommonsChatTab(
                    messagesState = commonsMessagesState,
                    onPostChat = onPostChat
                )
                1 -> WizardsAndFriendsTab(
                    myUid = wizard.userId,
                    myLevel = wizard.level.toInt(),
                    myPetAffinity = wizard.petAffinityFor(wizard.equippedPetId),
                    publicWizardsState = publicWizardsState,
                    friendshipsState = friendshipsState,
                    onSendFriendRequest = onSendFriendRequest,
                    onRespondFriendRequest = onRespondFriendRequest,
                    onUnfriend = onUnfriend,
                    onTeleportToFriend = onTeleportToFriend,
                    onProposeTrade = { target -> tradeTargetWizard = target },
                    onProposeHatch = { target -> hatchTargetWizard = target }
                )
                2 -> BazaarOffersTab(
                    wizard = wizard,
                    offersState = bazaarOffersState,
                    onOpenPostOffer = { showPostBazaarDialog = true },
                    onClaimOffer = onClaimBazaarOffer,
                    onCancelOffer = onCancelBazaarOffer
                )
                3 -> LiveTradesTab(
                    wizard = wizard,
                    tradesState = tradesState,
                    onEditOffer = { session -> editingTradeSession = session },
                    onAcceptTrade = onAcceptLiveTrade,
                    onCancelTrade = onCancelLiveTrade
                )
                4 -> ActiveDuelsTab(
                    wizard = wizard,
                    openBattlesState = openBattlesState,
                    onJoinBattle = onJoinBattle
                )
                5 -> PetHatcheryTab(
                    wizard = wizard,
                    sessionsState = petHatchSessionsState,
                    onEditHatch = { session -> editingHatchSession = session },
                    onAcceptHatch = onAcceptPetHatch,
                    onCancelHatch = onCancelPetHatch
                )
            }
        }
    }

    if (showPostBazaarDialog) {
        PostBazaarOfferDialog(
            wizard = wizard,
            onDismiss = { showPostBazaarDialog = false },
            onPost = { offeredId, reqId, goldPrice ->
                onPostBazaarOffer(offeredId, reqId, goldPrice)
                showPostBazaarDialog = false
            }
        )
    }

    val startTarget = tradeTargetWizard
    if (startTarget != null) {
        SelectTradeOfferDialog(
            title = "Start Trade with ${startTarget.wizardName} (Lv.${startTarget.level})",
            wizard = wizard,
            initialCards = emptyList(),
            initialGearIds = emptyList(),
            initialGold = 0L,
            onDismiss = { tradeTargetWizard = null },
            onConfirm = { cards, gold, gearIds ->
                onStartLiveTrade(startTarget, cards, gold, gearIds)
                tradeTargetWizard = null
                selectedTab = 3
            }
        )
    }

    val editTrade = editingTradeSession
    if (editTrade != null) {
        val isInit = editTrade.initiatorId == wizard.userId
        SelectTradeOfferDialog(
            title = "Update Your Trade Offer",
            wizard = wizard,
            initialCards = if (isInit) editTrade.initiatorCards else editTrade.partnerCards,
            initialGearIds = if (isInit) editTrade.initiatorGearIds else editTrade.partnerGearIds,
            initialGold = if (isInit) editTrade.initiatorGold else editTrade.partnerGold,
            onDismiss = { editingTradeSession = null },
            onConfirm = { cards, gold, gearIds ->
                onUpdateLiveTrade(editTrade, cards, gold, gearIds)
                editingTradeSession = null
            }
        )
    }

    val hatchTarget = hatchTargetWizard
    if (hatchTarget != null) {
        SelectPetHatchDialog(
            title = "Hatch Max-Affinity Pet with ${hatchTarget.wizardName} (Any Lv)",
            wizard = wizard,
            initialMayCast = SpellCatalog.getGear(wizard.equippedPetId).mayCastAbilities.firstOrNull()?.spellId ?: "fire_cat",
            initialWillCast = SpellCatalog.getGear(wizard.equippedPetId).willCastAbilities.firstOrNull()?.spellId ?: "fire_blade",
            initialStatMod = SpellCatalog.PetStatModType.DAMAGE.key,
            onDismiss = { hatchTargetWizard = null },
            onConfirm = { mcId, wcId, statKey ->
                onStartPetHatch(hatchTarget, wizard.equippedPetId.ifBlank { "pet_imp" }, mcId, wcId, statKey)
                hatchTargetWizard = null
                selectedTab = 5
            }
        )
    }

    val editHatch = editingHatchSession
    if (editHatch != null) {
        SelectPetHatchDialog(
            title = "Update Pet Hatchery Talents",
            wizard = wizard,
            initialMayCast = editHatch.chosenMayCastSpellId,
            initialWillCast = editHatch.chosenWillCastSpellId,
            initialStatMod = editHatch.chosenStatModType,
            onDismiss = { editingHatchSession = null },
            onConfirm = { mcId, wcId, statKey ->
                onUpdatePetHatch(editHatch, wizard.equippedPetId.ifBlank { "pet_imp" }, mcId, wcId, statKey)
                editingHatchSession = null
            }
        )
    }
}

@Composable
private fun CommonsChatTab(
    messagesState: UiState<List<CommonsMessage>>,
    onPostChat: (String, String?) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val quickEmotes = listOf(
        "Need help in Tempest Causeway!" to "quest",
        "Anyone trading Hex Gambit TCs?" to "trade",
        "Looking for Duel partner!" to "duel",
        "Good game, Wizards!" to "gg"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickEmotes) { (msg, tag) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clickable { onPostChat(msg, tag) }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 860.dp)
        ) {
            when (messagesState) {
                UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(messagesState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Success -> {
                    val msgs = messagesState.data
                    if (msgs.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            EmptyStateCard(
                                title = "Starfall Plaza Chat",
                                subtitle = "Only messages sent since you signed in appear here. Say hello or tap a quick emote above!"
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(msgs, key = { it.id }) { m ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = BorderStroke(1.dp, m.magicSchool.primaryColor.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(m.magicSchool.primaryColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${m.level}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(m.wizardName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = m.magicSchool.accentColor)
                                                Text("• ${m.magicSchool.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(text = m.text, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 240) draft = it },
                    placeholder = { Text("Say something in Starfall Plaza...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("commons_chat_input")
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onPostChat(draft, null)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("commons_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Plaza Message",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardsAndFriendsTab(
    myUid: String,
    myLevel: Int,
    myPetAffinity: Int,
    publicWizardsState: UiState<List<PublicWizard>>,
    friendshipsState: UiState<List<Friendship>>,
    onSendFriendRequest: (PublicWizard) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onUnfriend: (String) -> Unit,
    onTeleportToFriend: (PublicWizard) -> Unit,
    onProposeTrade: (PublicWizard) -> Unit,
    onProposeHatch: (PublicWizard) -> Unit
) {
    val publicList = (publicWizardsState as? UiState.Success)?.data.orEmpty()
    val publicByUid = remember(publicList) { publicList.associateBy { it.userId } }
    val allFriendships = (friendshipsState as? UiState.Success)?.data.orEmpty()
    val acceptedFriendUids = remember(allFriendships, myUid) {
        allFriendships.filter { it.status == "accepted" }
            .map { if (it.requesterId == myUid) it.recipientId else it.requesterId }
            .toSet()
    }
    val pendingFriendUids = remember(allFriendships, myUid) {
        allFriendships.filter { it.status == "pending" }
            .map { if (it.requesterId == myUid) it.recipientId else it.requesterId }
            .toSet()
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 330.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (friendshipsState is UiState.Success) {
            val pendingIncoming = friendshipsState.data.filter { it.status == "pending" && it.recipientId == myUid }
            val accepted = friendshipsState.data.filter { it.status == "accepted" }

            if (pendingIncoming.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Incoming Friend Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                gridItems(pendingIncoming, key = { it.id }) { fr ->
                    val school = MagicSchool.fromRaw(fr.requesterSchool)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, school.accentColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fr.requesterName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = school.accentColor)
                                Text("${school.displayName} Wizard", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(
                                onClick = { onRespondFriendRequest(fr.id, true) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Accept Friend", tint = LifeEmerald)
                            }
                            IconButton(
                                onClick = { onRespondFriendRequest(fr.id, false) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Decline Friend", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            if (accepted.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Friends (${accepted.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LifeEmerald)
                }
                gridItems(accepted, key = { it.id }) { fr ->
                    val isRequester = fr.requesterId == myUid
                    val friendUid = if (isRequester) fr.recipientId else fr.requesterId
                    val friendName = if (isRequester) fr.recipientName else fr.requesterName
                    val friendSchool = MagicSchool.fromRaw(if (isRequester) fr.recipientSchool else fr.requesterSchool)
                    val pub = publicByUid[friendUid]
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(friendSchool.primaryColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = pub?.level?.toString() ?: friendSchool.displayName.take(1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pub?.wizardName ?: friendName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = friendSchool.accentColor)
                                    Text(
                                        text = if (pub != null) "${friendSchool.displayName} • ${pub.currentZone}" else "${friendSchool.displayName} • Offline",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (pub != null) ManaCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { if (pub != null) onTeleportToFriend(pub) },
                                    enabled = pub != null,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ManaCyan, contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .testTag("social_teleport_friend_$friendUid")
                                ) {
                                    Icon(Icons.Filled.Bolt, contentDescription = "Teleport to Friend", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Teleport", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { onUnfriend(fr.id) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 42.dp)
                                ) {
                                    Text("Remove", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Wizards in the Realm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        when (publicWizardsState) {
            UiState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CircularProgressIndicator() }
            is UiState.Error -> item(span = { GridItemSpan(maxLineSpan) }) { Text(publicWizardsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                val others = publicWizardsState.data.filter { it.userId != myUid }
                if (others.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "You're the First Wizard Here",
                            subtitle = "Other signed-in players will appear in this live Astral directory so you can add friends and trade Treasure Cards."
                        )
                    }
                } else {
                    gridItems(others, key = { it.userId }) { w ->
                        val isFriend = acceptedFriendUids.contains(w.userId)
                        val isPending = pendingFriendUids.contains(w.userId)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, w.magicSchool.primaryColor.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(w.magicSchool.primaryColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${w.level}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(w.wizardName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = w.magicSchool.accentColor)
                                        Text(
                                            text = "${w.magicSchool.displayName} • ${w.currentZone} • ${w.wins} Wins",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    when {
                                        isFriend -> {
                                            Button(
                                                onClick = { onTeleportToFriend(w) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = ManaCyan, contentColor = Color.White),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 42.dp)
                                            ) {
                                                Icon(Icons.Filled.Bolt, contentDescription = "Teleport", modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Teleport", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            }
                                        }
                                        isPending -> {
                                            OutlinedButton(
                                                onClick = {},
                                                enabled = false,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 42.dp)
                                            ) {
                                                Text("Pending", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            }
                                        }
                                        else -> {
                                            OutlinedButton(
                                                onClick = { onSendFriendRequest(w) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 42.dp)
                                            ) {
                                                Icon(Icons.Filled.PersonAdd, contentDescription = "Add Friend", modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Add", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            }
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onProposeHatch(w) },
                                        enabled = myPetAffinity >= SpellCatalog.MAX_PET_AFFINITY,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 42.dp)
                                            .testTag("propose_hatch_${w.userId}")
                                    ) {
                                        Icon(Icons.Filled.Pets, contentDescription = "Hatch Pet (Any Level)", modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (myPetAffinity >= SpellCatalog.MAX_PET_AFFINITY) "Hatch" else "${myPetAffinity}/100",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }

                                    val levelMatched = SpellCatalog.canTradeAtLevels(myLevel, w.level.toInt())
                                    Button(
                                        onClick = { onProposeTrade(w) },
                                        enabled = levelMatched,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 42.dp)
                                    ) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Trade", modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (levelMatched) "Trade (${w.featuredTcCount})" else "Lv ±${SpellCatalog.MAX_TRADE_LEVEL_DIFF}",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BazaarOffersTab(
    wizard: WizardSave,
    offersState: UiState<List<BazaarOffer>>,
    onOpenPostOffer: () -> Unit,
    onClaimOffer: (BazaarOffer) -> Unit,
    onCancelOffer: (BazaarOffer) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 330.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Button(
                onClick = onOpenPostOffer,
                enabled = wizard.treasureCards.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("post_bazaar_offer_button")
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = "List Treasure Card")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (wizard.treasureCards.isEmpty()) "Win Duels to Earn Tradable Treasure Cards"
                    else "Post Treasure Card to Exchange",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        when (offersState) {
            UiState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CircularProgressIndicator() }
            is UiState.Error -> item(span = { GridItemSpan(maxLineSpan) }) { Text(offersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (offersState.data.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "Exchange Trade Board is Open",
                            subtitle = "Post one of your Treasure Cards above so any Wizard in the Realm can claim or trade for it!"
                        )
                    }
                } else {
                    gridItems(offersState.data, key = { it.id }) { offer ->
                        val school = MagicSchool.fromRaw(offer.offeredCardSchool)
                        val isMine = offer.sellerId == wizard.userId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, school.accentColor.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(offer.offeredCardName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AstralGold)
                                    Text("Listed by ${offer.sellerName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val reqText = buildString {
                                        if (offer.goldPrice > 0) append("${offer.goldPrice} Gold")
                                        if (offer.requestedCardId.isNotBlank()) {
                                            if (isNotEmpty()) append(" + ")
                                            append(SpellCatalog.getSpell(offer.requestedCardId).name)
                                        }
                                        if (isEmpty()) append("Free Gift")
                                    }
                                    Text("Price: $reqText", style = MaterialTheme.typography.bodySmall, color = school.accentColor)
                                }
                                if (isMine) {
                                    OutlinedButton(
                                        onClick = { onCancelOffer(offer) },
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) { Text("Cancel") }
                                } else {
                                    Button(
                                        onClick = { onClaimOffer(offer) },
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) { Text("Claim") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTradesTab(
    wizard: WizardSave,
    tradesState: UiState<List<TradeSession>>,
    onEditOffer: (TradeSession) -> Unit,
    onAcceptTrade: (TradeSession) -> Unit,
    onCancelTrade: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 350.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (tradesState) {
            UiState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CircularProgressIndicator() }
            is UiState.Error -> item(span = { GridItemSpan(maxLineSpan) }) { Text(tradesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (tradesState.data.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "No Active Live Trades",
                            subtitle = "Select a Wizard from the Wizards tab and tap Trade to open a real-time Treasure Card swap!"
                        )
                    }
                } else {
                    gridItems(tradesState.data, key = { it.id }) { trade ->
                        val isInit = trade.initiatorId == wizard.userId
                        val partnerName = if (isInit) trade.partnerName else trade.initiatorName
                        val myAccepted = if (isInit) trade.initiatorAccepted else trade.partnerAccepted
                        val theirAccepted = if (isInit) trade.partnerAccepted else trade.initiatorAccepted
                        val myCards = if (isInit) trade.initiatorCards else trade.partnerCards
                        val theirCards = if (isInit) trade.partnerCards else trade.initiatorCards
                        val myGear = if (isInit) trade.initiatorGearIds else trade.partnerGearIds
                        val theirGear = if (isInit) trade.partnerGearIds else trade.initiatorGearIds
                        val myGold = if (isInit) trade.initiatorGold else trade.partnerGold
                        val theirGold = if (isInit) trade.partnerGold else trade.initiatorGold
                        val partnerLevel = if (isInit) trade.partnerLevel else trade.initiatorLevel

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, if (trade.status == "completed") LifeEmerald else AstralGold)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Trade with $partnerName (Lv.$partnerLevel • ±${SpellCatalog.MAX_TRADE_LEVEL_DIFF})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AstralGold)
                                    ArcaneStatusPill(text = trade.status.uppercase(), color = LifeEmerald)
                                }
                                val myGearNames = myGear.map { SpellCatalog.getGear(it).name }
                                val theirGearNames = theirGear.map { SpellCatalog.getGear(it).name }
                                val mySummary = (myCards.map { SpellCatalog.getSpell(it).name } + myGearNames).ifEmpty { listOf("No Items") }.joinToString()
                                val theirSummary = (theirCards.map { SpellCatalog.getSpell(it).name } + theirGearNames).ifEmpty { listOf("No Items") }.joinToString()
                                Text(
                                    text = "Your Offer: ${myGold}g + $mySummary",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Their Offer: ${theirGold}g + $theirSummary",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Locks: You=${if (myAccepted) "LOCKED" else "Pending"} • $partnerName=${if (theirAccepted) "LOCKED" else "Pending"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (trade.status == "open") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onEditOffer(trade) },
                                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                        ) { Text("Edit Offer") }
                                        Button(
                                            onClick = { onAcceptTrade(trade) },
                                            enabled = !myAccepted,
                                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                        ) {
                                            Text(if (theirAccepted) "Complete!" else if (myAccepted) "Locked" else "Accept")
                                        }
                                        TextButton(
                                            onClick = { onCancelTrade(trade.id) },
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text("Cancel", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostBazaarOfferDialog(
    wizard: WizardSave,
    onDismiss: () -> Unit,
    onPost: (String, String, Long) -> Unit
) {
    val ownedDistinct = remember(wizard.treasureCards) { wizard.treasureCards.distinct() }
    var selectedCardId by remember { mutableStateOf(ownedDistinct.firstOrNull().orEmpty()) }
    var requestedCardId by remember { mutableStateOf("") }
    var goldPriceText by remember { mutableStateOf("100") }

    ArcaneLandscapeDialog(
        title = "Post Exchange Offer",
        onDismissRequest = onDismiss,
        widthFraction = 0.86f,
        maxWidth = 720.dp,
        heightFraction = 0.86f,
        footer = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
            Button(
                onClick = {
                    val price = (goldPriceText.toLongOrNull() ?: 0L).coerceIn(0L, 50000L)
                    if (selectedCardId.isNotBlank()) onPost(selectedCardId, requestedCardId, price)
                },
                enabled = selectedCardId.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("List Offer") }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Select Card to Offer:", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ownedDistinct) { id ->
                    val sp = SpellCatalog.getSpell(id)
                    val active = id == selectedCardId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { selectedCardId = id }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = sp.name,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            Text("Optional Requested Card:", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    val active = requestedCardId.isEmpty()
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { requestedCardId = "" }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "Gold Only",
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                items(SpellCatalog.treasureCards) { tc ->
                    val active = requestedCardId == tc.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { requestedCardId = tc.id }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = tc.name,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = goldPriceText,
                onValueChange = { raw -> goldPriceText = raw.filter { it.isDigit() }.take(5) },
                label = { Text("Gold Price (0-50000)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SelectTradeOfferDialog(
    title: String,
    wizard: WizardSave,
    initialCards: List<String>,
    initialGearIds: List<String>,
    initialGold: Long,
    onDismiss: () -> Unit,
    onConfirm: (List<String>, Long, List<String>) -> Unit
) {
    val ownedCards = wizard.treasureCards
    val tradableGear = remember(
        wizard.ownedGearIds,
        wizard.equippedHatId,
        wizard.equippedRobeId,
        wizard.equippedWandId,
        wizard.equippedPetId,
        wizard.equippedPinId
    ) {
        SpellCatalog.tradableSpareGearFor(wizard)
    }
    val chosenCards = remember { mutableStateListOf<String>().apply { addAll(initialCards) } }
    val chosenGear = remember {
        mutableStateListOf<String>().apply {
            addAll(initialGearIds.filter { SpellCatalog.isGearTradable(it, wizard) }.take(2))
        }
    }
    var goldText by remember { mutableStateOf(initialGold.toString()) }

    ArcaneLandscapeDialog(
        title = title,
        onDismissRequest = onDismiss,
        widthFraction = 0.88f,
        maxWidth = 740.dp,
        heightFraction = 0.88f,
        footer = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
            Button(
                onClick = {
                    val gold = (goldText.toLongOrNull() ?: 0L).coerceIn(0L, wizard.gold.coerceAtMost(50000L))
                    onConfirm(chosenCards.toList(), gold, chosenGear.toList())
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Confirm Offer") }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Select up to 4 Treasure Cards (${chosenCards.size}/4):", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ownedCards.distinct()) { cardId ->
                    val sp = SpellCatalog.getSpell(cardId)
                    val selected = chosenCards.contains(cardId)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable {
                                if (selected) chosenCards.remove(cardId)
                                else if (chosenCards.size < 4) chosenCards.add(cardId)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = sp.name,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            Text(
                text = "Spare Gear (${chosenGear.size}/2 • Unequipped, Lv ±${SpellCatalog.MAX_TRADE_LEVEL_DIFF}):",
                style = MaterialTheme.typography.labelLarge
            )
            if (tradableGear.isEmpty()) {
                Text(
                    text = "No unequipped non-starter Gear in bag (unequip gear in Spellbook to trade it).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tradableGear, key = { it.id }) { gear ->
                        val selected = chosenGear.contains(gear.id)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) LifeEmerald.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.dp, LifeEmerald) else null,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clickable {
                                    if (selected) chosenGear.remove(gear.id)
                                    else if (chosenGear.size < 2) chosenGear.add(gear.id)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "${gear.name} (${gear.slot.name})",
                                    color = if (selected) LifeEmerald else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = goldText,
                onValueChange = { raw -> goldText = raw.filter { it.isDigit() }.take(5) },
                label = { Text("Gold to Offer (max ${wizard.gold})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActiveDuelsTab(
    wizard: WizardSave,
    openBattlesState: UiState<List<CoopDuelBattle>>,
    onJoinBattle: (CoopDuelBattle) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 330.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (openBattlesState) {
            UiState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CircularProgressIndicator() }
            is UiState.Error -> item(span = { GridItemSpan(maxLineSpan) }) { Text(openBattlesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                val activeList = openBattlesState.data.filter { it.isActiveAndFresh() }
                if (activeList.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "No Active Duel Circles",
                            subtitle = "Enter any Duel Circle in a realm to open a co-op battle that up to 3 other wizards can join!"
                        )
                    }
                } else {
                    gridItems(activeList, key = { it.id }) { battle ->
                        val school = battle.enemyMagicSchool
                        val alreadyIn = battle.participantIds.contains(wizard.userId)
                        val isFull = battle.participantIds.size >= battle.maxPlayers || !battle.joinable
                        val titlePrefix = when {
                            battle.isPvp -> "Castle 4v4 PvP: "
                            battle.gauntletId.isNotBlank() -> "[Gauntlet ${battle.gauntletStage}/3] "
                            else -> ""
                        }
                        val teamStatus = if (battle.isPvp) {
                            val nextSide = if (battle.nextAlternatingTeamIndex() == 0) "Alpha" else "Omega"
                            " • Alpha ${battle.teamCount(0)}/4 vs Omega ${battle.teamCount(1)}/4 (Next: Team $nextSide)"
                        } else ""
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, if (battle.isPvp) ManaCyan else school.accentColor.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = titlePrefix + battle.enemyName + if (battle.enemyIsBoss) " (Boss)" else "",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (battle.isPvp) ManaCyan else school.accentColor
                                    )
                                    Text(
                                        text = "Host: ${battle.hostName} • ${battle.zoneName} • Round ${battle.round}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${battle.participantIds.size}/${battle.maxPlayers} Wizards$teamStatus" +
                                            if (battle.isPvp) "" else " • ${battle.enemyHp}/${battle.enemyMaxHp} HP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ManaCyan
                                    )
                                }
                                Button(
                                    onClick = { onJoinBattle(battle) },
                                    enabled = !alreadyIn && !isFull,
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("social_join_battle_${battle.id}")
                                ) {
                                    Text(
                                        when {
                                            alreadyIn -> "Joined"
                                            isFull -> "Full (${battle.maxPlayers}/${battle.maxPlayers})"
                                            battle.isPvp -> "Join PvP"
                                            else -> "Join Battle"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PetHatcheryTab(
    wizard: WizardSave,
    sessionsState: UiState<List<PetHatchSession>>,
    onEditHatch: (PetHatchSession) -> Unit,
    onAcceptHatch: (PetHatchSession) -> Unit,
    onCancelHatch: (String) -> Unit
) {
    val myAff = wizard.petAffinityFor(wizard.equippedPetId.ifBlank { "pet_imp" })
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 350.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "hatchery_status", span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, if (myAff >= SpellCatalog.MAX_PET_AFFINITY) LifeEmerald else AstralGold)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Pet Hatching & Stat Inheritance (Any Wizard Level!)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AstralGold
                    )
                    Text(
                        text = "Equipped Pet: ${SpellCatalog.getGear(wizard.equippedPetId).name} • Affinity $myAff/${SpellCatalog.MAX_PET_AFFINITY}. Select any friend in the Wizards tab to start a Hatch!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when (sessionsState) {
            UiState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) { CircularProgressIndicator() }
            is UiState.Error -> item(span = { GridItemSpan(maxLineSpan) }) { Text(sessionsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (sessionsState.data.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "No Active Hatchery Eggs",
                            subtitle = "Max out a pet's Affinity (100/100) via duels or Pet Snacks, then tap Hatch next to any Wizard!"
                        )
                    }
                } else {
                    gridItems(sessionsState.data, key = { it.id }) { session ->
                        val isInit = session.initiatorId == wizard.userId
                        val partnerName = if (isInit) session.partnerName else session.initiatorName
                        val myAccepted = if (isInit) session.initiatorAccepted else session.partnerAccepted
                        val theirAccepted = if (isInit) session.partnerAccepted else session.initiatorAccepted
                        val mcSpell = SpellCatalog.getSpell(SpellCatalog.resolveHatchSpellId(session.chosenMayCastSpellId, false).ifBlank { "fire_cat" })
                        val wcSpell = SpellCatalog.getSpell(SpellCatalog.resolveHatchSpellId(session.chosenWillCastSpellId, true).ifBlank { "fire_blade" })
                        val statMod = SpellCatalog.PetStatModType.fromKey(session.chosenStatModType)

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, if (session.status == "completed") LifeEmerald else ManaCyan)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Hatching with $partnerName • ${session.status.uppercase()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (session.status == "completed") LifeEmerald else ManaCyan
                                )
                                Text(
                                    text = "Inherited May-Cast: ${mcSpell.name} • Will-Cast: ${wcSpell.name} • Stat: +${statMod.bonusValue}${statMod.unit}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Locks: You=${if (myAccepted) "LOCKED" else "Pending"} • $partnerName=${if (theirAccepted) "LOCKED" else "Pending"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (session.status == "open") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onEditHatch(session) },
                                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                        ) {
                                            Text("Pick Talents")
                                        }
                                        Button(
                                            onClick = { onAcceptHatch(session) },
                                            enabled = !myAccepted,
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 44.dp)
                                                .testTag("accept_hatch_${session.id}")
                                        ) {
                                            Text(if (theirAccepted) "Hatch Now!" else if (myAccepted) "Locked" else "Accept")
                                        }
                                        TextButton(
                                            onClick = { onCancelHatch(session.id) },
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        ) {
                                            Text("Cancel", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectPetHatchDialog(
    title: String,
    wizard: WizardSave,
    initialMayCast: String,
    initialWillCast: String,
    initialStatMod: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    val petItems = remember { SpellCatalog.gearCatalog.filter { it.slot == GearSlot.PET } }
    val mayCastSpellIds = remember(petItems) {
        petItems.flatMap { it.mayCastAbilities }.map { it.spellId }.distinct()
    }
    val willCastSpellIds = remember(petItems) {
        petItems.flatMap { it.willCastAbilities }.map { it.spellId }.distinct()
    }
    var chosenMayCast by remember {
        mutableStateOf(
            SpellCatalog.resolveHatchSpellId(initialMayCast, false)
                .takeIf { it in mayCastSpellIds } ?: mayCastSpellIds.firstOrNull().orEmpty()
        )
    }
    var chosenWillCast by remember {
        mutableStateOf(
            SpellCatalog.resolveHatchSpellId(initialWillCast, true)
                .takeIf { it in willCastSpellIds } ?: willCastSpellIds.firstOrNull().orEmpty()
        )
    }
    var chosenStatKey by remember { mutableStateOf(SpellCatalog.PetStatModType.fromKey(initialStatMod).key) }

    ArcaneLandscapeDialog(
        title = title,
        onDismissRequest = onDismiss,
        widthFraction = 0.88f,
        maxWidth = 740.dp,
        heightFraction = 0.88f,
        footer = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
            Button(
                onClick = { onConfirm(chosenMayCast, chosenWillCast, chosenStatKey) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_pet_hatch_button")
            ) {
                Text("Confirm Hatch")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Hatching Pet: ${SpellCatalog.getGear(wizard.equippedPetId).name} (100/100 Affinity)",
                style = MaterialTheme.typography.labelLarge,
                color = LifeEmerald
            )
            Text("Choose Inherited May-Cast Spell:", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mayCastSpellIds) { spId ->
                    val sp = SpellCatalog.getSpell(spId)
                    val active = spId == chosenMayCast
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) AstralGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, AstralGold) else null,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { chosenMayCast = spId }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(sp.name, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Text("Choose Inherited Will-Cast Spell:", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(willCastSpellIds) { spId ->
                    val sp = SpellCatalog.getSpell(spId)
                    val active = spId == chosenWillCast
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) ManaCyan.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, ManaCyan) else null,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { chosenWillCast = spId }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(sp.name, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Text("Choose Inherited Stat Modifier:", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SpellCatalog.PetStatModType.entries) { st ->
                    val active = st.key == chosenStatKey
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) LifeEmerald.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, LifeEmerald) else null,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clickable { chosenStatKey = st.key }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("+${st.bonusValue}${st.unit}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
