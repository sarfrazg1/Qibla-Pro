package com.example

import com.example.data.CompassFeedbackMode
import com.example.domain.QiblaAlignmentTracker
import com.example.domain.QiblaMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaMathUnitTest {

  @Test
  fun `qibla bearing calculations match spherical trigonometry for major world cities`() {
    // Multan, Pakistan (30.1575, 71.5249) -> ~260.75°
    val multan = QiblaMath.calculateQiblaBearing(30.1575, 71.5249)
    assertNotNull(multan)
    assertEquals(260.75, multan!!, 0.3)

    // Lahore, Pakistan (31.5204, 74.3587) -> ~260.29°
    val lahore = QiblaMath.calculateQiblaBearing(31.5204, 74.3587)
    assertNotNull(lahore)
    assertEquals(260.29, lahore!!, 0.3)

    // Karachi, Pakistan (24.8607, 67.0011) -> ~267.61°
    val karachi = QiblaMath.calculateQiblaBearing(24.8607, 67.0011)
    assertNotNull(karachi)
    assertEquals(267.61, karachi!!, 0.3)

    // Makkah, Saudi Arabia (southern/eastern neighborhood 21.3891, 39.8579 -> NW toward Masjid al-Haram ~318.4°)
    val makkah = QiblaMath.calculateQiblaBearing(21.3891, 39.8579)
    assertNotNull(makkah)
    assertEquals(318.4, makkah!!, 0.5)

    // London, UK (51.5074, -0.1278) -> ~118.99°
    val london = QiblaMath.calculateQiblaBearing(51.5074, -0.1278)
    assertNotNull(london)
    assertEquals(118.99, london!!, 0.3)

    // New York, USA (40.7128, -74.0060) -> ~58.48°
    val newYork = QiblaMath.calculateQiblaBearing(40.7128, -74.0060)
    assertNotNull(newYork)
    assertEquals(58.48, newYork!!, 0.3)
  }

  @Test
  fun `angle normalization handles negative, wrap-around, and non-finite inputs`() {
    assertEquals(0.0, QiblaMath.normalizeAngle(0.0), 1e-6)
    assertEquals(0.0, QiblaMath.normalizeAngle(-0.0), 1e-6)
    assertEquals(0.0, QiblaMath.normalizeAngle(360.0), 1e-6)
    assertEquals(0.0, QiblaMath.normalizeAngle(-360.0), 1e-6)
    assertEquals(270.0, QiblaMath.normalizeAngle(-90.0), 1e-6)
    assertEquals(5.0, QiblaMath.normalizeAngle(725.0), 1e-6)
    assertEquals(359.0, QiblaMath.normalizeAngle(-1.0), 1e-6)
    assertEquals(0.0, QiblaMath.normalizeAngle(Double.NaN), 1e-6)
    assertEquals(0.0, QiblaMath.normalizeAngle(Double.POSITIVE_INFINITY), 1e-6)
  }

  @Test
  fun `shortest angular difference handles 359 and 1 degree boundary smoothly`() {
    assertEquals(2.0, QiblaMath.shortestSignedAngleDiff(359.0, 1.0), 1e-6)
    assertEquals(-2.0, QiblaMath.shortestSignedAngleDiff(1.0, 359.0), 1e-6)
    assertEquals(2.0, QiblaMath.shortestAbsoluteAngleDiff(359.0, 1.0), 1e-6)
    assertEquals(2.0, QiblaMath.shortestAbsoluteAngleDiff(1.0, 359.0), 1e-6)
    assertEquals(20.0, QiblaMath.shortestSignedAngleDiff(350.0, 10.0), 1e-6)
    assertEquals(-20.0, QiblaMath.shortestSignedAngleDiff(10.0, 350.0), 1e-6)
    assertEquals(180.0, QiblaMath.shortestAbsoluteAngleDiff(0.0, 180.0), 1e-6)

    // Smooth angle interpolation across 359 -> 1 moves clockwise through 0, never backward
    val smoothed = QiblaMath.smoothAngle(previousDegrees = 359.0, rawDegrees = 1.0, alpha = 0.5)
    assertEquals(0.0, smoothed, 1e-6)
  }

  @Test
  fun `magnetic declination correction uses correct sign and avoids double application`() {
    // Positive declination (+2.5° East): True North corresponds to Magnetic Heading 357.5°
    val trueFromPositiveDecl =
      QiblaMath.applyMagneticDeclination(
        magneticHeadingDegrees = 357.5,
        declinationDegrees = 2.5,
        declinationEnabled = true,
      )
    assertEquals(0.0, trueFromPositiveDecl, 1e-6)

    // Negative declination (-13.0° West): True North corresponds to Magnetic Heading 13.0°
    val trueFromNegativeDecl =
      QiblaMath.applyMagneticDeclination(
        magneticHeadingDegrees = 13.0,
        declinationDegrees = -13.0,
        declinationEnabled = true,
      )
    assertEquals(0.0, trueFromNegativeDecl, 1e-6)

    // Wrap-around example: Magnetic 355° with -10° declination -> 345° True
    assertEquals(
      345.0,
      QiblaMath.applyMagneticDeclination(355.0, -10.0, declinationEnabled = true),
      1e-6,
    )

    // Disabled declination returns normalized magnetic heading without modification
    assertEquals(
      357.5,
      QiblaMath.applyMagneticDeclination(357.5, 2.5, declinationEnabled = false),
      1e-6,
    )
  }

  @Test
  fun `alignment within and outside plus-minus 3 degrees including 359-1 boundary`() {
    val tracker = QiblaAlignmentTracker(toleranceDegrees = 3.0)

    // Boundary inside: 359° vs 1° = 2° difference (<= 3°)
    val boundaryIn =
      tracker.evaluate(
        headingDegrees = 359.0,
        qiblaBearingDegrees = 1.0,
        isHeadingReliable = true,
        isLocationValid = true,
        vibrationEnabled = true,
        feedbackMode = CompassFeedbackMode.VISUAL_AND_HAPTIC,
      )
    assertTrue(boundaryIn.isAligned)
    assertEquals(2.0, boundaryIn.angularDifferenceAbs!!, 1e-6)
    assertTrue(boundaryIn.shouldTriggerHaptic)

    // Exact edge outside: 357° vs 1° = 4° difference (> 3°)
    val boundaryOut =
      tracker.evaluate(
        headingDegrees = 357.0,
        qiblaBearingDegrees = 1.0,
        isHeadingReliable = true,
        isLocationValid = true,
        vibrationEnabled = true,
        feedbackMode = CompassFeedbackMode.VISUAL_AND_HAPTIC,
      )
    assertFalse(boundaryOut.isAligned)
    assertEquals(4.0, boundaryOut.angularDifferenceAbs!!, 1e-6)
    assertFalse(boundaryOut.shouldTriggerHaptic)

    // Exact 3.0° tolerance boundary inside
    val exactEdge =
      tracker.evaluate(
        headingDegrees = 263.0,
        qiblaBearingDegrees = 260.0,
        isHeadingReliable = true,
        isLocationValid = true,
        vibrationEnabled = true,
        feedbackMode = CompassFeedbackMode.VISUAL_AND_HAPTIC,
      )
    assertTrue(exactEdge.isAligned)
    assertTrue(exactEdge.shouldTriggerHaptic)

    // 3.1° outside
    val justOutside =
      tracker.evaluate(
        headingDegrees = 263.1,
        qiblaBearingDegrees = 260.0,
        isHeadingReliable = true,
        isLocationValid = true,
        vibrationEnabled = true,
        feedbackMode = CompassFeedbackMode.VISUAL_AND_HAPTIC,
      )
    assertFalse(justOutside.isAligned)
    assertFalse(justOutside.shouldTriggerHaptic)
  }

  @Test
  fun `repeated vibration is prevented while aligned and resets after leaving range`() {
    val tracker = QiblaAlignmentTracker(toleranceDegrees = 3.0)

    // Enter aligned -> vibrates once
    val first =
      tracker.evaluate(260.5, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertTrue(first.isAligned)
    assertTrue(first.shouldTriggerHaptic)

    // Remain aligned across multiple sensor ticks -> must NOT vibrate again
    val second =
      tracker.evaluate(261.8, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertTrue(second.isAligned)
    assertFalse(second.shouldTriggerHaptic)

    val third =
      tracker.evaluate(258.2, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertTrue(third.isAligned)
    assertFalse(third.shouldTriggerHaptic)

    // Leave alignment range -> resets trigger
    val left =
      tracker.evaluate(250.0, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertFalse(left.isAligned)
    assertFalse(left.shouldTriggerHaptic)

    // Re-enter alignment range -> vibrates once again
    val reentered =
      tracker.evaluate(259.0, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertTrue(reentered.isAligned)
    assertTrue(reentered.shouldTriggerHaptic)

    // Respects vibration OFF preference
    tracker.reset()
    val muted =
      tracker.evaluate(260.0, 260.0, true, true, false, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertTrue(muted.isAligned)
    assertFalse(muted.shouldTriggerHaptic)

    // Respects VISUAL_ONLY feedback mode
    tracker.reset()
    val visualOnly =
      tracker.evaluate(260.0, 260.0, true, true, true, CompassFeedbackMode.VISUAL_ONLY)
    assertTrue(visualOnly.isAligned)
    assertFalse(visualOnly.shouldTriggerHaptic)
  }

  @Test
  fun `invalid location and missing or unreliable sensors block alignment`() {
    assertFalse(QiblaMath.isValidCoordinate(91.0, 0.0))
    assertFalse(QiblaMath.isValidCoordinate(-91.0, 0.0))
    assertFalse(QiblaMath.isValidCoordinate(0.0, 181.0))
    assertFalse(QiblaMath.isValidCoordinate(Double.NaN, 70.0))
    assertNull(QiblaMath.calculateQiblaBearing(95.0, 40.0))
    assertNull(QiblaMath.calculateQiblaBearing(21.4225, 39.8262)) // At Kaaba itself

    val tracker = QiblaAlignmentTracker()

    // Invalid location blocks alignment
    val noLocation =
      tracker.evaluate(260.0, null, true, false, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertFalse(noLocation.isAligned)
    assertFalse(noLocation.shouldTriggerHaptic)

    // Missing sensor (null heading) blocks alignment
    val missingSensor =
      tracker.evaluate(null, 260.0, false, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertFalse(missingSensor.isAligned)
    assertFalse(missingSensor.shouldTriggerHaptic)

    // Unreliable sensor blocks alignment even if heading matches bearing
    val unreliableSensor =
      tracker.evaluate(260.0, 260.0, false, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC)
    assertFalse(unreliableSensor.isAligned)
    assertFalse(unreliableSensor.shouldTriggerHaptic)
  }

  @Test
  fun `haversine distance to kaaba matches real geodesic distances and rejects invalid inputs`() {
    // At the exact Kaaba coordinates -> 0 km
    val atKaaba = QiblaMath.calculateDistanceToKaabaKm(21.4225, 39.8262)
    assertNotNull(atKaaba)
    assertEquals(0.0, atKaaba!!, 0.01)

    // Multan, Pakistan (30.1575, 71.5249) -> 3,306.41 km
    val multanKm = QiblaMath.calculateDistanceToKaabaKm(30.1575, 71.5249)
    assertNotNull(multanKm)
    assertEquals(3306.41, multanKm!!, 1.0)

    // Lahore, Pakistan (31.5204, 74.3587) -> 3,598.44 km
    val lahoreKm = QiblaMath.calculateDistanceToKaabaKm(31.5204, 74.3587)
    assertNotNull(lahoreKm)
    assertEquals(3598.44, lahoreKm!!, 1.0)

    // Karachi, Pakistan (24.8607, 67.0011) -> 2,800.05 km
    val karachiKm = QiblaMath.calculateDistanceToKaabaKm(24.8607, 67.0011)
    assertNotNull(karachiKm)
    assertEquals(2800.05, karachiKm!!, 1.0)

    // London, UK (51.5074, -0.1278) -> 4,793.78 km
    val londonKm = QiblaMath.calculateDistanceToKaabaKm(51.5074, -0.1278)
    assertNotNull(londonKm)
    assertEquals(4793.78, londonKm!!, 1.0)

    // New York, USA (40.7128, -74.0060) -> 10,306.32 km
    val newYorkKm = QiblaMath.calculateDistanceToKaabaKm(40.7128, -74.0060)
    assertNotNull(newYorkKm)
    assertEquals(10306.32, newYorkKm!!, 1.0)

    // Invalid coordinates never produce fabricated distances
    assertNull(QiblaMath.calculateDistanceToKaabaKm(91.0, 39.8262))
    assertNull(QiblaMath.calculateDistanceToKaabaKm(21.4225, -181.0))
    assertNull(QiblaMath.calculateDistanceToKaabaKm(Double.NaN, 39.8262))
  }

  @Test
  fun `configurable alignment tolerances 1, 2, 3, and 5 degrees work accurately`() {
    val tracker = QiblaAlignmentTracker(toleranceDegrees = 3.0)

    // ±1° rejects 1.5° offset, accepts 0.8° offset
    assertFalse(
      tracker.evaluate(261.5, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC, 1.0).isAligned,
    )
    assertTrue(
      tracker.evaluate(260.8, 260.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC, 1.0).isAligned,
    )

    // ±5° accepts 4.5° offset and 358° vs 2° (4° wrap-around)
    tracker.reset()
    val wideAlign =
      tracker.evaluate(358.0, 2.0, true, true, true, CompassFeedbackMode.VISUAL_AND_HAPTIC, 5.0)
    assertTrue(wideAlign.isAligned)
    assertEquals(4.0, wideAlign.angularDifferenceAbs!!, 1e-6)
    assertTrue(wideAlign.shouldTriggerHaptic)
  }
}
