package com.jelajahbatikjambi.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Covers the rule that removes the 3D object from the screen as soon as the
 * motif is no longer detected, while still tolerating a brief tracking blip.
 */
class ArRenderPoseTest {

    private val pose = Pose(
        position = Vector3(0f, 0f, -0.2f),
        rotation = Quaternion.IDENTITY
    )

    @Test
    fun `tracking keeps the pose on screen`() {
        assertSame(pose, poseForRendering(ArState.Tracking(1), pose))
    }

    @Test
    fun `short lost grace keeps the pose so the object does not flicker`() {
        assertSame(pose, poseForRendering(ArState.MarkerLost(1), pose))
    }

    @Test
    fun `searching hides the object even if a stale pose is still held`() {
        assertNull(poseForRendering(ArState.Searching, pose))
    }

    @Test
    fun `candidate hides the object because the motif is not confirmed yet`() {
        assertNull(poseForRendering(ArState.MarkerDetected(1), pose))
    }

    @Test
    fun `error hides the object`() {
        assertNull(poseForRendering(ArState.Error("Deteksi marker gagal"), pose))
    }

    @Test
    fun `initializing hides the object`() {
        assertNull(poseForRendering(ArState.Initializing, pose))
    }

    @Test
    fun `no pose means nothing to render, whatever the state`() {
        assertEquals(null, poseForRendering(ArState.Tracking(1), null))
        assertEquals(null, poseForRendering(ArState.MarkerLost(1), null))
    }
}
