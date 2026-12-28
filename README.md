# KMP

This CMP project is targeting Android, iOS, Desktop (fast UI development with Compose Hot Reload), built with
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

# Happy Birthday App

At Nanit we like to add fun features for our users. One such feature is a baby’s birthday
screen. We will use the same assets for this assignment to build a simple app that shows baby
birthday screens according to input.

## Specifications:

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

#### 3. Step: BirthdayScreen
Users should be able to see the birthday screen by pushing the “Show birthday
screen” button. Birthday screen should follow the design and use the attached UI
assets. For this screen the design is important. Pay attention to details and
stick to original design. Font types can be ignored.
Screen logic:
- a. The birthday screen has 3 visual options. One should be chosen randomly
every time you enter the screen.
- b. Birthdays are shown by months until 1 year and then in years. The correct
age should be displayed according to the baby's birthday.
- c. If the name is too long for one line the title will occupy two lines (see screen
design).
- d. Pushing the close button (top left corner) will return to the previous screen.
[FIGMA](https://www.figma.com/design/YQObKTFziOt9xIR5ySXqIf/Dev-Home-assignment?node-id=1-201&t=2Iqx3bGHYUU7awe2-1)

#### 4. Step: BirthdayScreen Edit picture
Users should be able to change picture:
   - a. “Add camera” icon according to screen design.
   - b. Pushing the icon will prompt you to choose a picture from the gallery or take a photo.
   - c. After the picture was chosen it should replace the default picture.
Assumption: For item b, the existing EditPhotoDialog was reused because no specific design was provided.
In a real-world project, I would request clarification or updated design specifications before proceeding.

#### 5. Step: Share
Users should be able to share the screen:
   - a. Add the “Share the news” button.
   - b. Pushing the button will open the share menu.
   - c. The shared image should not include the share button, the camera icon or the close button.


## Screenshots:
<p align="center">
<img src="docs/IMG_3501.PNG" width="30%">
<img src="docs/IMG_3502.PNG" width="30%">
<img src="docs/IMG_3503.PNG" width="30%">
</p>

## Experimental Feature: Video Slideshow
#### RP: https://github.com/Godsgiven/happybirthday/pull/1
https://github.com/user-attachments/assets/f6af63dc-88e8-4686-8ea6-97a82e23017e![slideshow](https://github.com/Godsgiven/happybirthday/pull/1)