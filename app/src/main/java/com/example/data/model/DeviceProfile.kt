package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "device_profiles",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["user_id"])]
)
data class DeviceProfile(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "user_id") val userId: String = "user_guest_001",
    val gpu: String = "NVIDIA GeForce RTX 3060",
    val cpu: String = "AMD Ryzen 5 5600X",
    val ramGb: Int = 16,
    val storageType: String = "SSD",
    val os: String = "Windows 11",
    val presetName: String = "Mid-Range Gaming PC",
    val isSetupComplete: Boolean = true
)

fun DeviceProfile?.hasCompleteSpecs(): Boolean {
    if (this == null) return false
    val cleanCpu = cpu.trim()
    val cleanGpu = gpu.trim()

    val isCpuValid = cleanCpu.isNotBlank() &&
            !cleanCpu.equals("Unknown", ignoreCase = true) &&
            !cleanCpu.equals("Unset", ignoreCase = true) &&
            !cleanCpu.equals("None", ignoreCase = true) &&
            !cleanCpu.equals("N/A", ignoreCase = true) &&
            !cleanCpu.startsWith("Select", ignoreCase = true)

    val isGpuValid = cleanGpu.isNotBlank() &&
            !cleanGpu.equals("Unknown", ignoreCase = true) &&
            !cleanGpu.equals("Unset", ignoreCase = true) &&
            !cleanGpu.equals("None", ignoreCase = true) &&
            !cleanGpu.equals("N/A", ignoreCase = true) &&
            !cleanGpu.startsWith("Select", ignoreCase = true)

    val isRamValid = ramGb > 0

    return isCpuValid && isGpuValid && isRamValid
}

data class HardwarePreset(
    val name: String,
    val gpu: String,
    val cpu: String,
    val ramGb: Int,
    val storageType: String,
    val os: String,
    val description: String
)

object HardwareCatalog {
    val presets = listOf(
        HardwarePreset(
            name = "Budget Gaming PC",
            gpu = "NVIDIA GeForce GTX 1660 Super",
            cpu = "Intel Core i5-10400F",
            ramGb = 8,
            storageType = "SSD",
            os = "Windows 10",
            description = "Entry-level 1080p gaming rig"
        ),
        HardwarePreset(
            name = "Mid-Range Gaming PC",
            gpu = "NVIDIA GeForce RTX 3060",
            cpu = "AMD Ryzen 5 5600X",
            ramGb = 16,
            storageType = "SSD",
            os = "Windows 11",
            description = "Solid 1080p/1440p high settings gaming"
        ),
        HardwarePreset(
            name = "High-End Beast",
            gpu = "NVIDIA GeForce RTX 4080",
            cpu = "AMD Ryzen 7 7800X3D",
            ramGb = 32,
            storageType = "NVMe SSD",
            os = "Windows 11",
            description = "4K ultra ray-tracing enthusiast powerhouse"
        ),
        HardwarePreset(
            name = "Steam Deck / Handheld",
            gpu = "AMD Custom APU (RDNA 2)",
            cpu = "AMD Zen 2 4c/8t",
            ramGb = 16,
            storageType = "NVMe SSD",
            os = "SteamOS / Linux",
            description = "Portable 720p/800p handheld console"
        )
    )

    val gpuList = listOf(
        // NVIDIA RTX 50 Series
        "NVIDIA GeForce RTX 5090",
        "NVIDIA GeForce RTX 5080",
        "NVIDIA GeForce RTX 5070",

        // NVIDIA RTX 40 Series (Desktop & Laptop)
        "NVIDIA GeForce RTX 4090",
        "NVIDIA GeForce RTX 4080 Super",
        "NVIDIA GeForce RTX 4080",
        "NVIDIA GeForce RTX 4070 Ti Super",
        "NVIDIA GeForce RTX 4070 Ti",
        "NVIDIA GeForce RTX 4070 Super",
        "NVIDIA GeForce RTX 4070",
        "NVIDIA GeForce RTX 4060 Ti (16GB)",
        "NVIDIA GeForce RTX 4060 Ti (8GB)",
        "NVIDIA GeForce RTX 4060",
        "NVIDIA GeForce RTX 4090 Laptop",
        "NVIDIA GeForce RTX 4080 Laptop",
        "NVIDIA GeForce RTX 4070 Laptop",
        "NVIDIA GeForce RTX 4060 Laptop",
        "NVIDIA GeForce RTX 4050 Laptop",

        // NVIDIA RTX 30 Series (Desktop & Laptop)
        "NVIDIA GeForce RTX 3090 Ti",
        "NVIDIA GeForce RTX 3090",
        "NVIDIA GeForce RTX 3080 Ti",
        "NVIDIA GeForce RTX 3080 (12GB)",
        "NVIDIA GeForce RTX 3080 (10GB)",
        "NVIDIA GeForce RTX 3070 Ti",
        "NVIDIA GeForce RTX 3070",
        "NVIDIA GeForce RTX 3060 Ti",
        "NVIDIA GeForce RTX 3060 (12GB)",
        "NVIDIA GeForce RTX 3060 (8GB)",
        "NVIDIA GeForce RTX 3050 (8GB)",
        "NVIDIA GeForce RTX 3050 (6GB)",
        "NVIDIA GeForce RTX 3080 Laptop",
        "NVIDIA GeForce RTX 3070 Ti Laptop",
        "NVIDIA GeForce RTX 3070 Laptop",
        "NVIDIA GeForce RTX 3060 Laptop",
        "NVIDIA GeForce RTX 3050 Ti Laptop",
        "NVIDIA GeForce RTX 3050 Laptop",

        // NVIDIA RTX 20 Series
        "NVIDIA GeForce RTX 2080 Ti",
        "NVIDIA GeForce RTX 2080 Super",
        "NVIDIA GeForce RTX 2080",
        "NVIDIA GeForce RTX 2070 Super",
        "NVIDIA GeForce RTX 2070",
        "NVIDIA GeForce RTX 2060 Super",
        "NVIDIA GeForce RTX 2060 (6GB)",
        "NVIDIA GeForce RTX 2080 Laptop",
        "NVIDIA GeForce RTX 2070 Laptop",
        "NVIDIA GeForce RTX 2060 Laptop",

        // NVIDIA GTX 16 & 10 Series
        "NVIDIA GeForce GTX 1660 Ti",
        "NVIDIA GeForce GTX 1660 Super",
        "NVIDIA GeForce GTX 1660",
        "NVIDIA GeForce GTX 1650 Super",
        "NVIDIA GeForce GTX 1650",
        "NVIDIA GeForce GTX 1650 Ti Laptop",
        "NVIDIA GeForce GTX 1080 Ti",
        "NVIDIA GeForce GTX 1080",
        "NVIDIA GeForce GTX 1070 Ti",
        "NVIDIA GeForce GTX 1070",
        "NVIDIA GeForce GTX 1060 (6GB)",
        "NVIDIA GeForce GTX 1060 (3GB)",
        "NVIDIA GeForce GTX 1050 Ti",
        "NVIDIA GeForce GTX 1050",
        "NVIDIA GeForce GTX 980 Ti",
        "NVIDIA GeForce GTX 980",
        "NVIDIA GeForce GTX 970",
        "NVIDIA GeForce GTX 960",

        // AMD Radeon RX 7000 Series
        "AMD Radeon RX 7900 XTX",
        "AMD Radeon RX 7900 XT",
        "AMD Radeon RX 7900 GRE",
        "AMD Radeon RX 7800 XT",
        "AMD Radeon RX 7700 XT",
        "AMD Radeon RX 7600 XT",
        "AMD Radeon RX 7600",
        "AMD Radeon RX 7900M Laptop",
        "AMD Radeon RX 7600M XT Laptop",

        // AMD Radeon RX 6000 Series
        "AMD Radeon RX 6950 XT",
        "AMD Radeon RX 6900 XT",
        "AMD Radeon RX 6800 XT",
        "AMD Radeon RX 6800",
        "AMD Radeon RX 6750 XT",
        "AMD Radeon RX 6700 XT",
        "AMD Radeon RX 6650 XT",
        "AMD Radeon RX 6600 XT",
        "AMD Radeon RX 6600",
        "AMD Radeon RX 6500 XT",
        "AMD Radeon RX 6400",
        "AMD Radeon RX 6800M Laptop",
        "AMD Radeon RX 6700M Laptop",
        "AMD Radeon RX 6600M Laptop",

        // AMD Radeon RX 5000 & Legacy RX 500/400 Series
        "AMD Radeon RX 5700 XT",
        "AMD Radeon RX 5700",
        "AMD Radeon RX 5600 XT",
        "AMD Radeon RX 5500 XT",
        "AMD Radeon RX 590",
        "AMD Radeon RX 580 (8GB)",
        "AMD Radeon RX 580 (4GB)",
        "AMD Radeon RX 570 (8GB)",
        "AMD Radeon RX 570 (4GB)",
        "AMD Radeon RX 480 (8GB)",
        "AMD Radeon RX 470",

        // Intel Arc Series
        "Intel Arc B580",
        "Intel Arc A770 (16GB)",
        "Intel Arc A770 (8GB)",
        "Intel Arc A750",
        "Intel Arc A580",
        "Intel Arc A380",
        "Intel Arc A370M Laptop",

        // Integrated & Handheld APUs
        "Integrated Graphics Only (No dGPU)",
        "AMD Custom APU (Steam Deck)",
        "AMD Ryzen Z1 Extreme (Handheld)",
        "AMD Radeon 890M iGPU",
        "AMD Radeon 780M iGPU",
        "AMD Radeon 680M iGPU",
        "Intel Arc Graphics (Core Ultra)",
        "Intel Iris Xe Graphics",
        "Intel UHD Graphics 770",

        // Apple Silicon GPUs
        "Apple M4 Max GPU",
        "Apple M4 Pro GPU",
        "Apple M3 Max GPU",
        "Apple M3 Pro GPU",
        "Apple M3 GPU",
        "Apple M2 Max GPU",
        "Apple M2 Pro GPU",
        "Apple M2 GPU",
        "Apple M1 Pro GPU",
        "Apple M1 GPU"
    )

    val cpuList = listOf(
        // AMD Ryzen 9000 Series
        "AMD Ryzen 9 9950X",
        "AMD Ryzen 9 9900X",
        "AMD Ryzen 7 9800X3D",
        "AMD Ryzen 7 9700X",
        "AMD Ryzen 5 9600X",

        // AMD Ryzen 8000 Series (APUs with Radeon iGPUs)
        "AMD Ryzen 7 8700G (Radeon 780M iGPU)",
        "AMD Ryzen 5 8600G (Radeon 760M iGPU)",
        "AMD Ryzen 5 8500G (Radeon 740M iGPU)",
        "AMD Ryzen 7 8700F",
        "AMD Ryzen 5 8400F",

        // AMD Ryzen 7000 Series (Desktop & Mobile)
        "AMD Ryzen 9 7950X3D",
        "AMD Ryzen 9 7950X",
        "AMD Ryzen 9 7900X3D",
        "AMD Ryzen 9 7900X",
        "AMD Ryzen 9 7900",
        "AMD Ryzen 7 7800X3D",
        "AMD Ryzen 7 7700X",
        "AMD Ryzen 7 7700",
        "AMD Ryzen 5 7600X",
        "AMD Ryzen 5 7600",
        "AMD Ryzen 5 7500F",
        "AMD Ryzen 9 7945HX Laptop",
        "AMD Ryzen 7 7840HS Laptop",
        "AMD Ryzen 7 7840U Laptop",
        "AMD Ryzen 5 7640HS Laptop",

        // AMD Ryzen 5000 Series (Desktop & Mobile)
        "AMD Ryzen 9 5950X",
        "AMD Ryzen 9 5900X",
        "AMD Ryzen 7 5800X3D",
        "AMD Ryzen 7 5700X3D",
        "AMD Ryzen 7 5800X",
        "AMD Ryzen 7 5700X",
        "AMD Ryzen 7 5700G (Radeon Vega 8 iGPU)",
        "AMD Ryzen 5 5600X",
        "AMD Ryzen 5 5600",
        "AMD Ryzen 5 5600G (Radeon Vega 7 iGPU)",
        "AMD Ryzen 5 5500",
        "AMD Ryzen 3 5300G (iGPU)",
        "AMD Ryzen 7 5800H Laptop",
        "AMD Ryzen 5 5600H Laptop",
        "AMD Ryzen 7 4800H Laptop",
        "AMD Ryzen 5 4600H Laptop",

        // AMD Ryzen 3000 Series
        "AMD Ryzen 9 3950X",
        "AMD Ryzen 9 3900X",
        "AMD Ryzen 7 3800X",
        "AMD Ryzen 7 3700X",
        "AMD Ryzen 5 3600X",
        "AMD Ryzen 5 3600",
        "AMD Ryzen 5 3500X",
        "AMD Ryzen 5 3400G (Radeon RX Vega 11 iGPU)",
        "AMD Ryzen 3 3300X",
        "AMD Ryzen 3 3200G (Radeon Vega 8 iGPU)",
        "AMD Ryzen 3 3100",

        // AMD Ryzen 2000 & 1000 Series (Older Generations)
        "AMD Ryzen 7 2700X",
        "AMD Ryzen 7 2700",
        "AMD Ryzen 5 2600X",
        "AMD Ryzen 5 2600",
        "AMD Ryzen 5 2400G (Radeon RX Vega 11 iGPU)",
        "AMD Ryzen 3 2300X",
        "AMD Ryzen 3 2200G (Radeon Vega 8 iGPU)",
        "AMD Ryzen 7 1800X",
        "AMD Ryzen 7 1700X",
        "AMD Ryzen 7 1700",
        "AMD Ryzen 5 1600X",
        "AMD Ryzen 5 1600",
        "AMD Ryzen 5 1500X",
        "AMD Ryzen 5 1400",
        "AMD Ryzen 3 1300X",
        "AMD Ryzen 3 1200",

        // Legacy AMD FX & Athlon
        "AMD FX-8350 Eight-Core",
        "AMD FX-8320 Eight-Core",
        "AMD FX-6300 Six-Core",
        "AMD FX-4300 Quad-Core",
        "AMD Athlon 3000G (Vega 3 iGPU)",
        "AMD Athlon 200GE (Vega 3 iGPU)",

        // Intel Core Ultra Series (Arrow Lake & Meteor Lake)
        "Intel Core Ultra 9 285K",
        "Intel Core Ultra 7 265K",
        "Intel Core Ultra 5 245K",
        "Intel Core Ultra 9 185H Laptop",
        "Intel Core Ultra 7 155H Laptop",
        "Intel Core Ultra 5 125H Laptop",

        // Intel 14th Gen Core Series
        "Intel Core i9-14900KS",
        "Intel Core i9-14900K",
        "Intel Core i9-14900F",
        "Intel Core i7-14700K",
        "Intel Core i7-14700F",
        "Intel Core i5-14600K",
        "Intel Core i5-14500",
        "Intel Core i5-14400F",
        "Intel Core i3-14100F",
        "Intel Core i9-14900HX Laptop",
        "Intel Core i7-14700HX Laptop",

        // Intel 13th Gen Core Series
        "Intel Core i9-13900KS",
        "Intel Core i9-13900K",
        "Intel Core i9-13900F",
        "Intel Core i7-13700K",
        "Intel Core i7-13700F",
        "Intel Core i5-13600K",
        "Intel Core i5-13500",
        "Intel Core i5-13400F",
        "Intel Core i3-13100F",
        "Intel Core i9-13900HX Laptop",
        "Intel Core i7-13700H Laptop",
        "Intel Core i5-13500H Laptop",

        // Intel 12th Gen Core Series
        "Intel Core i9-12900KS",
        "Intel Core i9-12900K",
        "Intel Core i7-12700K",
        "Intel Core i7-12700F",
        "Intel Core i5-12600K",
        "Intel Core i5-12500",
        "Intel Core i5-12400F",
        "Intel Core i3-12100F",
        "Intel Core i7-12700H Laptop",
        "Intel Core i5-12500H Laptop",

        // Intel 11th Gen Core Series
        "Intel Core i9-11900K",
        "Intel Core i7-11700K",
        "Intel Core i5-11600K",
        "Intel Core i5-11400F",
        "Intel Core i3-11100",
        "Intel Core i7-11800H Laptop",
        "Intel Core i5-11300H Laptop",

        // Intel 10th Gen Core Series
        "Intel Core i9-10900K",
        "Intel Core i7-10700K",
        "Intel Core i5-10600K",
        "Intel Core i5-10400F",
        "Intel Core i3-10100F",
        "Intel Core i7-10750H Laptop",
        "Intel Core i5-10300H Laptop",

        // Intel 9th Gen Core Series
        "Intel Core i9-9900K",
        "Intel Core i7-9700K",
        "Intel Core i5-9600K",
        "Intel Core i5-9400F",
        "Intel Core i3-9100F",
        "Intel Core i7-9750H Laptop",

        // Intel 8th Gen Core Series
        "Intel Core i7-8700K",
        "Intel Core i7-8700",
        "Intel Core i5-8600K",
        "Intel Core i5-8400",
        "Intel Core i3-8100",
        "Intel Core i7-8750H Laptop",

        // Intel 7th Gen Core Series
        "Intel Core i7-7700K",
        "Intel Core i7-7700",
        "Intel Core i5-7600K",
        "Intel Core i5-7500",
        "Intel Core i3-7100",
        "Intel Core i7-7700HQ Laptop",

        // Intel 6th Gen Core Series
        "Intel Core i7-6700K",
        "Intel Core i7-6700",
        "Intel Core i5-6600K",
        "Intel Core i5-6500",
        "Intel Core i5-6400",
        "Intel Core i3-6100",

        // Intel 5th & 4th Gen Core Series (Haswell / Broadwell - 4th Gen)
        "Intel Core i7-5775C",
        "Intel Core i7-4790K",
        "Intel Core i7-4790",
        "Intel Core i7-4770K",
        "Intel Core i5-4690K",
        "Intel Core i5-4690",
        "Intel Core i5-4590",
        "Intel Core i5-4460",
        "Intel Core i3-4160",
        "Intel Core i3-4130",
        "Intel Core i7-4720HQ Laptop",

        // Intel 3rd Gen Core Series (Ivy Bridge)
        "Intel Core i7-3770K",
        "Intel Core i7-3770",
        "Intel Core i5-3570K",
        "Intel Core i5-3570",
        "Intel Core i5-3470",
        "Intel Core i3-3220",

        // Handheld, ARM & Apple Silicon CPUs
        "AMD Zen 2 4c/8t (Steam Deck)",
        "AMD Ryzen Z1 Extreme (Handheld)",
        "AMD Ryzen Z1 (Handheld)",
        "Snapdragon X Elite X1E-78-100",
        "Snapdragon X Plus X1P-64-100",
        "Apple M4 Max",
        "Apple M4 Pro",
        "Apple M4",
        "Apple M3 Max",
        "Apple M3 Pro",
        "Apple M3",
        "Apple M2 Max",
        "Apple M2 Pro",
        "Apple M2",
        "Apple M1 Max",
        "Apple M1 Pro",
        "Apple M1"
    )

    fun hasIntegratedGraphics(cpuName: String): Boolean {
        val lower = cpuName.lowercase()
        if (lower.isBlank()) return false

        // Intel CPUs
        if (lower.contains("intel") || lower.contains("core i") || lower.contains("ultra")) {
            // F-suffix desktop CPUs have no iGPU (e.g. 12400f, 13700f, 14900f, 10400f, 9400f)
            val isFSeries = lower.contains("f") && (lower.contains("i3-") || lower.contains("i5-") || lower.contains("i7-") || lower.contains("i9-"))
            if (isFSeries && (lower.endsWith("f") || lower.contains("f ") || lower.contains("f-") || lower.contains("kf"))) {
                return false
            }
            return true
        }

        // AMD CPUs
        if (lower.contains("ryzen") || lower.contains("amd") || lower.contains("athlon")) {
            // G-series desktop APUs (5700G, 5600G, 8700G, 3400G, 2200G, Athlon 3000G)
            if (lower.contains("8700g") || lower.contains("8600g") || lower.contains("8500g") ||
                lower.contains("5700g") || lower.contains("5600g") || lower.contains("5300g") ||
                lower.contains("4700g") || lower.contains("3400g") || lower.contains("3200g") ||
                lower.contains("2400g") || lower.contains("2200g") || lower.contains("athlon") || lower.contains("3000g")) {
                return true
            }

            // Ryzen 7000 / 9000 series desktop processors all include basic RDNA 2 iGPU
            if (lower.contains("9950x") || lower.contains("9900x") || lower.contains("9800x3d") || lower.contains("9700x") || lower.contains("9600x") ||
                lower.contains("7950x") || lower.contains("7900x") || lower.contains("7800x3d") || lower.contains("7700x") || lower.contains("7600x") ||
                lower.contains("7700") || lower.contains("7600")) {
                return true
            }

            // Mobile / Laptop / Handheld AMD APUs
            if (lower.contains("laptop") || lower.contains("z1") || lower.contains("steam deck") || lower.contains("7840") || lower.contains("8840") || lower.contains("6800h") || lower.contains("5800h") || lower.contains("4800h")) {
                return true
            }

            return false
        }

        // Apple Silicon & Snapdragon
        if (lower.contains("apple") || lower.contains("m1") || lower.contains("m2") || lower.contains("m3") || lower.contains("m4") || lower.contains("snapdragon")) {
            return true
        }

        return false
    }

    fun getIntegratedGpuName(cpuName: String): String {
        val lower = cpuName.lowercase()
        return when {
            lower.contains("m4") || lower.contains("m3") || lower.contains("m2") || lower.contains("m1") -> "Apple Silicon iGPU"
            lower.contains("snapdragon") -> "Adreno iGPU"
            lower.contains("8700g") || lower.contains("8600g") || lower.contains("7840") || lower.contains("z1 extreme") -> "AMD Radeon 780M iGPU"
            lower.contains("8500g") || lower.contains("7640") -> "AMD Radeon 740M/760M iGPU"
            lower.contains("6800") || lower.contains("6600") -> "AMD Radeon 680M iGPU"
            lower.contains("5700g") || lower.contains("5600g") || lower.contains("4700g") -> "AMD Radeon Vega 7/8 iGPU"
            lower.contains("3400g") || lower.contains("2400g") -> "AMD Radeon RX Vega 11 iGPU"
            lower.contains("3200g") || lower.contains("2200g") -> "AMD Radeon Vega 8 iGPU"
            lower.contains("athlon") || lower.contains("3000g") || lower.contains("200ge") -> "AMD Radeon Vega 3 iGPU"
            lower.contains("steam deck") -> "AMD Custom RDNA 2 APU iGPU"
            lower.contains("ryzen") && (lower.contains("7000") || lower.contains("9000") || lower.contains("7950") || lower.contains("7800") || lower.contains("9800") || lower.contains("9700") || lower.contains("9600") || lower.contains("7700") || lower.contains("7600")) -> "AMD Radeon iGPU (RDNA 2)"
            lower.contains("ultra") -> "Intel Arc Graphics iGPU"
            lower.contains("11th") || lower.contains("12th") || lower.contains("13th") || lower.contains("14th") || lower.contains("11800") || lower.contains("12700") || lower.contains("13700") || lower.contains("14700") || lower.contains("12400") || lower.contains("13400") || lower.contains("14400") || lower.contains("iris") -> "Intel Iris Xe / UHD 770 iGPU"
            lower.contains("10th") || lower.contains("9th") || lower.contains("8th") || lower.contains("10900") || lower.contains("10700") || lower.contains("10400") || lower.contains("9900") || lower.contains("9700") || lower.contains("8700") || lower.contains("8400") -> "Intel UHD Graphics 630 iGPU"
            lower.contains("7th") || lower.contains("7700") || lower.contains("7500") -> "Intel HD Graphics 630 iGPU"
            lower.contains("6th") || lower.contains("6700") || lower.contains("6500") -> "Intel HD Graphics 530 iGPU"
            lower.contains("5th") || lower.contains("5775") -> "Intel Iris Pro Graphics 6200"
            lower.contains("4th") || lower.contains("4790") || lower.contains("4770") || lower.contains("4690") || lower.contains("4590") || lower.contains("4460") || lower.contains("4160") || lower.contains("4130") -> "Intel HD Graphics 4600 iGPU"
            lower.contains("3rd") || lower.contains("3770") || lower.contains("3570") || lower.contains("3470") || lower.contains("3220") -> "Intel HD Graphics 4000/2500 iGPU"
            else -> "Integrated Processor Graphics"
        }
    }

    fun isIntegratedGpu(gpuName: String): Boolean {
        val lower = gpuName.lowercase()
        return lower.isBlank() ||
                lower.contains("integrated") ||
                lower.contains("no dgpu") ||
                lower.contains("no dedicated") ||
                lower.contains("uhd") ||
                lower.contains("iris xe") ||
                lower.contains("hd graphics") ||
                lower.contains("vega 8") ||
                lower.contains("vega 7") ||
                lower.contains("780m") ||
                lower.contains("680m") ||
                lower.contains("890m")
    }

    val ramOptions = listOf(8, 12, 16, 24, 32, 48, 64)

    val storageTypes = listOf("NVMe SSD", "SATA SSD", "HDD")

    val osList = listOf("Windows 11", "Windows 10", "SteamOS / Linux", "macOS")
}
