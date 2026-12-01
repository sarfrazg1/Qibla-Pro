package com.example.domain

import com.example.data.CompassFeedbackMode
import kotlin.math.abs

data class AlignmentEvaluation(
  val isAligned: Boolean,
  val angularDifferenceSigned: Double?,
  val angularDifferenceAbs: Double?,
  val shouldTriggerHaptic: Boolean,
)

/**
 * Deterministic state machine for configurable Qibla alignment tolerance (default ±3°)
 * and one-time haptic trigger control.
 *
 * Rules:
 * - Aligns only when heading, Qibla bearing, and sensor/location reliability are valid.
 * - Triggers haptic vibration once upon entering alignment range.
 * - Does not fire repeatedly while staying inside alignment range.
 * - Resets when leaving alignment range so re-alignment triggers a single pulse again.
 */
class QiblaAlignmentTracker(
  val toleranceDegrees: Double = DEFAULT_ALIGNMENT_TOLERANCE_DEGREES,
) {
  companion object {
    const val DEFAULT_ALIGNMENT_TOLERANCE_DEGREES = 3.0
  }

  private var wasAligned: Boolean = false

  fun evaluate(
    headingDegrees: Double?,
    qiblaBearingDegrees: Double?,
    isHeadingReliable: Boolean,
    isLocationValid: Boolean,
    vibrationEnabled: Boolean,
    feedbackMode: CompassFeedbackMode,
    activeToleranceDegrees: Double = toleranceDegrees,
  ): AlignmentEvaluation {
    if (
      headingDegrees == null ||
      qiblaBearingDegrees == null ||
      !headingDegrees.isFinite() ||
      !qiblaBearingDegrees.isFinite() ||
      !isHeadingReliable ||
      !isLocationValid
    ) {
      wasAligned = false
      return AlignmentEvaluation(
        isAligned = false,
        angularDifferenceSigned = null,
        angularDifferenceAbs = null,
        shouldTriggerHaptic = false,
      )
    }

    val signedDiff = QiblaMath.shortestSignedAngleDiff(headingDegrees, qiblaBearingDegrees)
    val absDiff = abs(signedDiff)
    val safeTolerance = activeToleranceDegrees.coerceIn(0.5, 10.0)
    val nowAligned = absDiff <= safeTolerance

    val hapticAllowed =
      vibrationEnabled && feedbackMode == CompassFeedbackMode.VISUAL_AND_HAPTIC
    val shouldTriggerHaptic = nowAligned && !wasAligned && hapticAllowed

    wasAligned = nowAligned

    return AlignmentEvaluation(
      isAligned = nowAligned,
      angularDifferenceSigned = signedDiff,
      angularDifferenceAbs = absDiff,
      shouldTriggerHaptic = shouldTriggerHaptic,
    )
  }

  fun reset() {
    wasAligned = false
  }
}
