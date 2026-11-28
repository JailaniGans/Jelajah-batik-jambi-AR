package com.jelajahbatikjambi.ar

/**
 * The pose the 3D overlay is allowed to use, derived from the live tracking
 * state and [ArController.pose].
 *
 * The overlay is visible only while the motif is confirmed ([ArState.Tracking])
 * or inside the short lost grace period ([ArState.MarkerLost]) that keeps it
 * from flickering on a one-frame tracking blip. Once the marker is really
 * lost — [ArState.Searching] — or the pipeline errors out, the pose becomes
 * null even if [ArController] still holds a stale last pose. [RenderLifecycle]
 * then removes the model from the scene, so it disappears from the screen.
 *
 * Kept as a pure function so the "hide when no longer detected" rule can be
 * unit tested without an Android runtime.
 */
fun poseForRendering(state: ArState, pose: Pose?): Pose? =
    pose?.takeIf { state is ArState.Tracking || state is ArState.MarkerLost }
