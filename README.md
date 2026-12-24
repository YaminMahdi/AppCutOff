<img src="design/logo.svg" alt="Cut Off logo" width="96">

# Cut Off

An Android app for quickly disabling and re-enabling other apps, without root.
Pick the apps you want to control, then switch each one on or off from a single screen.

Cut Off runs `pm enable` and `pm disable-user` through [Shizuku](https://shizuku.rikka.app/).
A disabled app can't run or appear in the launcher, but it stays installed and keeps its data.

## Features

- Lists all installed apps, including disabled ones, with separate tabs for user and system apps
- Search by app name or package name
- Remembers your selected apps
- Tap an added app to launch it, open its App info, clear its cache or data, remove it from the list, or uninstall it
- Shows Shizuku's status, with shortcuts to install it, start it or grant permission
- Glass design in light and dark, using your wallpaper colours on Android 12 and newer

## Requirements

- Android 7.0 (API 24) or newer
- [Shizuku](https://shizuku.rikka.app/) v11 or newer, installed and running
- Android 14 or newer for the full glass effect. Older versions show plain translucent panels.

## Usage

1. Install and start Shizuku.
2. Open Cut Off and grant it Shizuku permission.
3. Tap **Add apps**, select apps and tap **Save**.
4. Use the switch beside an app to disable or enable it. Disabled apps are shown as **Frozen**.
5. Tap an app to open its system App info page.

> [!WARNING]
> Disabling system apps can break your device. Only disable apps you recognise.

If you uninstall Cut Off while an app is disabled, that app stays disabled.
Re-enable it from Android settings or with `adb shell pm enable <package>`.

## Building

You need JDK 17 or newer and Android SDK Platform 37.2. Set `ANDROID_HOME`, or put
`sdk.dir=/path/to/Android/Sdk` in `local.properties`, then run:

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. To install it on a connected device:

```sh
./gradlew installDebug
```

## Permissions

| Permission | Why it's needed |
| --- | --- |
| `QUERY_ALL_PACKAGES` | Lists every installed app on Android 11 and newer. Google Play restricts this permission and requires a declaration. |
| Shizuku | Enables and disables apps. |

## Built with

Kotlin, Jetpack Compose (Material 3), DataStore, Shizuku and code from
[MaterialGlass](https://github.com/Rahkeen/MaterialGlass) (MIT).
