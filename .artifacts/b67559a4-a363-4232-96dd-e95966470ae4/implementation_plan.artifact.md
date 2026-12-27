# Implementation Plan - Multi-Language Support

Add the ability for users to switch between English and Hebrew within the app settings.

## User Review Required

> [!IMPORTANT]
> Changing the language requires the Activity to be recreated. Users might see a brief screen flicker when the language is applied.

## Proposed Changes

### [Strings & Resources]

#### [MODIFY] [strings.xml](file:///C:/Users/User/AndroidStudioProjects/MyApplication3/app/src/main/res/values/strings.xml)
Extract hardcoded strings from layouts and Java code.

#### [NEW] [strings.xml (Hebrew)](file:///C:/Users/User/AndroidStudioProjects/MyApplication3/app/src/main/res/values-he/strings.xml)
Provide Hebrew translations for all app strings.

### [UI Components]

#### [MODIFY] [activity_home.xml](file:///C:/Users/User/AndroidStudioProjects/MyApplication3/app/src/main/res/layout/activity_home.xml)
Add a "Change Language" button to the side menu.

### [Logic & Persistence]

#### [NEW] [LocaleHelper.java](file:///C:/Users/User/AndroidStudioProjects/MyApplication3/app/src/main/java/com/androidstudio/habitbloom/LocaleHelper.java)
A utility class to manage locale changes and persist preferences in `SharedPreferences`.

#### [MODIFY] [HomeActivity.java](file:///C:/Users/User/AndroidStudioProjects/MyApplication3/app/src/main/java/com/androidstudio/habitbloom/HomeActivity.java)
- Wire up the language selection button.
- Apply the saved locale in `onCreate`.
- Show a dialog for language selection.

## Verification Plan

### Manual Verification
1. Open the app.
2. Open the side menu.
3. Tap "Change Language".
4. Select "Hebrew".
5. Verify that the UI (Title, Buttons, Dialogs) changes to Hebrew.
6. Restart the app and verify the language preference is persisted.
