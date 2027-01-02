package dev.busung.s25uroot

import android.content.Context
import android.system.Os
import java.io.File
import java.security.MessageDigest
import org.json.JSONArray

internal data class DfStageOptions(val disableModules: Boolean, val wipeModules: Boolean, val protectImages: Boolean)

/** Closed DirtyFrag payloads, with profiles bound to eligible SM-X130 devices at runtime. */
internal object DfCatalog {
    const val SOURCE = "bundled-df"
    val route = ExploitRoutePolicy(attempts = 1, p0OffsetCache = false, prefersShellTransport = false)

    /**
     * diabl0w's KernelSU fork build, shipped as an asset and hash-pinned like
     * every other daemon this app stages. Size and hash must match
     * catalog.json and the file under assets/df/.
     */
    const val DF_KSUD_ASSET = "asset://df/ksud"
    const val DF_KSUD_SIZE = 6028336L
    const val DF_KSUD_SHA256 = "13c8ffddbd52b4c8f75a84773d5c534186b49883b575fffb3830bfd651ef4e6f"
    /**
     * SM-X130-only daemon: diabl0w ksud rebuilt in CI with the device-built
     * android16-6.12 kernelsu.ko embedded (see
     * .github/workflows/build-x130-kernel-ko.yml). The publish step of that
     * workflow rewrites SIZE/SHA-256 below from the built artifact.
     */
    const val DF_X130_KSUD_ASSET = "asset://df/ksud-x130"
    const val DF_X130_KSUD_SIZE = 4097680L
    const val DF_X130_KSUD_SHA256 = "55ec5fc59e7d6be0a86f2bf2376bb5b7be237e775f74d5cfc08785ca532c159c"

    /**
     * SM-X130 per-flavour device daemons: each flavour's ksud rebuilt in CI
     * (.github/workflows/build-x130-flavor-kernels.yml) with a kernelsu.ko
     * built for android16-6.12 embedded. Receipts in
     * artifacts/sm-x130/flavors/<flavour>/. UNVERIFIED per flavour until a
     * working `su` is observed on the device.
     */
    const val DF_X130_BAKASU_KSUD_ASSET = "asset://df/ksud-bakasu-x130"
    const val DF_X130_BAKASU_KSUD_SIZE = 4951960L
    const val DF_X130_BAKASU_KSUD_SHA256 = "4a1079c6a7a0c22c34097886e32bc4384469cfa13435cc2b9ea155a79f3b177a"
    const val DF_X130_KSUNEXT_KSUD_ASSET = "asset://df/ksud-ksunext-x130"
    const val DF_X130_KSUNEXT_KSUD_SIZE = 4781240L
    const val DF_X130_KSUNEXT_KSUD_SHA256 = "f8beef96eab872e5049a9fe56a501136f82fe8f12c8a607391ffcb573474b0a0"
    const val DF_X130_KOWSU_KSUD_ASSET = "asset://df/ksud-kowsu-x130"
    const val DF_X130_KOWSU_KSUD_SIZE = 4344736L
    const val DF_X130_KOWSU_KSUD_SHA256 = "20375faf8c12d13c19e144a8a7e3232a5eb0eb226bae6672f65b48bb8463b3ee"

    /**
     * The DirtyFrag native library ships inside this APK (built from the
     * vendored sources, see the dirtyfrag/ directory), not as an asset, so
     * the catalog marks it rather than pinning it. Presence and readability
     * are checked at runtime; the build itself is the integrity guarantee.
     */
    const val DF_NATIVE_URL = "native://libexp.so"
    const val DF_LIB_NAME = "libexp.so"

    /**
     * Pre-load wipe request, read by the kernel module before late-load.
     *
     * DirtyFrag has no pre-daemon root (no helper socket, su only exists
     * after the daemon is up), so the app cannot wipe itself: staging writes
     * this flag next to the staged daemon while the wipe setting is on, and
     * the module — already root in kernel context — clears module state
     * before running late-load, then removes the flag. Skipped while a
     * backend is already live (reboot first). Same manual-off semantics as
     * the M3Q toggle: while the setting is on, every run arms it again.
     */
    const val WIPE_FLAG_NAME = "df-wipe-requested"

    /**
     * Opt-out of pre-load image protection, read by the kernel module.
     *
     * Protection defaults on with no grant needed (the module sets the flags
     * itself in kernel context), so opting out is the state that must be
     * recorded: staging removes this flag when the setting is on and writes
     * it when off. Same manual semantics as the wipe flag.
     */
    const val NO_RO_FLAG_NAME = "df-noro"

    /**
     * Pre-load module-disable request, read by the kernel module.
     *
     * Mirrors the M3Q toggle (an empty `disable` file per module dir, which
     * is what managers themselves honor) but enforced pre-load in kernel
     * context, so it needs no grant. Same arming as the wipe flag.
     */
    const val DISABLE_FLAG_NAME = "df-disable-modules"

    /**
     * One profile per firmware and backend, each staging that backend's own daemon into
     * the native handoff, so manager pairing stays honest per flavour.
     * on purpose: pointing other flavours at one binary would be the
     * flavour mix-up the profile model exists to prevent. The vendored diabl0w
     * ksud is currently unused: the proven-good fallback if a flavour's own
     * daemon ever fails against a new kernel.
     */
    fun parse(bytes: ByteArray): List<TargetProfile> {
        val manifest = SupportManifest.parse(bytes)
        val expectedIds = DfPort.firmwares.keys.flatMap { firmwareId ->
            KernelSuFlavor.entries.map { "df-$firmwareId-${it.id}" }
        }.toSet()
        require(
            manifest.ignored.isEmpty() && manifest.targets.size == expectedIds.size &&
                manifest.targets.map { it.profileId }.toSet() == expectedIds,
        ) { "The DirtyFrag bundle must contain every registered firmware/backend exactly once" }
        return manifest.targets.map { profile ->
            val firmware = requireNotNull(DfPort.firmwares.entries.singleOrNull { it.value == profile.firmware }) {
                "Unrecognized bundled DirtyFrag firmware"
            }
            require(profile.profileId == "df-${firmware.key}-${profile.flavor.id}")
            require(profile.models == setOf(firmware.value.model))
            require(profile.kernelVersions == setOf(firmware.value.kernelRelease))
            require(profile.kernelSu.url == "asset://azhl/${profile.flavor.id}/ksud")
            require(profile.exploit.url == DF_NATIVE_URL)
            require(profile.kernelSu.sha256 != null && profile.kernelSu.size > 0)
            require(profile.kernelSuVersion == azhlReleaseVersion(profile.flavor))
            require(profile.routePolicy == route && !profile.requiresFreshP0Session)
            profile.copy(sourceId = SOURCE, sourceLabel = "${firmware.key.uppercase()} bundled payloads")
        }
    }

    /** The original in-process DirtyFrag route. */
    fun isDirtyFragPayload(profile: TargetProfile): Boolean =
        profile.exploit.url == DF_NATIVE_URL

    /** The exact-profile shell-domain CVE route, sharing RMGU's backend bridge. */
    fun isCve99491Payload(profile: TargetProfile): Boolean =
        profile.exploit.url == Cve99491Catalog.EXPLOIT_ASSET

    /** Whether this profile uses the bundled DFRoot bridge and staged daemon. */
    fun isDfPayload(profile: TargetProfile): Boolean =
        isDirtyFragPayload(profile) || isCve99491Payload(profile)

    /** Regional builds share verified payload bytes, while recording their own exact identity. */
    fun forDevice(bytes: ByteArray, snapshot: DeviceSnapshot): List<TargetProfile> {
        val bundled = parse(bytes)
        val firmware = DfPort.firmwareFor(snapshot) ?: return bundled
        if (firmware == DfPort.fold7Firmware) {
            // Only the diabl0w daemon already has an Android 15 / 6.6 driver.
            // Do not offer the other backends' Android 16-only builds here.
            val template = bundled.single {
                it.firmware == DfPort.firmwares.getValue("bzig") && it.flavor == KernelSuFlavor.Default
            }
            val identity = JSONArray(listOf(firmware.model, firmware.device, firmware.incremental,
                firmware.kernelRelease, firmware.sdk, firmware.abi, firmware.pageSize)).toString()
            val identityHash = MessageDigest.getInstance("SHA-256")
                .digest(identity.toByteArray(Charsets.UTF_8)).toHex()
            return listOf(template.copy(
                profileId = "df-fold7-$identityHash-kernelsu",
                displayName = "${firmware.model} / ${firmware.incremental} / DirtyFrag / KernelSU (experimental)",
                models = setOf(firmware.model),
                kernelVersions = setOf(firmware.kernelRelease),
                kernelSu = RemoteArtifact(DF_KSUD_ASSET, DF_KSUD_SIZE, sha256 = DF_KSUD_SHA256),
                kernelSuVersion = null,
                firmware = firmware,
                sourceLabel = "Fold7 experimental DirtyFrag",
            ))
        }
        if (firmware == DfPort.x130Firmware) {
            // Root My Galaxy Lite (RGML): SM-X130 BYL2 (gta11wifi). One
            // DirtyFrag profile per KernelSU flavour, but ONLY for flavours
            // whose daemon embeds a kernelsu.ko BUILT FOR THIS DEVICE
            // (DDK android16-6.12, see artifacts/sm-x130). A flavour daemon
            // built for another kernel (the bundled AZHL ones) hard-freezes
            // this tablet seconds after the exploit succeeds - owner-proven
            // with both the stock module and the BakaSU daemon in 1.3.0.
            // Gated flavours stay selectable in settings; resolving one
            // fails with an explicit reason instead of running a foreign
            // module or silently substituting KernelSU. Per-flavour device
            // builds land via build-x130-flavor-kernels.yml (artifacts in
            // artifacts/sm-x130/flavors/); wiring one is adding its pin here.
            val deviceKsuds: Map<KernelSuFlavor, RemoteArtifact> = mapOf(
                KernelSuFlavor.Default to RemoteArtifact(
                    DF_X130_KSUD_ASSET, DF_X130_KSUD_SIZE, sha256 = DF_X130_KSUD_SHA256,
                ),
                KernelSuFlavor.KernelSuNext to RemoteArtifact(
                    DF_X130_KSUNEXT_KSUD_ASSET, DF_X130_KSUNEXT_KSUD_SIZE,
                    sha256 = DF_X130_KSUNEXT_KSUD_SHA256,
                ),
                KernelSuFlavor.ReSukiSU to RemoteArtifact(
                    DF_X130_BAKASU_KSUD_ASSET, DF_X130_BAKASU_KSUD_SIZE,
                    sha256 = DF_X130_BAKASU_KSUD_SHA256,
                ),
                KernelSuFlavor.KowSu to RemoteArtifact(
                    DF_X130_KOWSU_KSUD_ASSET, DF_X130_KOWSU_KSUD_SIZE,
                    sha256 = DF_X130_KOWSU_KSUD_SHA256,
                ),
            )
            val identity = JSONArray(listOf(firmware.model, firmware.device, firmware.incremental,
                firmware.kernelRelease, firmware.sdk, firmware.abi, firmware.pageSize)).toString()
            val identityHash = MessageDigest.getInstance("SHA-256")
                .digest(identity.toByteArray(Charsets.UTF_8)).toHex()
            val templates = bundled.filter { it.firmware == DfPort.firmwares.getValue("bzig") }
            return templates.filter { it.flavor in deviceKsuds }.map { template ->
                template.copy(
                    profileId = "df-x130-$identityHash-${template.flavor.id}",
                    displayName = "${firmware.model} / ${firmware.incremental} / DirtyFrag / ${template.flavor.label} (experimental, unverified)",
                    models = setOf(firmware.model),
                    kernelVersions = setOf(firmware.kernelRelease),
                    kernelSu = deviceKsuds.getValue(template.flavor),
                    kernelSuVersion = null,
                    firmware = firmware,
                    sourceLabel = "SM-X130 experimental DirtyFrag (Lite)",
                )
            }
        }
        val expanded = if (bundled.any { it.firmware == firmware }) {
            bundled
        } else {
            val identity = JSONArray(listOf(firmware.model, firmware.device, firmware.incremental,
                firmware.kernelRelease, firmware.sdk, firmware.abi, firmware.pageSize)).toString()
            val identityHash = MessageDigest.getInstance("SHA-256")
                .digest(identity.toByteArray(Charsets.UTF_8)).toHex()
            val templates = bundled.filter { it.firmware == DfPort.firmwares.getValue("bzig") }
            bundled + templates.map { profile ->
                profile.copy(
                    profileId = "df-lite-$identityHash-${profile.flavor.id}",
                    displayName = "${firmware.model} / ${firmware.incremental} / DirtyFrag / ${profile.flavor.label}",
                    models = setOf(firmware.model),
                    kernelVersions = setOf(firmware.kernelRelease),
                    firmware = firmware,
                    sourceLabel = "Bundled payloads",
                )
            }
        }
        return expanded.flatMap { profile ->
            val firmware = profile.firmware ?: return@flatMap listOf(profile)
            val runtime = Cve99491Catalog.forKernel(firmware.kernelRelease) ?: return@flatMap listOf(profile)
            val shown = firmware.incremental.ifBlank { runtime.build }
            val cve = profile.copy(
                profileId = profile.profileId.replaceFirst(Regex("^df-"), "cve-"),
                displayName = profile.displayName.replace(Regex("(?i)dirtyfrag"), "CVE-2026-99491 ($shown)"),
                routePolicy = Cve99491Catalog.route,
                exploit = Cve99491Catalog.exploitArtifact,
            )
            // DirtyFrag's page-cache patch fails on both tested prebuilts
            // (December One UI 9.0 and One UI 9.5 Beta 3). CVE is the default.
            // DirtyFrag stays selectable. A kernel with no CVE profile is unchanged.
            listOf(cve, profile)
        }
    }

    fun load(context: Context, snapshot: DeviceSnapshot = DeviceSnapshot.current()): List<TargetProfile> =
        context.assets.open("df/catalog.json").use { forDevice(it.readBytes(), snapshot) }

    /** Recheck current firmware and the entire APK-owned profile before writing the staged daemon. */
    fun requireCurrent(bytes: ByteArray, snapshot: DeviceSnapshot, profile: TargetProfile): TargetProfile =
        requireNotNull(forDevice(bytes, snapshot).singleOrNull { it == profile && it.matches(snapshot) }) {
            "The selected payload is not the current bundled profile for this device. Select a bundled backend."
        }

    fun stage(context: Context, profile: TargetProfile,
        options: DfStageOptions = DfStageOptions(AppPreferences.disableKsuModules(context),
            AppPreferences.wipeModuleState(context), AppPreferences.partitionReadOnlyMode(context)),
        onProgress: (String) -> Unit): VerifiedPayloads {
        val snapshot = DeviceSnapshot.current()
        context.assets.open("df/catalog.json").use {
            requireCurrent(it.readBytes(), snapshot, profile)
        }
        // Claim before touching the shared native handoff. A UI/boot race must not replace the
        // daemon or its flags underneath a different process's exploit.
        val method = if (isCve99491Payload(profile)) "CVE-2026-99491" else "DirtyFrag"
        DfBootAttempt.claim(context, method)
        onProgress("$method target ${snapshot.model} / ${snapshot.incremental}; kernel ${snapshot.kernelRelease}")
        val dest = File(context.createDeviceProtectedStorageContext().getFilesDir().getParentFile(), "ksud")
        val directory = requireNotNull(dest.parentFile)
        check(directory.isDirectory || directory.mkdirs())
        val daemonArtifact = profile.kernelSu
        val target = dest
        val temporary = File.createTempFile("stage-", ".tmp", directory)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            var size = 0L
            context.assets.open(daemonArtifact.url.removePrefix("asset://")).use { source ->
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        size += count
                        require(size <= daemonArtifact.size) { "Bundled payload exceeds its declared size" }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                    output.fd.sync()
                }
            }
            require(size == daemonArtifact.size && digest.digest().toHex() == daemonArtifact.sha256) {
                "Bundled payload checksum or size mismatch"
            }
            Os.chmod(temporary.absolutePath, 0b111101101)
            Os.rename(temporary.absolutePath, target.absolutePath)
            require(target.canExecute()) { "Staged backend is not executable" }
            onProgress("Verified $method: ksud")
        } finally {
            temporary.delete()
        }
        val library = if (isCve99491Payload(profile)) {
            Cve99491Catalog.stage(context, profile, onProgress)
        } else {
            File(context.applicationInfo.nativeLibraryDir, DF_LIB_NAME).also {
                require(it.isFile && it.canRead()) { "DirtyFrag native library missing from this build" }
            }
        }
        if (options.wipeModules) {
            File(target.parentFile, WIPE_FLAG_NAME).writeText("1\n")
            onProgress("$method wipe armed before loading (turn the reset switch off again after)")
        } else {
            File(target.parentFile, WIPE_FLAG_NAME).delete()
        }
        if (options.protectImages) {
            File(target.parentFile, NO_RO_FLAG_NAME).delete()
            onProgress("Image protection armed pre-load (no grant needed)")
        } else if (!File(target.parentFile, NO_RO_FLAG_NAME).isFile) {
            File(target.parentFile, NO_RO_FLAG_NAME).writeText("1\n")
        }
        if (options.disableModules) {
            File(target.parentFile, DISABLE_FLAG_NAME).writeText("1\n")
            onProgress("Module disable armed before loading")
        } else {
            File(target.parentFile, DISABLE_FLAG_NAME).delete()
        }
        return VerifiedPayloads(profile, library, target, PayloadOrigin.Bundled)
    }
}
