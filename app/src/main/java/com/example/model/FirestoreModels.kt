package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class AccountSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val requiresDeletionCode: Boolean = false,
    val deletionCodeHash: String = "",
    val deletionRequestedAtMs: Long? = null,
    val deletionScheduledForMs: Long? = null,
    val activeWizardId: String = "",
    val tutorialCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("requiresDeletionCode", requiresDeletionCode)
        put("deletionCodeHash", deletionCodeHash)
        if (deletionRequestedAtMs != null) put("deletionRequestedAtMs", deletionRequestedAtMs)
        if (deletionScheduledForMs != null) put("deletionScheduledForMs", deletionScheduledForMs)
        put("activeWizardId", activeWizardId)
        put("tutorialCompleted", tutorialCompleted)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
data class HatchedPetTrait(
    val mayCastSpellId: String = "",
    val mayCastLabel: String = "",
    val mayCastChance: Int = 20,
    val willCastSpellId: String = "",
    val willCastLabel: String = "",
    val willCastCooldown: Int = 3,
    val statBonusType: String = "DAMAGE",
    val statBonusValue: Int = 8,
    val hatchedFromPetName: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "mayCastSpellId" to mayCastSpellId,
        "mayCastLabel" to mayCastLabel,
        "mayCastChance" to mayCastChance.toLong(),
        "willCastSpellId" to willCastSpellId,
        "willCastLabel" to willCastLabel,
        "willCastCooldown" to willCastCooldown.toLong(),
        "statBonusType" to statBonusType,
        "statBonusValue" to statBonusValue.toLong(),
        "hatchedFromPetName" to hatchedFromPetName
    )

    companion object {
        fun fromMap(map: Map<*, *>?): HatchedPetTrait? {
            if (map == null) return null
            val mc = map["mayCastSpellId"] as? String ?: ""
            val wc = map["willCastSpellId"] as? String ?: ""
            val st = map["statBonusType"] as? String ?: "DAMAGE"
            if (mc.isBlank() && wc.isBlank() && st.isBlank()) return null
            return HatchedPetTrait(
                mayCastSpellId = mc,
                mayCastLabel = map["mayCastLabel"] as? String ?: "",
                mayCastChance = (map["mayCastChance"] as? Number)?.toInt() ?: 20,
                willCastSpellId = wc,
                willCastLabel = map["willCastLabel"] as? String ?: "",
                willCastCooldown = (map["willCastCooldown"] as? Number)?.toInt() ?: 3,
                statBonusType = st,
                statBonusValue = (map["statBonusValue"] as? Number)?.toInt() ?: 8,
                hatchedFromPetName = map["hatchedFromPetName"] as? String ?: ""
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class WizardSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wizardName: String = "Vespera",
    val school: String = MagicSchool.FIRE.name,
    val level: Long = 1L,
    val xp: Long = 0L,
    val gold: Long = 250L,
    val maxHp: Long = 440L,
    val currentHp: Long = 440L,
    val maxMana: Long = 50L,
    val currentMana: Long = 50L,
    val powerPipChance: Long = 10L,
    val accuracyBonus: Long = 3L,
    val wins: Long = 0L,
    val equippedHatId: String = "hat_apprentice",
    val equippedRobeId: String = "robe_apprentice",
    val equippedWandId: String = "wand_ember",
    val equippedPetId: String = "pet_imp",
    val equippedPinId: String = "pin_none",
    val equippedCastleId: String = "castle_dorm",
    val learnedSpellIds: List<String> = emptyList(),
    val deckSpellIds: List<String> = emptyList(),
    val treasureCards: List<String> = emptyList(),
    val completedQuestIds: List<String> = emptyList(),
    val ownedGearIds: List<String> = emptyList(),
    val discoveredGearIds: List<String> = emptyList(),
    val ownedCastleIds: List<String> = listOf("castle_dorm"),
    val ownedFurnitureIds: List<String> = listOf("furn_rug"),
    val placedFurnitureIds: List<String> = listOf("furn_rug"),
    val cosmeticHatId: String = "",
    val cosmeticRobeId: String = "",
    val cosmeticWandId: String = "",
    val skinToneIndex: Long = 1L,
    val hairStyleIndex: Long = 0L,
    val hairColorIndex: Long = 1L,
    val hatStyleIndex: Long = 0L,
    val robeTrimColorIndex: Long = 0L,
    val hatColorIndex: Long = -1L,
    val robeColorIndex: Long = -1L,
    val wandColorIndex: Long = -1L,
    val petColorIndex: Long = -1L,
    @get:PropertyName("isFemale")
    @PropertyName("isFemale")
    val isFemale: Boolean = false,
    val petAffinities: Map<String, Long> = emptyMap(),
    val petNames: Map<String, String> = emptyMap(),
    val hatchedPetTraits: Map<String, Map<String, Any>> = emptyMap(),
    val reagents: Map<String, Long> = emptyMap(),
    val unlockedBadgeIds: List<String> = emptyList(),
    val equippedBadgeId: String = "",
    val dailyBountyDate: String = "",
    val claimedBountyIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val magicSchool: MagicSchool get() = MagicSchool.fromRaw(school)

    val visualHatId: String
        get() = cosmeticHatId.ifBlank { equippedHatId }.ifBlank { "hat_apprentice" }

    val visualRobeId: String
        get() = cosmeticRobeId.ifBlank { equippedRobeId }.ifBlank { "robe_apprentice" }

    val visualWandId: String
        get() = cosmeticWandId.ifBlank { equippedWandId }.ifBlank { "wand_ember" }

    val effectiveDiscoveredGearIds: List<String>
        get() = (discoveredGearIds + ownedGearIds + listOf(
            equippedHatId, equippedRobeId, equippedWandId, equippedPetId,
            "hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp"
        )).filter { it.isNotBlank() && it != "pin_none" }.distinct().take(200)

    fun petDisplayName(petId: String = equippedPetId): String {
        val targetId = petId.ifBlank { "pet_imp" }
        val custom = petNames[targetId]?.trim().orEmpty()
        return custom.ifBlank { SpellCatalog.getGear(targetId).name }
    }

    fun petAffinityFor(petId: String): Int =
        (petAffinities[petId] ?: 0L).toInt().coerceIn(0, SpellCatalog.MAX_PET_AFFINITY)

    fun hatchedTraitFor(petId: String): HatchedPetTrait? =
        HatchedPetTrait.fromMap(hatchedPetTraits[petId])

    val appearance: WizardAppearance
        get() = WizardAppearance(
            skinToneIndex = skinToneIndex.toInt().coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex),
            hairStyleIndex = hairStyleIndex.toInt().coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex),
            hairColorIndex = hairColorIndex.toInt().coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex),
            hatStyleIndex = hatStyleIndex.toInt().coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex),
            robeTrimColorIndex = robeTrimColorIndex.toInt().coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex),
            isFemale = isFemale,
            hatColorIndex = hatColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            robeColorIndex = robeColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            wandColorIndex = wandColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            petColorIndex = petColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1
        )

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "wizardName" to wizardName,
        "school" to school,
        "level" to level,
        "xp" to xp,
        "gold" to gold,
        "maxHp" to maxHp,
        "currentHp" to currentHp,
        "maxMana" to maxMana,
        "currentMana" to currentMana,
        "powerPipChance" to powerPipChance,
        "accuracyBonus" to accuracyBonus,
        "wins" to wins,
        "equippedHatId" to equippedHatId,
        "equippedRobeId" to equippedRobeId,
        "equippedWandId" to equippedWandId,
        "equippedPetId" to equippedPetId,
        "equippedPinId" to equippedPinId,
        "equippedCastleId" to equippedCastleId,
        "learnedSpellIds" to learnedSpellIds,
        "deckSpellIds" to deckSpellIds,
        "treasureCards" to treasureCards,
        "completedQuestIds" to completedQuestIds,
        "ownedGearIds" to ownedGearIds,
        "discoveredGearIds" to effectiveDiscoveredGearIds,
        "ownedCastleIds" to ownedCastleIds,
        "ownedFurnitureIds" to ownedFurnitureIds,
        "placedFurnitureIds" to placedFurnitureIds,
        "cosmeticHatId" to cosmeticHatId,
        "cosmeticRobeId" to cosmeticRobeId,
        "cosmeticWandId" to cosmeticWandId,
        "skinToneIndex" to skinToneIndex,
        "hairStyleIndex" to hairStyleIndex,
        "hairColorIndex" to hairColorIndex,
        "hatStyleIndex" to hatStyleIndex,
        "robeTrimColorIndex" to robeTrimColorIndex,
        "hatColorIndex" to hatColorIndex,
        "robeColorIndex" to robeColorIndex,
        "wandColorIndex" to wandColorIndex,
        "petColorIndex" to petColorIndex,
        "isFemale" to isFemale,
        "petAffinities" to petAffinities,
        "petNames" to petNames,
        "hatchedPetTraits" to hatchedPetTraits,
        "reagents" to reagents,
        "unlockedBadgeIds" to unlockedBadgeIds,
        "equippedBadgeId" to equippedBadgeId,
        "dailyBountyDate" to dailyBountyDate,
        "claimedBountyIds" to claimedBountyIds,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PublicWizard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wizardName: String = "",
    val school: String = MagicSchool.FIRE.name,
    val level: Long = 1L,
    val wins: Long = 0L,
    val statusText: String = "",
    val currentZone: String = "Starfall Plaza",
    val lookingForSocial: Boolean = true,
    val featuredTcCount: Long = 0L,
    val posX: Double = 0.0,
    val posZ: Double = 3.8,
    val posYaw: Double = 180.0,
    val walkSpeed: Double = 0.0,
    val equippedHatId: String = "hat_apprentice",
    val equippedRobeId: String = "robe_apprentice",
    val equippedWandId: String = "wand_ember",
    val equippedPetId: String = "pet_imp",
    val cosmeticHatId: String = "",
    val cosmeticRobeId: String = "",
    val cosmeticWandId: String = "",
    val skinToneIndex: Long = 1L,
    val hairStyleIndex: Long = 0L,
    val hairColorIndex: Long = 1L,
    val hatStyleIndex: Long = 0L,
    val robeTrimColorIndex: Long = 0L,
    val hatColorIndex: Long = -1L,
    val robeColorIndex: Long = -1L,
    val wandColorIndex: Long = -1L,
    val petColorIndex: Long = -1L,
    val equippedPetName: String = "",
    @get:PropertyName("isFemale")
    @PropertyName("isFemale")
    val isFemale: Boolean = false,
    val estateOwnerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val magicSchool: MagicSchool get() = MagicSchool.fromRaw(school)

    val visualHatId: String
        get() = cosmeticHatId.ifBlank { equippedHatId }.ifBlank { "hat_apprentice" }

    val visualRobeId: String
        get() = cosmeticRobeId.ifBlank { equippedRobeId }.ifBlank { "robe_apprentice" }

    val visualWandId: String
        get() = cosmeticWandId.ifBlank { equippedWandId }.ifBlank { "wand_ember" }

    val appearance: WizardAppearance
        get() = WizardAppearance(
            skinToneIndex = skinToneIndex.toInt().coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex),
            hairStyleIndex = hairStyleIndex.toInt().coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex),
            hairColorIndex = hairColorIndex.toInt().coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex),
            hatStyleIndex = hatStyleIndex.toInt().coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex),
            robeTrimColorIndex = robeTrimColorIndex.toInt().coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex),
            isFemale = isFemale,
            hatColorIndex = hatColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            robeColorIndex = robeColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            wandColorIndex = wandColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            petColorIndex = petColorIndex.toInt().takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1
        )

    fun isOnlineRecently(
        nowMs: Long = System.currentTimeMillis(),
        maxAgeMs: Long = DEFAULT_ONLINE_MAX_AGE_MS
    ): Boolean {
        if (!lookingForSocial) return false
        if (userId.isBlank() || wizardName.trim().length < 2) return false
        val tsMs = (updatedAt ?: createdAt)?.toDate()?.time ?: return false
        return (nowMs - tsMs) <= maxAgeMs
    }

    companion object {
        const val DEFAULT_ONLINE_MAX_AGE_MS = 75_000L
    }
}

@Keep
@IgnoreExtraProperties
data class CommonsMessage(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val wizardName: String = "",
    val school: String = MagicSchool.FIRE.name,
    val level: Long = 1L,
    val channel: String = "commons",
    val text: String = "",
    val emoteTag: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val magicSchool: MagicSchool get() = MagicSchool.fromRaw(school)
}

@Keep
@IgnoreExtraProperties
data class Friendship(
    @DocumentId val id: String = "",
    val requesterId: String = "",
    val requesterName: String = "",
    val requesterSchool: String = MagicSchool.FIRE.name,
    val recipientId: String = "",
    val recipientName: String = "",
    val recipientSchool: String = MagicSchool.FIRE.name,
    val participantIds: List<String> = emptyList(),
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BazaarOffer(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerSchool: String = MagicSchool.FIRE.name,
    val offeredCardId: String = "",
    val offeredCardName: String = "",
    val offeredCardSchool: String = MagicSchool.FIRE.name,
    val requestedCardId: String = "",
    val goldPrice: Long = 0L,
    val status: String = "active",
    val buyerId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeSession(
    @DocumentId val id: String = "",
    val initiatorId: String = "",
    val initiatorName: String = "",
    val initiatorSchool: String = MagicSchool.FIRE.name,
    val initiatorLevel: Long = 1L,
    val partnerId: String = "",
    val partnerName: String = "",
    val partnerSchool: String = MagicSchool.FIRE.name,
    val partnerLevel: Long = 1L,
    val participantIds: List<String> = emptyList(),
    val initiatorCards: List<String> = emptyList(),
    val partnerCards: List<String> = emptyList(),
    val initiatorGearIds: List<String> = emptyList(),
    val partnerGearIds: List<String> = emptyList(),
    val initiatorGold: Long = 0L,
    val partnerGold: Long = 0L,
    val initiatorAccepted: Boolean = false,
    val partnerAccepted: Boolean = false,
    val appliedByIds: List<String> = emptyList(),
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PetHatchSession(
    @DocumentId val id: String = "",
    val initiatorId: String = "",
    val initiatorName: String = "",
    val initiatorSchool: String = MagicSchool.FIRE.name,
    val initiatorLevel: Long = 1L,
    val initiatorPetId: String = "pet_imp",
    val initiatorAffinity: Long = 100L,
    val partnerId: String = "",
    val partnerName: String = "",
    val partnerSchool: String = MagicSchool.ICE.name,
    val partnerLevel: Long = 1L,
    val partnerPetId: String = "pet_imp",
    val partnerAffinity: Long = 100L,
    val participantIds: List<String> = emptyList(),
    val chosenMayCastSpellId: String = "",
    val chosenWillCastSpellId: String = "",
    val chosenStatModType: String = "DAMAGE",
    val initiatorAccepted: Boolean = false,
    val partnerAccepted: Boolean = false,
    val claimedByIds: List<String> = emptyList(),
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
