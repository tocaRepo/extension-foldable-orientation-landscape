# Foldable Orientation Landscape for Defold

Keep landscape on Android phones and folded covers. Let Android follow the user's rotation preference on larger displays, including unfolded foldables and tablets. The extension starts automatically on Android.

## Install

Add the release archive to **Project → Dependencies**, using the next available dependency slot. Keep a landscape design resolution and enable **Display → Dynamic Orientation** so Defold's stock launcher starts with `fullUser`. The extension applies the compact landscape lock when it starts. Fetch libraries and rebuild for Android.

```ini
[project]
dependencies#0 = https://github.com/tocaRepo/extension-foldable-orientation-landscape/archive/refs/tags/v1.1.zip

[display]
width = 1280
height = 720
dynamic_orientation = 1
```

If your project supplies a custom Android manifest, keep `com.dynamo.android.DefoldActivity` resizable with `android:screenOrientation="fullUser"` and the normal Defold configuration-change handling.

## Orientation policy

- Requests `userLandscape` when the active display's shorter side is below 600 dp or its size is unavailable. At 600 dp and above it requests `fullUser`.
- Uses the active display's maximum bounds so split-screen resizing keeps the same rotation policy. Android 10 and earlier use real display metrics.
- Refreshes when the display or configuration changes and when the game regains focus. The manifest fragment marks Defold's launcher as resizable. Android applies the final orientation policy.
- Use the actual game window size for scene and UI layout. This extension handles Android orientation.

## Device checks

Launch on a compact phone or folded cover and verify landscape. Unfold during play, then fold again and check that the game returns to landscape. Repeat on the unfolded display with Android auto-rotate enabled and disabled, and resize the window in split-screen.

## License

MIT. Display size detection is adapted from [Foldable Orientation v1.1](https://github.com/tocaRepo/extension-foldable-orientation/tree/v1.1).
