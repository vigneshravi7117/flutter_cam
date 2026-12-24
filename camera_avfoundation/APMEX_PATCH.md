# APMEX close-up (macro) patch

This is the published `camera_avfoundation` **0.9.23+2** package from Flutter
(BSD license retained in LICENSE). The app uses this copy through a git
dependency override in its pubspec.yaml. The unmodified upstream copy is its own
commit, so `git log -p` on this directory shows the patch on its own.

## Why

Upstream lists each physical lens separately (wide, telephoto, ultra-wide), and
the app takes the first back camera: the main wide lens. On recent iPhones,
Pro models in particular, that lens cannot focus closer than roughly 15-20 cm,
so a coin photographed up close stays a blurry blob. The Camera app avoids this
by using the multi-lens (virtual) camera, which switches to the ultra-wide lens
on its own for close subjects (macro). Upstream does not list virtual cameras:
https://github.com/flutter/flutter/issues/193230 (open), and
https://github.com/flutter/packages/pull/12911 (closed unmerged).

## What changed

Only `CameraPlugin.swift` and `DefaultCamera.swift`, marked `APMEX:`.

- `availableCameras()` lists the back triple or dual-wide virtual camera first
  (lens type `wide`), followed by the usual physical lenses. It does so only
  when that camera's ultra-wide lens can autofocus. A fixed-focus ultra-wide
  (non-Pro dual-wide iPhones before the 16) has no macro to switch to, and
  those phones' main lens already focuses closer, so they are unchanged.
- Zoom is reported and set relative to the main lens. On a virtual camera
  `videoZoomFactor` 1.0 is the ultra-wide and the main lens starts at the first
  switch-over factor (2.0 on current iPhones). Dividing by that factor keeps
  1.0 meaning the main lens for Dart, as on a plain wide camera, and makes the
  ultra-wide 0.5 (so the app's 0.5x button appears on these phones).
- The camera opens on the main lens (1x), not the virtual camera's default
  ultra-wide. This is applied after the session preset and again when the
  session starts; later zoom changes from the app are kept.
- Lens switching is left at AVFoundation's default (automatic), which is
  what switches to the ultra-wide for close subjects.

Nothing changes on the Dart side of the plugin, and Android is unaffected.

## Validation

Nothing here can be compiled or tested on Windows. Required before release:

- Build the iOS app (Xcode or Bitrise) and test Coin Capture on a physical Pro
  iPhone (13 Pro or later): at 1x, move to 5-10 cm from a coin; the preview
  must switch to the ultra-wide and stay sharp, and the photo must be sharp.
- Check 0.5x, 1x and 2x buttons, tap to focus, flash/torch, and backgrounding
  and reopening the camera.
- Check a non-Pro iPhone and an iPhone SE: they keep the plain wide camera
  (no 0.5x button on the SE) and behave as before.

`test/camera_android_override_test.dart` fails when `camera` or this copy's
version moves, so a dependency bump forces a deliberate re-check.

Remove this override when a published `camera_avfoundation` lists virtual
cameras with equivalent zoom handling.

Upstream source: https://github.com/flutter/packages/tree/camera_avfoundation-v0.9.23+2/packages/camera/camera_avfoundation
