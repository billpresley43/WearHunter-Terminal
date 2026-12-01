# WearHunter Terminal

Developed by Simple Security.

A watch-specific modification of Kali NetHunter Terminal,
designed around the limitations of circular Wear OS displays.

## Version 0.1

- Variable-width circular terminal rendering.
- Integrated WearKeyboard.
- Live command input preview.
- Long-press keys and haptic feedback.
- Compact three-row terminal controls.
- Existing NetHunter shell backend.

## Compatibility

Minimum Android API: 28.

Native architectures:
- armeabi-v7a
- arm64-v8a
- x86
- x86_64

Development builds tested on:
- TicWatch Pro 3 Ultra GPS (rubyfish)
- TicWatch Atlas (dace)
- Android API 28 Wear OS emulator

The final signed release was tested on the API 28 emulator.

## Installation

Install using ADB:

    adb install WearHunter-Terminal-v0.1.apk

This application retains the com.offsec.nhterm package ID.
Existing installations signed with a different certificate
cannot be directly upgraded. Back up application data before
removing an incompatible installation.

An existing compatible Kali environment and root authorization
are required for Kali sessions. This APK does not install Kali,
root the device or replace the kernel.

Custom Atlas chroot installations currently require a local
launcher adjustment.

## Known limitations

This is an initial public testing release.
Not all terminal programs or Wear OS devices have been tested.

External application command execution interfaces have been
restricted for this standalone watch release.

## Planned v0.1.1 update

Automatic detection of supported Kali chroot environments.

## Attribution

Based on Kali NetHunter Terminal and its upstream contributors.

Upstream:
https://gitlab.com/kalilinux/nethunter/apps/kali-nethunter-term

Base commit:
7e86040ab4eb592e500711d0d51276cbf2702c67

Distributed under the GNU General Public License version 3.
See LICENSE.

WearHunter Terminal is an independent modification and is not
an official Kali NetHunter release.

## Building from source

WearHunter modifications dated November 30, 2026.

Use the Android SDK and the Gradle wrapper supplied with
the repository.

    export ANDROID_HOME="$HOME/Android/Sdk"
    ./gradlew :nhterm:assembleRelease

The resulting unsigned APK requires signing before installation.
Private release signing keys are not distributed.
