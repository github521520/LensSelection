package com.mindvision.lensapp.domain.usecase

import com.mindvision.lensapp.domain.model.LensMatch
import com.mindvision.lensapp.domain.model.LensProduct
import javax.inject.Inject
import kotlin.math.abs

/**
 * 智能推荐：根据计算得到的目标焦距/工作距离/传感器规格，对镜头库排序。
 *
 * 评分策略：
 *   1. 焦距匹配度 (60)：1 - |f - target|/target，截断到 [0,1]
 *   2. 靶面匹配度 (25)：镜头对角线 >= 相机对角线 得 25，否则 0
 *   3. 接口匹配度 (10)：接口相同得 10
 *   4. 工作距离匹配度 (5)：target >= minWD 得 5
 */
class RecommendLensesUseCase @Inject constructor() {

    operator fun invoke(
        targetFocalLength: Double?,
        targetWorkingDistance: Double?,
        cameraSensorDiagonal: Double,
        preferredMount: String?,
        allLenses: List<LensProduct>
    ): List<LensMatch> {
        return allLenses.map { lens ->
            val focalScore = if (targetFocalLength != null && lens.focalLengthValue != null) {
                val diff = abs(lens.focalLengthValue - targetFocalLength) / targetFocalLength
                (1.0 - diff).coerceIn(0.0, 1.0)
            } else 0.0

            val sensorOk = lens.sensorDiagonal + 1e-6 >= cameraSensorDiagonal
            val mountOk = preferredMount.isNullOrBlank() || lens.mount == preferredMount
            val wdOk = targetWorkingDistance == null ||
                targetWorkingDistance >= lens.workingDistanceMin

            val score = focalScore * 60.0 +
                (if (sensorOk) 25.0 else 0.0) +
                (if (mountOk) 10.0 else 0.0) +
                (if (wdOk) 5.0 else 0.0)

            LensMatch(
                lens = lens,
                score = score,
                focalMatch = focalScore,
                sensorMatch = sensorOk,
                wdMatch = wdOk
            )
        }.sortedByDescending { it.score }
    }
}
