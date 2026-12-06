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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BazaarOffer
import com.example.model.CommonsMessage
import com.example.model.CoopDuelBattle
import com.example.model.Friendship
import com.example.model.MagicSchool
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
    onStartLiveTrade: (PublicWizard, List<String>, Long) -> Unit,
    onUpdateLiveTrade: (TradeSession, List<String>, Long) -> Unit,
    onAcceptLiveTrade: (TradeSession) -> Unit,
    onCancelLiveTrade: (String) -> Unit,
    onBackToWorld: () -> Unit,
    onOpenSpellbook: () -> Unit,
    openBattlesState: UiState<List<CoopDuelBattle>> = UiState.Success(emptyList()),
    onJoinBattle: (CoopDuelBattle) -> Unit = {}
) {
    BackHandler { onBackToWorld() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPostBazaarDialog by remember { mutableStateOf(false) }
    var tradeTargetWizard by remember { mutableStateOf<PublicWizard?>(null) }
    var editingTradeSession by remember { mutableStateOf<TradeSession?>(null) }

    val tabs = listOf("Plaza Chat", "Wizards", "Exchange", "Live Trades", "Active Duels")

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
                        .height(58.dp)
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
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackToWorld) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to 3D World",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Social & Trading Hub",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${wizard.gold} Gold • ${wizard.treasureCards.size} Treasure Cards",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onBackToWorld,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Explore, contentDescription = "Explore 3D", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("3D World", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = onOpenSpellbook,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.AutoStories, contentDescription = "Spellbook", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Spellbook", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("social_tab_$idx")
                        )
                    }
                }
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
                    publicWizardsState = publicWizardsState,
                    friendshipsState = friendshipsState,
                    onSendFriendRequest = onSendFriendRequest,
                    onRespondFriendRequest = onRespondFriendRequest,
                    onUnfriend = onUnfriend,
                    onProposeTrade = { target -> tradeTargetWizard = target }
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
            title = "Start Trade with ${startTarget.wizardName}",
            ownedCards = wizard.treasureCards,
            maxGold = wizard.gold,
            initialCards = emptyList(),
            initialGold = 0L,
            onDismiss = { tradeTargetWizard = null },
            onConfirm = { cards, gold ->
                onStartLiveTrade(startTarget, cards, gold)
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
            ownedCards = wizard.treasureCards,
            maxGold = wizard.gold,
            initialCards = if (isInit) editTrade.initiatorCards else editTrade.partnerCards,
            initialGold = if (isInit) editTrade.initiatorGold else editTrade.partnerGold,
            onDismiss = { editingTradeSession = null },
            onConfirm = { cards, gold ->
                onUpdateLiveTrade(editTrade, cards, gold)
                editingTradeSession = null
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

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickEmotes) { (msg, tag) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { onPostChat(msg, tag) }
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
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
                                title = "Starfall Plaza is Quiet",
                                subtitle = "Send the first message or tap a quick emote above!"
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(msgs, key = { it.id }) { m ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(m.magicSchool.primaryColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${m.level}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(m.wizardName, style = MaterialTheme.typography.titleSmall, color = m.magicSchool.accentColor)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(m.magicSchool.displayName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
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
            Spacer(modifier = Modifier.width(8.dp))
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

@Composable
private fun WizardsAndFriendsTab(
    myUid: String,
    publicWizardsState: UiState<List<PublicWizard>>,
    friendshipsState: UiState<List<Friendship>>,
    onSendFriendRequest: (PublicWizard) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onUnfriend: (String) -> Unit,
    onProposeTrade: (PublicWizard) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (friendshipsState is UiState.Success) {
            val pendingIncoming = friendshipsState.data.filter { it.status == "pending" && it.recipientId == myUid }
            val accepted = friendshipsState.data.filter { it.status == "accepted" }

            if (pendingIncoming.isNotEmpty()) {
                item { Text("Incoming Friend Requests", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
                items(pendingIncoming, key = { it.id }) { fr ->
                    val school = MagicSchool.fromRaw(fr.requesterSchool)
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, school.accentColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fr.requesterName, style = MaterialTheme.typography.titleSmall, color = school.accentColor)
                                Text("${school.displayName} Wizard", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onRespondFriendRequest(fr.id, true) }) {
                                Icon(Icons.Filled.Check, contentDescription = "Accept Friend", tint = LifeEmerald)
                            }
                            IconButton(onClick = { onRespondFriendRequest(fr.id, false) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Decline Friend", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            if (accepted.isNotEmpty()) {
                item { Text("Friends (${accepted.size})", style = MaterialTheme.typography.titleMedium, color = LifeEmerald) }
                items(accepted, key = { it.id }) { fr ->
                    val isRequester = fr.requesterId == myUid
                    val friendName = if (isRequester) fr.recipientName else fr.requesterName
                    val friendSchool = MagicSchool.fromRaw(if (isRequester) fr.recipientSchool else fr.requesterSchool)
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(friendName, style = MaterialTheme.typography.titleSmall, color = friendSchool.accentColor)
                                Text("${friendSchool.displayName} Friend", style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { onUnfriend(fr.id) }) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        item { Text("Wizards in the Realm", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }

        when (publicWizardsState) {
            UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(publicWizardsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                val others = publicWizardsState.data.filter { it.userId != myUid }
                if (others.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "You're the First Wizard Here",
                            subtitle = "Other signed-in players will appear in this live Astral directory so you can add friends and trade Treasure Cards."
                        )
                    }
                } else {
                    items(others, key = { it.userId }) { w ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, w.magicSchool.primaryColor.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(w.magicSchool.primaryColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${w.level}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.wizardName, style = MaterialTheme.typography.titleSmall, color = w.magicSchool.accentColor)
                                    Text("${w.magicSchool.displayName} • ${w.currentZone} • ${w.wins} Wins", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(onClick = { onSendFriendRequest(w) }) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = "Add Friend", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add")
                                }
                                Button(onClick = { onProposeTrade(w) }) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Trade", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Trade (${w.featuredTcCount})")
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Button(
                onClick = onOpenPostOffer,
                enabled = wizard.treasureCards.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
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
            UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(offersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (offersState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Exchange Trade Board is Open",
                            subtitle = "Post one of your Treasure Cards above so any Wizard in the Realm can claim or trade for it!"
                        )
                    }
                } else {
                    items(offersState.data, key = { it.id }) { offer ->
                        val school = MagicSchool.fromRaw(offer.offeredCardSchool)
                        val isMine = offer.sellerId == wizard.userId
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, school.accentColor.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(offer.offeredCardName, style = MaterialTheme.typography.titleSmall, color = AstralGold)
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
                                    OutlinedButton(onClick = { onCancelOffer(offer) }) { Text("Cancel") }
                                } else {
                                    Button(onClick = { onClaimOffer(offer) }) { Text("Claim") }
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (tradesState) {
            UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(tradesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (tradesState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Active Live Trades",
                            subtitle = "Select a Wizard from the Wizards tab and tap Trade to open a real-time Treasure Card swap!"
                        )
                    }
                } else {
                    items(tradesState.data, key = { it.id }) { trade ->
                        val isInit = trade.initiatorId == wizard.userId
                        val partnerName = if (isInit) trade.partnerName else trade.initiatorName
                        val myAccepted = if (isInit) trade.initiatorAccepted else trade.partnerAccepted
                        val theirAccepted = if (isInit) trade.partnerAccepted else trade.initiatorAccepted
                        val myCards = if (isInit) trade.initiatorCards else trade.partnerCards
                        val theirCards = if (isInit) trade.partnerCards else trade.initiatorCards
                        val myGold = if (isInit) trade.initiatorGold else trade.partnerGold
                        val theirGold = if (isInit) trade.partnerGold else trade.initiatorGold

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, if (trade.status == "completed") LifeEmerald else AstralGold)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Trade with $partnerName", style = MaterialTheme.typography.titleSmall, color = AstralGold)
                                    Text(trade.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = LifeEmerald)
                                }
                                Text(
                                    text = "Your Offer: ${myGold}g + ${myCards.map { SpellCatalog.getSpell(it).name }.ifEmpty { listOf("No Cards") }.joinToString()}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Their Offer: ${theirGold}g + ${theirCards.map { SpellCatalog.getSpell(it).name }.ifEmpty { listOf("No Cards") }.joinToString()}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Locks: You=${if (myAccepted) "LOCKED" else "Pending"} • $partnerName=${if (theirAccepted) "LOCKED" else "Pending"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (trade.status == "open") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onEditOffer(trade) }, modifier = Modifier.weight(1f)) { Text("Edit Offer") }
                                        Button(
                                            onClick = { onAcceptTrade(trade) },
                                            enabled = !myAccepted,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(if (theirAccepted) "Complete!" else if (myAccepted) "Locked" else "Accept")
                                        }
                                        TextButton(onClick = { onCancelTrade(trade.id) }) {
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

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .widthIn(max = 640.dp),
        title = { Text("Post Exchange Offer", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Card to Offer:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ownedDistinct) { id ->
                        val sp = SpellCatalog.getSpell(id)
                        val active = id == selectedCardId
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { selectedCardId = id }
                        ) {
                            Text(
                                text = sp.name,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Optional Requested Card:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        val active = requestedCardId.isEmpty()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { requestedCardId = "" }
                        ) {
                            Text(
                                text = "Gold Only",
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    items(SpellCatalog.treasureCards) { tc ->
                        val active = requestedCardId == tc.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { requestedCardId = tc.id }
                        ) {
                            Text(
                                text = tc.name,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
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
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = (goldPriceText.toLongOrNull() ?: 0L).coerceIn(0L, 50000L)
                    if (selectedCardId.isNotBlank()) onPost(selectedCardId, requestedCardId, price)
                },
                enabled = selectedCardId.isNotBlank()
            ) { Text("List Offer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SelectTradeOfferDialog(
    title: String,
    ownedCards: List<String>,
    maxGold: Long,
    initialCards: List<String>,
    initialGold: Long,
    onDismiss: () -> Unit,
    onConfirm: (List<String>, Long) -> Unit
) {
    val chosenCards = remember { mutableStateListOf<String>().apply { addAll(initialCards) } }
    var goldText by remember { mutableStateOf(initialGold.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .widthIn(max = 640.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select up to 4 Treasure Cards (${chosenCards.size}/4):", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ownedCards.distinct()) { cardId ->
                        val sp = SpellCatalog.getSpell(cardId)
                        val selected = chosenCards.contains(cardId)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable {
                                if (selected) chosenCards.remove(cardId)
                                else if (chosenCards.size < 4) chosenCards.add(cardId)
                            }
                        ) {
                            Text(
                                text = sp.name,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = goldText,
                    onValueChange = { raw -> goldText = raw.filter { it.isDigit() }.take(5) },
                    label = { Text("Gold to Offer (max $maxGold)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val gold = (goldText.toLongOrNull() ?: 0L).coerceIn(0L, maxGold.coerceAtMost(50000L))
                    onConfirm(chosenCards.toList(), gold)
                }
            ) { Text("Confirm Offer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ActiveDuelsTab(
    wizard: WizardSave,
    openBattlesState: UiState<List<CoopDuelBattle>>,
    onJoinBattle: (CoopDuelBattle) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (openBattlesState) {
            UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(openBattlesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                val activeList = openBattlesState.data.filter { it.status == "active" }
                if (activeList.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Active Duel Circles",
                            subtitle = "Enter any Duel Circle in a realm to open a co-op battle that up to 3 other wizards can join!"
                        )
                    }
                } else {
                    items(activeList, key = { it.id }) { battle ->
                        val school = battle.enemyMagicSchool
                        val alreadyIn = battle.participantIds.contains(wizard.userId)
                        val isFull = battle.participantIds.size >= 4 || !battle.joinable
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
                                    Text(
                                        text = battle.enemyName + if (battle.enemyIsBoss) " (Boss)" else "",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = school.accentColor
                                    )
                                    Text(
                                        text = "Host: ${battle.hostName} • ${battle.zoneName} • Round ${battle.round}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${battle.participantIds.size}/4 Wizards • ${battle.enemyHp}/${battle.enemyMaxHp} HP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ManaCyan
                                    )
                                }
                                Button(
                                    onClick = { onJoinBattle(battle) },
                                    enabled = !alreadyIn && !isFull,
                                    modifier = Modifier.testTag("social_join_battle_${battle.id}")
                                ) {
                                    Text(
                                        when {
                                            alreadyIn -> "Joined"
                                            isFull -> "Full (4/4)"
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
