package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceProfile
import com.example.data.model.HardwareCatalog
import com.example.data.model.HardwarePreset
import com.example.ui.components.SearchableHardwareDropdown
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateCardBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateCardHeader
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    currentProfile: DeviceProfile?,
    onComplete: (DeviceProfile) -> Unit
) {
    var selectedGpu by remember { mutableStateOf(currentProfile?.gpu ?: HardwareCatalog.gpuList[9]) }
    var selectedCpu by remember { mutableStateOf(currentProfile?.cpu ?: HardwareCatalog.cpuList[5]) }
    var selectedRam by remember { mutableStateOf(currentProfile?.ramGb ?: 16) }
    var selectedStorage by remember { mutableStateOf(currentProfile?.storageType ?: "SSD") }
    var selectedOs by remember { mutableStateOf(currentProfile?.os ?: "Windows 11") }
    var presetName by remember { mutableStateOf(currentProfile?.presetName ?: "Custom") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDarkBackground)
            .padding(20.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                // Logo & Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(NeonEmerald, CyberCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Welcome to GameSense",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = TextWhitePrimary
                        )
                        Text(
                            text = "Set up your PC or Console specs once (< 60s)",
                            fontSize = 13.sp,
                            color = NeonEmerald,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item {
                Text(
                    text = "HARDWARE SPEC DETAILS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMutedSecondary,
                    letterSpacing = 1.2.sp
                )
            }

            // GPU Dropdown
            item {
                SearchableHardwareDropdown(
                    value = selectedGpu,
                    onValueChange = { gpu ->
                        selectedGpu = gpu
                        presetName = "Custom"
                    },
                    label = "Graphics Card (GPU)",
                    options = HardwareCatalog.gpuList,
                    testTag = "onboarding_gpu_input"
                )
            }

            // CPU Dropdown
            item {
                SearchableHardwareDropdown(
                    value = selectedCpu,
                    onValueChange = { cpu ->
                        selectedCpu = cpu
                        presetName = "Custom"
                    },
                    label = "Processor (CPU)",
                    options = HardwareCatalog.cpuList,
                    testTag = "onboarding_cpu_input"
                )

                if (HardwareCatalog.hasIntegratedGraphics(selectedCpu)) {
                    val isIGpuOnly = HardwareCatalog.isIntegratedGpu(selectedGpu)
                    val iGpuName = HardwareCatalog.getIntegratedGpuName(selectedCpu)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isIGpuOnly) Color(0x33FF9800) else Color(0x2200E5FF))
                            .border(1.dp, if (isIGpuOnly) Color(0xFFFF9800) else CyberCyan, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = if (isIGpuOnly) "⚠️ INTEGRATED GRAPHICS ACTIVE" else "💡 INTEGRATED GRAPHICS DETECTED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isIGpuOnly) Color(0xFFFFB74D) else CyberCyan
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isIGpuOnly)
                                    "System relies solely on $iGpuName. FPS estimations will strictly reflect integrated graphics constraints (720p Low)."
                                else
                                    "Processor includes $iGpuName. Stored as spec info — discrete $selectedGpu will be used for game FPS estimations.",
                                fontSize = 11.sp,
                                color = TextWhitePrimary
                            )
                        }
                    }
                }
            }

            // RAM Chip Selector
            item {
                Column {
                    Text(
                        text = "System Memory (RAM)",
                        fontSize = 12.sp,
                        color = TextMutedSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HardwareCatalog.ramOptions.take(4).forEach { ram ->
                            val isSelected = selectedRam == ram
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonEmerald else SlateCardBackground)
                                    .clickable {
                                        selectedRam = ram
                                        presetName = "Custom"
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${ram}GB",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color.Black else TextWhitePrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                // Submit Button
                Button(
                    onClick = {
                        val profile = DeviceProfile(
                            gpu = selectedGpu,
                            cpu = selectedCpu,
                            ramGb = selectedRam,
                            storageType = selectedStorage,
                            os = selectedOs,
                            presetName = presetName,
                            isSetupComplete = true
                        )
                        onComplete(profile)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_finish_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Rig Profile & Launch", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Color.Black)
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
