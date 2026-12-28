# Kotlin Multiplatform project

This project is targeting Android, iOS, Desktop (fast UI development with Compose Hot Reload), built with
the [Kotlin Toolchain](https://kotlin-toolchain.org/latest/).

- [/androidApp](./androidApp) contains the Android application.
- [/desktopApp](./desktopApp) contains the desktop (JVM) application.
- [/iosApp](./iosApp) contains the iOS application.
- [/shared](./shared) holds the code shared across your applications — Compose UI,
  business logic, and platform-specific implementations. [src](./shared/src) is for common code; the
  sibling `src@<platform>` folders (for example `src@android`) hold code compiled only for the platform named in the
  folder.

The `kotlin` (macOS/Linux) and `kotlin.bat` (Windows) scripts in the project root are self-bootstrapping wrappers for
the Kotlin Toolchain: they download the pinned toolchain version on first use, so no separate installation is required.
Build the whole project with `./kotlin build`.

### Running

Run each module from the command line:

- Android app: `./kotlin run -m androidApp`
- Desktop app: `./kotlin run -m desktopApp`
- iOS app: `./kotlin run -m iosApp`

### Testing

Run the project's tests with `./kotlin test`, or `./kotlin test -m <module>` for a single module.

---

#### 1. Step: DetailsScreen
Users should be able to open the app and see the details screen. The UI for this
   screen is not too important. No need to invest time in it. Screen should include the
   following elements:
   - App title
   - Name
   - Birthday 
   - Picture
   - “Show birthday screen” button (disabled while name & birthday are empty)

#### 2. Step: DetailsScreen Edits, Store
Users should be able to edit the elements. All elements should be persistent
   between app launches:
   a. Name - text
   b. Birthday - date picker
   c. Picture - select from gallery or take a photo