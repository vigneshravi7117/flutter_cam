# APMEX camera lifecycle patch

This is the published `camera_android` **0.10.13** package from
Flutter (BSD license retained in LICENSE). Runtime Dart code and the upstream
Android build configuration are unchanged. The app uses this copy through a git
dependency override in its pubspec.yaml.

The Android change is confined to Camera.java, ImageSaver.java and
OnceResult.java:

- Serialize still-photo/autofocus work and camera closure on the Camera monitor,
  including adopting a newly opened device (`onCameraOpened`) and a newly
  configured session (`onConfigured`). A device that opens after `close()` is
  released instead of adopted.
- Ignore callbacks from closed capture sessions and handle native closed-device
  exceptions while restoring autofocus.
- Fail a pending photo once on close/disconnection/error with code
  `cameraClosed` (Dart reserves `captureCancelled` for the app's own
  cancellation). Failing deletes the photo's temp file and returns the capture
  state to preview, so the next picture is not refused as active and a
  precapture timeout cannot take a photo nobody receives.
- Copy the JPEG and close its Image under the same monitor, so closure cannot
  invalidate the buffer; write the file after releasing it, so `close()` and
  other main-thread calls never wait on disk I/O. The image takes ownership of
  its own result and file; a frame with no pending photo is discarded.

Additional regression tests live alongside the retained upstream Android tests.
App-level capture cancellation, timeout, late-file cleanup, lifecycle and error
message rules are tested in the app's `test/coin_capture_camera_session_test.dart`.
`test/camera_android_override_test.dart` fails when `camera` or this copy's
version moves, so a dependency bump forces a deliberate re-check of the override.

Remove this override when a published upstream camera implementation provides
equivalent lifecycle guarantees and passes these tests plus physical-device
capture/background/reopen testing, including the affected Vivo device.

Upstream source: https://github.com/flutter/packages/tree/camera_android-v0.10.13/packages/camera/camera_android

## Validation

Run the app's focused Flutter capture tests with `fvm flutter test`, and the
native tests from the app's `android/` folder with:

```
gradlew :camera_android:testDebugUnitTest --tests io.flutter.plugins.camera.CameraTest --tests io.flutter.plugins.camera.OnceResultTest --tests io.flutter.plugins.camera.ImageSaverTests
```

The overlap regression holds autofocus open while another thread closes the
camera, and checks that close waits. Other tests cover a closed native session,
old-session callbacks, cancellation versus late success, image result
ownership, writing the photo outside the monitor, discarding frames with no
pending photo, leaving the capture sequence after a failure, and releasing a
device that opens after close. A release APK build and physical-device testing are also required;
passing mocked unit tests alone does not establish hardware compatibility.
