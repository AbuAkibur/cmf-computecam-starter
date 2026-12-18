package com.cmf.computecam.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build

data class LensInfo(
    val logicalId: String,
    val physicalId: String?,
    val facing: Int,
    val focalLengthMm: Float,
    val supportsRaw: Boolean,
    val hardwareLevel: Int,
    val label: String
)

object LensInventory {
    fun discover(context: Context): List<LensInfo> {
        val manager = context.getSystemService(CameraManager::class.java)
        val results = mutableListOf<LensInfo>()

        for (id in manager.cameraIdList) {
            val chars = manager.getCameraCharacteristics(id)
            val facing = chars.get(CameraCharacteristics.LENS_FACING) ?: continue
            val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: IntArray(0)
            val supportsRaw = caps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)
            val hwLevel = chars.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)
                ?: CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY
            val focal = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                ?.firstOrNull() ?: 0f

            val physicalIds: Set<String> = if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                caps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA)
            ) {
                chars.physicalCameraIds
            } else {
                emptySet()
            }

            if (physicalIds.isEmpty()) {
                results += LensInfo(
                    logicalId = id,
                    physicalId = null,
                    facing = facing,
                    focalLengthMm = focal,
                    supportsRaw = supportsRaw,
                    hardwareLevel = hwLevel,
                    label = "${facingName(facing)} #$id (${focal}mm)"
                )
            } else {
                for (phys in physicalIds) {
                    val pChars = runCatching { manager.getCameraCharacteristics(phys) }.getOrNull()
                    val pFocal = pChars?.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                        ?.firstOrNull() ?: focal
                    val pCaps = pChars?.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: IntArray(0)
                    val pRaw = pCaps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)
                    results += LensInfo(
                        logicalId = id,
                        physicalId = phys,
                        facing = facing,
                        focalLengthMm = pFocal,
                        supportsRaw = pRaw,
                        hardwareLevel = hwLevel,
                        label = "${facingName(facing)} $id->$phys (${pFocal}mm)"
                    )
                }
            }
        }
        return results
    }

    private fun facingName(facing: Int) = when (facing) {
        CameraCharacteristics.LENS_FACING_FRONT -> "Front"
        CameraCharacteristics.LENS_FACING_BACK -> "Rear"
        else -> "Ext"
    }
}
