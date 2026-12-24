# flutter_cam

The Flutter team's camera packages with the fixes the APMEX app needs for Coin
Capture.

| Folder | Based on | Our change |
| --- | --- | --- |
| `camera_android` | 0.10.13 | Close the camera safely while a photo is being taken |
| `camera_avfoundation` | 0.9.23+2 | Switch to macro for close-ups on iPhone |

Each folder's `APMEX_PATCH.md` explains its change and how to test it. The
official versions are their own commit, so our changes can be read on their own.

## Use

`camera` stays on pub.dev; only its platform packages are overridden:

```yaml
dependencies:
  camera: ^0.10.6

dependency_overrides:
  camera_android:
    git:
      url: https://github.com/vigneshravi7117/flutter_cam.git
      ref: 1.0.0
      path: camera_android
  camera_avfoundation:
    git:
      url: https://github.com/vigneshravi7117/flutter_cam.git
      ref: 1.0.0
      path: camera_avfoundation
```

## Update

1. Commit the new official version from pub.dev on its own.
2. Apply our change again in a second commit and update `APMEX_PATCH.md`.
3. Add a new tag and use it as `ref` in the app. Never move an existing tag.
