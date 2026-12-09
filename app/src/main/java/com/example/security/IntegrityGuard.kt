package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.example.BuildConfig
import com.example.model.SpellCatalog
import com.example.model.WizardSave
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class IntegrityReport(
    val isTrusted: Boolean,
    val reason: String,
    val apkFingerprint: String
)

object IntegrityGuard {
    private val runtimeSessionNonce: ByteArray = java.security.SecureRandom().let { rng ->
        ByteArray(32).also { rng.nextBytes(it) }
    }

    private val blockedPatcherPackages = listOf(
        "com.dimonvideo.luckypatcher",
        "com.chelpus.lackypatch",
        "com.forpda.lp",
        "ru.sxbu.luckypatcher",
        "com.android.vending.billing.InAppBillingService.LOCK",
        "com.android.vending.billing.InAppBillingService.COIN",
        "com.android.vending.billing.InAppBillingService.LACK",
        "org.lsposed.manager",
        "de.robv.android.xposed.installer",
        "catch_.me_.if_.you_.can_"
    )

    private val suspiciousApkMarkers = listOf(
        "luckypatcher",
        "lackypatch",
        "chelpus",
        "pms_proxy",
        "libfrida",
        "frida-gadget",
        "libsubstrate",
        "lspatch",
        "assets/lp_"
    )

    private val suspiciousMapMarkers = listOf(
        "frida",
        "substrate",
        "xposed",
        "lsposed",
        "edxp",
        "gameguardian",
        "chelpus",
        "luckypatcher"
    )

    private val suspiciousHookClasses = listOf(
        "de.robv.android.xposed.XposedBridge",
        "de.robv.android.xposed.XposedHelpers",
        "com.saurik.substrate.MS",
        "com.chelpus.Common"
    )

    fun verifyEnvironment(context: Context): IntegrityReport {
        val isRobolectric = "robolectric".equals(Build.FINGERPRINT, ignoreCase = true)

        if (context.packageName != BuildConfig.APPLICATION_ID) {
            return IntegrityReport(
                isTrusted = false,
                reason = "Modified package signature detected (${context.packageName}). Install the official release.",
                apkFingerprint = "invalid_pkg"
            )
        }

        val appInfo = context.applicationInfo
        val appClass = appInfo.className
        if (!appClass.isNullOrBlank() && appClass != "android.app.Application" && !appClass.startsWith("com.example.")) {
            return IntegrityReport(
                isTrusted = false,
                reason = "Unauthorized application proxy wrapper detected ($appClass).",
                apkFingerprint = "invalid_app_cls"
            )
        }

        if (!BuildConfig.DEBUG && !isRobolectric) {
            if ((appInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                return IntegrityReport(
                    isTrusted = false,
                    reason = "Repackaged debuggable APK detected.",
                    apkFingerprint = "debuggable_release"
                )
            }
            if (Debug.isDebuggerConnected() || Debug.waitingForDebugger()) {
                return IntegrityReport(
                    isTrusted = false,
                    reason = "Active debugger attachment is not permitted.",
                    apkFingerprint = "debugger_attached"
                )
            }
            if (hasActiveTracerPid()) {
                return IntegrityReport(
                    isTrusted = false,
                    reason = "Process memory tracer detected.",
                    apkFingerprint = "tracer_attached"
                )
            }
        }

        if (!isRobolectric) {
            val installedPatcher = findInstalledPatcherPackage(context.packageManager)
            if (installedPatcher != null) {
                return IntegrityReport(
                    isTrusted = false,
                    reason = "Unsupported patching or hooking tool detected ($installedPatcher).",
                    apkFingerprint = "patcher_pkg"
                )
            }
        }

        val hookClass = findHookClass(context.classLoader)
        if (hookClass != null) {
            return IntegrityReport(
                isTrusted = false,
                reason = "Runtime hooking framework detected ($hookClass).",
                apkFingerprint = "hook_cls"
            )
        }

        if (!isRobolectric && hasSuspiciousMemoryMap()) {
            return IntegrityReport(
                isTrusted = false,
                reason = "Suspicious runtime injection library detected in memory.",
                apkFingerprint = "mem_inject"
            )
        }

        val sourcePath = appInfo.sourceDir
        if (!isRobolectric && !sourcePath.isNullOrBlank()) {
            val apkFile = File(sourcePath)
            if (apkFile.exists()) {
                val (apkOk, detailOrFingerprint) = inspectApkZip(apkFile)
                if (!apkOk) {
                    return IntegrityReport(
                        isTrusted = false,
                        reason = detailOrFingerprint,
                        apkFingerprint = "tampered_apk"
                    )
                }
                return IntegrityReport(
                    isTrusted = true,
                    reason = "OK",
                    apkFingerprint = detailOrFingerprint
                )
            }
        }

        return IntegrityReport(
            isTrusted = true,
            reason = "OK",
            apkFingerprint = sha256Hex(BuildConfig.APPLICATION_ID + ":" + BuildConfig.VERSION_CODE)
        )
    }

    private fun hasActiveTracerPid(): Boolean {
        return try {
            val statusFile = File("/proc/self/status")
            if (!statusFile.canRead()) return false
            var tracer = 0
            statusFile.forEachLine { line ->
                if (line.startsWith("TracerPid:")) {
                    tracer = line.substringAfter(':').trim().toIntOrNull() ?: 0
                }
            }
            tracer > 0
        } catch (_: Exception) {
            false
        }
    }

    private fun findInstalledPatcherPackage(pm: PackageManager): String? {
        for (pkg in blockedPatcherPackages) {
            val installed = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            } catch (_: Exception) {
                false
            }
            if (installed) return pkg
        }
        return null
    }

    private fun findHookClass(loader: ClassLoader?): String? {
        for (cls in suspiciousHookClasses) {
            val present = try {
                Class.forName(cls, false, loader)
                true
            } catch (_: Throwable) {
                false
            }
            if (present) return cls
        }
        return null
    }

    private fun hasSuspiciousMemoryMap(): Boolean {
        return try {
            val mapsFile = File("/proc/self/maps")
            if (!mapsFile.canRead()) return false
            mapsFile.bufferedReader().useLines { lines ->
                lines.any { line ->
                    val lower = line.lowercase()
                    suspiciousMapMarkers.any { marker -> lower.contains(marker) }
                }
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun inspectApkZip(apkFile: File): Pair<Boolean, String> {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            var hasManifest = false
            var hasClassesDex = false
            ZipFile(apkFile).use { zip ->
                val entries = zip.entries()
                val trackedEntries = mutableListOf<String>()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val nameLower = entry.name.lowercase()
                    if (suspiciousApkMarkers.any { marker -> nameLower.contains(marker) }) {
                        return false to "Modified APK payload detected (${entry.name})."
                    }
                    if (entry.name == "AndroidManifest.xml") hasManifest = true
                    if (entry.name == "classes.dex") hasClassesDex = true
                    if (entry.name == "AndroidManifest.xml" ||
                        entry.name == "resources.arsc" ||
                        (entry.name.startsWith("classes") && entry.name.endsWith(".dex"))
                    ) {
                        trackedEntries.add("${entry.name}:${entry.crc}:${entry.size}")
                    }
                }
                trackedEntries.sorted().forEach {
                    digest.update(it.toByteArray(Charsets.UTF_8))
                }
            }
            if (!hasManifest || !hasClassesDex) {
                return false to "Incomplete or malformed application archive."
            }
            val hex = digest.digest().joinToString("") { "%02x".format(it) }
            true to hex
        } catch (e: Exception) {
            false to "Unable to verify application integrity: ${e.message}"
        }
    }

    fun validateSaveIntegrity(save: WizardSave): String? {
        if (save.level !in 1L..100L) return "Wizard level out of valid bounds."
        if (save.gold !in 0L..10_000_000L) return "Wizard gold balance out of valid bounds."
        if (save.xp !in 0L..10_000_000L) return "Wizard experience points out of valid bounds."
        if (save.wins !in 0L..1_000_000L) return "Wizard win record out of valid bounds."

        val validGearIds = SpellCatalog.gearCatalog.map { it.id }.toSet()
        val starterGearIds = setOf("hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp", "pin_none")
        val ownedGear = (save.ownedGearIds + starterGearIds).toSet()

        val equipped = listOf(
            save.equippedHatId,
            save.equippedRobeId,
            save.equippedWandId,
            save.equippedPetId,
            save.equippedPinId.ifBlank { "pin_none" }
        )
        for (gearId in equipped) {
            if (!validGearIds.contains(gearId)) {
                return "Unrecognized equipped item ($gearId)."
            }
            if (save.ownedGearIds.isNotEmpty() && !ownedGear.contains(gearId)) {
                return "Unearned equipped item ($gearId) detected."
            }
        }

        val equippedPin = SpellCatalog.getGear(save.equippedPinId.ifBlank { "pin_none" })
        if (SpellCatalog.isSameSchoolPinRestricted(equippedPin, save.magicSchool)) {
            return "Invalid same-school Mastery Pin equipped."
        }

        val gearItems = equipped.map { SpellCatalog.getGear(it) }
        val maxAllowedHp = (save.magicSchool.baseHp + (save.level - 1L) * 65L + gearItems.sumOf { it.hpBonus } + 80L)
            .coerceIn(100L, 25_000L)
        val maxAllowedMana = (30L + (save.level - 1L) * 10L + gearItems.sumOf { it.manaBonus } + 40L)
            .coerceIn(20L, 2_000L)
        val maxAllowedPp = (5L + (save.level - 1L) * 4L + gearItems.sumOf { it.powerPipBonus } + 10L)
            .coerceIn(0L, 100L)

        if (save.maxHp > maxAllowedHp || save.maxMana > maxAllowedMana || save.powerPipChance > maxAllowedPp) {
            return "Wizard combat stats exceed legitimate level and gear bounds."
        }

        val validSpellIds = SpellCatalog.allSpells.map { it.id }.toSet()
        if (save.deckSpellIds.any { !validSpellIds.contains(it) }) {
            return "Unrecognized spell card in combat deck."
        }
        val grantedByGear = gearItems.flatMap { it.grantedSpellIds }.toSet()
        val allowedDeckSpells = save.learnedSpellIds.toSet() + grantedByGear +
            SpellCatalog.starterLearnedFor(save.magicSchool).toSet()
        val forgedDeckCard = save.deckSpellIds.firstOrNull { !allowedDeckSpells.contains(it) }
        if (forgedDeckCard != null) {
            return "Unauthorized spell card in deck ($forgedDeckCard)."
        }
        return null
    }

    fun computeSaveSeal(save: WizardSave, apkFingerprint: String): String {
        val payload = buildString {
            append(save.userId).append('|')
            append(save.id).append('|')
            append(save.school).append('|')
            append(save.level).append('|')
            append(save.xp).append('|')
            append(save.gold).append('|')
            append(save.wins).append('|')
            append(save.equippedHatId).append('|')
            append(save.equippedRobeId).append('|')
            append(save.equippedWandId).append('|')
            append(save.equippedPetId).append('|')
            append(save.equippedPinId).append('|')
            append(save.ownedGearIds.sorted().joinToString(",")).append('|')
            append(save.learnedSpellIds.sorted().joinToString(",")).append('|')
            append(apkFingerprint)
        }
        val mac = Mac.getInstance("HmacSHA256")
        val keySpec = SecretKeySpec(runtimeSessionNonce, "HmacSHA256")
        mac.init(keySpec)
        return mac.doFinal(payload.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
