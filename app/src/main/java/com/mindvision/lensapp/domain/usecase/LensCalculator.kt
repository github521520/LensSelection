package com.mindvision.lensapp.domain.usecase

/**
 * 镜头光学计算器。
 *
 * 公式：
 *   f   = WD × S / FOV   求焦距
 *   WD  = f × FOV / S    求工作距离
 *   FOV = WD × S / f     求视野
 *   M   = S / FOV        求光学放大倍率
 *
 * 单位：长度均为 mm。
 */
object LensCalculator {

    fun calcFocalLength(
        workingDistanceMm: Double,
        fieldOfViewMm: Double,
        sensorSizeMm: Double
    ): Double {
        require(workingDistanceMm > 0) { "工作距离必须大于 0" }
        require(fieldOfViewMm > 0) { "视野必须大于 0" }
        require(sensorSizeMm > 0) { "传感器尺寸必须大于 0" }
        return workingDistanceMm * sensorSizeMm / fieldOfViewMm
    }

    fun calcWorkingDistance(
        focalLengthMm: Double,
        fieldOfViewMm: Double,
        sensorSizeMm: Double
    ): Double {
        require(focalLengthMm > 0) { "焦距必须大于 0" }
        require(fieldOfViewMm > 0) { "视野必须大于 0" }
        require(sensorSizeMm > 0) { "传感器尺寸必须大于 0" }
        return focalLengthMm * fieldOfViewMm / sensorSizeMm
    }

    fun calcFieldOfView(
        focalLengthMm: Double,
        workingDistanceMm: Double,
        sensorSizeMm: Double
    ): Double {
        require(focalLengthMm > 0) { "焦距必须大于 0" }
        require(workingDistanceMm > 0) { "工作距离必须大于 0" }
        require(sensorSizeMm > 0) { "传感器尺寸必须大于 0" }
        return workingDistanceMm * sensorSizeMm / focalLengthMm
    }

    fun calcMagnification(sensorSizeMm: Double, fieldOfViewMm: Double): Double {
        require(fieldOfViewMm > 0) { "视野必须大于 0" }
        return sensorSizeMm / fieldOfViewMm
    }

    fun calcPixelPrecision(fieldOfViewMm: Double, pixelCount: Int): Double {
        require(pixelCount > 0) { "像素数必须大于 0" }
        return fieldOfViewMm / pixelCount
    }
}
