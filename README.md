# Harvest Moon: Save the Homeland — Native Android prototype

Version 0.2.0 adds an Android Storage Access Framework folder picker and an HDA Asset Explorer.

## Build
This project builds a debug APK with `gradle assembleDebug` using JDK 17, Android SDK, and Gradle 8.9.

## Use
1. Install and open the app.
2. Tap **PILIH FOLDER DATA GAME**.
3. Select the extracted `HM_Extracted` folder in Android's folder picker and grant access.
4. Browse detected `.HDA` files, search by filename/path, or filter by category.

The explorer only indexes file names, paths, and sizes. It does not decode or preview HDA contents yet. The game executable and proprietary game assets are not included.
