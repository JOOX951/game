package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "known_errors")
data class KnownError(
    @PrimaryKey val id: String,
    val errorSignature: String,
    val keywords: String, // space-separated terms for offline matching
    val summary: String,
    val explanation: String,
    val fixSteps: String, // newline-separated steps
    val sourceLinks: String, // pipe separated: title|url
    val matchCount: Int = 1
)

object DefaultKnownErrors {
    val catalog = listOf(
        KnownError(
            id = "err_vcruntime",
            errorSignature = "VCRUNTIME140.dll or MSVCP140.dll Missing",
            keywords = "vcruntime140 msvcp140 dll missing visual c++ redistributable MSVCP140.dll VCRUNTIME140.dll",
            summary = "Required Microsoft Visual C++ runtime library is missing or corrupted.",
            explanation = "The game relies on C++ code components compiled with Microsoft Visual Studio. When Windows is missing the matching Redistributable package, the game crashes immediately upon launch.",
            fixSteps = "1. Download the 'Visual C++ Redistributable Runtimes All-in-One' package from Microsoft or TechPowerUp.\n2. Run 'install_all.bat' as Administrator to update x86 and x64 libraries.\n3. Restart your PC and relaunch the game.",
            sourceLinks = "Microsoft Visual C++ Download|https://learn.microsoft.com/en-us/cpp/windows/latest-supported-vc-redist||Reddit C++ Fix Guide|https://www.reddit.com/r/pcgaming/comments/dll_missing_fix"
        ),
        KnownError(
            id = "err_dxgi_hung",
            errorSignature = "DXGI_ERROR_DEVICE_HUNG / DXGI_ERROR_DEVICE_REMOVED",
            keywords = "dxgi_error_device_hung dxgi_error_device_removed directx driver crash gpu hung unhandled exception d3d11 d3d12",
            summary = "Graphics card driver crashed or reset during DirectX 11/12 rendering.",
            explanation = "Your GPU stopped responding to DirectX instructions. This usually happens due to outdated GPU drivers, unstable GPU overclocks, high memory clock speeds, or corrupted Shader Caches.",
            fixSteps = "1. Perform a clean GPU driver reinstall using Display Driver Uninstaller (DDU) in Windows Safe Mode.\n2. Install the latest WHQL driver for your NVIDIA/AMD card.\n3. Disable GPU/VRAM overclocks in MSI Afterburner.\n4. Clear Shader Cache in NVIDIA Control Panel or AMD Software.",
            sourceLinks = "NVIDIA Driver Support|https://www.nvidia.com/download||AMD Driver Support|https://www.amd.com/support||Reddit DXGI Crash Thread|https://www.reddit.com/r/pcgaming/comments/dxgi_hung_fix"
        ),
        KnownError(
            id = "err_eac_30005",
            errorSignature = "EasyAntiCheat Error 30005 (CreateFile Failed)",
            keywords = "easyanticheat eac 30005 createfile failed sys service anti-cheat permission driver",
            summary = "EasyAntiCheat service driver file locked or obstructed by Windows Security.",
            explanation = "The EasyAntiCheat driver (`EasyAntiCheat.sys`) could not be loaded because another program (often antivirus or RGB software like Asus Armoury Crate) locked the driver file.",
            fixSteps = "1. Navigate to the game folder -> `EasyAntiCheat` directory.\n2. Delete `EasyAntiCheat.sys` inside Program Files (x86)/EasyAntiCheat.\n3. Open Steam/Epic Games Launcher, right click the game -> Verify Integrity of Game Files.\n4. Relaunch the game as Administrator.",
            sourceLinks = "EasyAntiCheat Official Support|https://www.easy.ac/en-us/support/||Steam Guide EAC 30005|https://steamcommunity.com/app/eac_fix"
        ),
        KnownError(
            id = "err_out_of_memory",
            errorSignature = "Out of Video Memory / VRAM Allocation Failed",
            keywords = "out of memory vram allocation failed texture memory insufficient vram pagefile DirectX12 crash",
            summary = "The game tried to allocate more VRAM or system Virtual Memory than available.",
            explanation = "Modern high-fidelity games (like UE5 titles) require generous VRAM and system Pagefile allocation. When textures exceed VRAM, the engine crashes if the Windows Virtual Memory Pagefile is too small or disabled.",
            fixSteps = "1. Lower In-Game Texture Quality from Ultra to High or Medium.\n2. Enable DLSS / FSR Frame Generation or Ray Tracing setting reductions.\n3. Open Windows System -> Advanced System Settings -> Performance -> Virtual Memory -> Enable 'Automatically manage paging file size for all drives'.",
            sourceLinks = "Windows Pagefile Optimization Guide|https://support.microsoft.com/en-us/windows||Reddit VRAM Overflow Fix|https://www.reddit.com/r/pcgaming/vram_paging_fix"
        ),
        KnownError(
            id = "err_ue4_crash",
            errorSignature = "Unreal Engine UE4 / UE5 Fatal Error Crash",
            keywords = "ue4 ue5 fatal error unreal engine crash lowlevelfatalerror line 258 rendering thread exception",
            summary = "Unreal Engine encountered an unhandled pipeline or shader compile error.",
            explanation = "Commonly triggered when DirectX 12 shader caching fails on Intel 13th/14th Gen CPUs or when GPU clock speeds trigger instanced rendering timeouts.",
            fixSteps = "1. Add `-dx11` or `-d3d11` to the Game Launch Options in Steam or Epic Games Store.\n2. Delete local Shader Cache located in `%LOCALAPPDATA%\\<GameName>\\Saved\\Config`.\n3. On Intel 13th/14th Gen CPUs, lower PL1/PL2 power limits or SVID behavior in BIOS to Intel Baseline.",
            sourceLinks = "Steam Launch Options Guide|https://help.steampowered.com/en/faqs/view/7D01-B23E-D007-160B||Unreal Engine Crash Support|https://forums.unrealengine.com"
        ),
        KnownError(
            id = "err_d3d_device_lost",
            errorSignature = "D3D Device Lost / Render Thread Exception",
            keywords = "d3d device lost render thread exception direct3d device reset lost connection graphics",
            summary = "Graphics device lost connection to the game process.",
            explanation = "The display adapter stopped operating or was physically re-set by Windows TDR (Timeout Detection and Recovery) after a heavy GPU render spike.",
            fixSteps = "1. Open Windows Registry Editor (`regedit`).\n2. Go to `HKEY_LOCAL_MACHINE\\SYSTEM\\CurrentControlSet\\Control\\GraphicsDrivers`.\n3. Create a DWORD (32-bit) named `TdrDelay` and set value to `8` (decimal).\n4. Restart Windows.",
            sourceLinks = "Microsoft TDR Documentation|https://learn.microsoft.com/en-us/windows-hardware/drivers/display/tdr-changes-in-windows-8"
        ),
        KnownError(
            id = "err_secure_boot",
            errorSignature = "VAN9001 / Secure Boot & TPM 2.0 Required (Valorant / EAC)",
            keywords = "van9001 tpm 2.0 secure boot valorant vanguard anti cheat bios uefi enabled",
            summary = "Kernel anti-cheat requires Secure Boot and TPM 2.0 enabled in BIOS.",
            explanation = "Games like Valorant (Vanguard Anti-Cheat) require Windows 11 hardware security features (TPM 2.0 and UEFI Secure Boot) to prevent ring-0 cheat injection.",
            fixSteps = "1. Restart PC and press F2 / DEL to enter motherboard BIOS setup.\n2. Set Boot Mode to UEFI (Disable CS0 / Legacy Boot).\n3. Enable TPM 2.0 (fTPM for AMD, PTT for Intel).\n4. Enable Secure Boot and set Mode to Standard.\n5. Save and Exit.",
            sourceLinks = "Riot Games VAN9001 Guide|https://support-valorant.riotgames.com/hc/en-us/articles/10038169588883"
        )
    )
}
