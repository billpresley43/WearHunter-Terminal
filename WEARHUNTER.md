# WearHunter Terminal

Developed by Simple Security.

A watch-specific modification of Kali NetHunter Terminal,
designed around the limitations of circular Wear OS displays.

## Version 0.1.1

- Corrected circular terminal overflow observed on TicWatch Atlas.
- Prioritizes recent output in the live terminal viewport.
- Keeps the prompt and cursor visible after long output.
- Preserves the existing NetHunter launcher and shell backend.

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

    adb install WearHunter-Terminal-v0.1.1.apk

This application retains the com.offsec.nhterm package ID.
Existing installations signed with a different certificate
cannot be directly upgraded. Back up application data before
removing an incompatible installation.

An existing compatible Kali environment and root authorization
are required for Kali sessions. This APK does not install Kali,
root the device or replace the kernel.

Kali sessions use the standard NetHunter chroot endpoint:

    /data/local/nhsystem/kalifs

A correctly installed and initialized compatible Kali environment
is required. No custom terminal launcher is needed for the
validated standard-layout Atlas installation.

## Known limitations

This is an initial public testing release.
Not all terminal programs or Wear OS devices have been tested.

External application command execution interfaces have been
restricted for this standalone watch release.

## Version 0.1.1 development validation

Physical hardware:
- TicWatch Atlas (API 33, ARM32): PASS.
- Official NetHunter 2026.3 Nano ARMhf rootfs.
- Native Kali launch, root shell, long-output rendering,
  repeated launches and launch after device reboot.

Emulator regression testing:
- API 28 (x86): PASS.
- API 30 (x86): PASS.
- API 33 (x86_64): PASS.

Emulator tests covered Emergency Shell, keyboard input,
output overflow, manual scrollback and interrupt handling.
Full Kali sessions on x86 and x86_64 were not validated.

The inherited Kali launcher assets support ARM architectures.
Native terminal library support does not imply full Kali
launcher compatibility on every architecture.

The corrected build has not yet been physically tested
on TicWatch Pro 3 Ultra GPS.

Atlas runtime initialization and DNS configuration are
installation-side requirements, not terminal modifications.
Earlier intermittent Magisk root hangs remain unexplained.

Final signed v0.1.1 release validation:
- Original WearHunter release signing certificate preserved.
- In-place upgrade from public v0.1 to v0.1.1 passed on API 28.
- Application UID and original installation timestamp preserved.
- No uninstall or application data clearing required.
- Post-upgrade Emergency Shell smoke test passed with no
  observed runtime issues.

Existing WearHunter v0.1 users can upgrade using:

    adb install -r WearHunter-Terminal-v0.1.1.apk

Installations signed with a different certificate cannot
be upgraded directly using this APK.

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

WearHunter modifications dated November 30 and December 3, 2026.

Use the Android SDK and the Gradle wrapper supplied with
the repository.

    export ANDROID_HOME="$HOME/Android/Sdk"
    bash ./gradlew :nhterm:assembleRelease

The resulting unsigned APK requires signing before installation.
Private release signing keys are not distributed.
