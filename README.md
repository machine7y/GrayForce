# GrayForce

GrayForce keeps your Android screen in grayscale. If you turn colors back on, the app switches to grayscale again after the time you choose.

Before the first use, the app needs one special permission. Android doesn't let you grant it in the phone's settings: it's given once, from a computer, over a USB cable. No root is needed, and you'll need the computer only this one time.

The app is available in English, Russian and Ukrainian. The same setup instructions are shown in the app until the permission is granted.

## Is it safe?

Grayscale is a hidden Android setting: **Developer options → Simulate color space → Monochromacy**. Apps can change it only with the `WRITE_SECURE_SETTINGS` permission. Technically, this permission allows changing other protected settings too, but GrayForce changes only this one. The source code in this repository is open, so anyone can check it.

On the computer, you'll use ADB (Platform-Tools), the official tool from Google for connecting a computer to an Android phone. You'll download it from the official Android website, and it doesn't need to be installed. You'll run one command that names only GrayForce (`machine7y.grayforce`) and this permission.

## Setup

### Step 1. On your phone

1. Turn on Developer options. Open **Settings → About phone** and tap **Build number** 7 times in a row. Enter your PIN if asked. You'll see "You are now a developer".

   Where to find it on some phones:
   - Samsung: About phone → Software information → Build number
   - OPPO, Realme, OnePlus: About device → Version → Build number
   - Xiaomi, Redmi, POCO: About phone → tap "OS version"

2. Open **Developer options** (usually in Settings → System or Settings → Additional settings) and turn on **USB debugging**.

3. Only for some phones, in the same Developer options:
   - OPPO, Realme, OnePlus: turn on **Disable permission monitoring**
   - Xiaomi, Redmi, POCO: turn on **USB debugging (Security settings)**

   The exact names may differ depending on the phone and its language.

### Step 2. On your computer

<details open>
<summary><b>Windows</b></summary>

1. Download ADB (Platform-Tools) from the official Android website: <https://developer.android.com/tools/releases/platform-tools>

   On that page, click **Download SDK Platform-Tools for Windows**, accept the terms and download the file (about 8 MB). Or download the same file directly from Google's server: <https://dl.google.com/android/repository/platform-tools-latest-windows.zip>

2. Open the Downloads folder, right-click the downloaded file → **Extract All…** → **Extract**.

3. Open the extracted folders until you see a file named `adb`. Click the address bar at the top of the window, type `cmd` and press Enter. A black window will open.

4. Connect the phone to the computer with a USB cable. In the black window, type this command and press Enter:

   ```
   adb devices
   ```

5. The phone will show "Allow USB debugging?". Check **Always allow from this computer** and tap **Allow**. Run `adb devices` again: you should see a line ending with the word `device`.

6. Run this command:

   ```
   adb shell pm grant machine7y.grayforce android.permission.WRITE_SECURE_SETTINGS
   ```

   If nothing is printed, it worked.

</details>

<details>
<summary><b>macOS</b></summary>

1. Download ADB (Platform-Tools) from the official Android website: <https://developer.android.com/tools/releases/platform-tools>

   On that page, click **Download SDK Platform-Tools for Mac**, accept the terms and download the file (about 17 MB). Or download the same file directly from Google's server: <https://dl.google.com/android/repository/platform-tools-latest-darwin.zip>

2. Open the Downloads folder in Finder. If you see a zip file there, double-click it. A folder named `platform-tools` will appear.

3. Open Terminal: press Cmd + Space, type `Terminal` and press Enter.

4. Go to the folder:

   ```
   cd ~/Downloads/platform-tools
   ```

5. Connect the phone to the computer with a USB cable and run:

   ```
   ./adb devices
   ```

   If macOS says that adb can't be opened, open **System Settings → Privacy & Security**, click **Allow Anyway** and run the command again.

6. The phone will show "Allow USB debugging?". Check **Always allow from this computer** and tap **Allow**. Run `./adb devices` again: you should see a line ending with the word `device`.

7. Run this command:

   ```
   ./adb shell pm grant machine7y.grayforce android.permission.WRITE_SECURE_SETTINGS
   ```

   If nothing is printed, it worked.

</details>

<details>
<summary><b>Linux</b></summary>

1. Download ADB (Platform-Tools) from the official Android website: <https://developer.android.com/tools/releases/platform-tools>

   On that page, click **Download SDK Platform-Tools for Linux**, accept the terms and download the file (about 10 MB). Or download the same file directly from Google's server: <https://dl.google.com/android/repository/platform-tools-latest-linux.zip>

2. Open a terminal and run:

   ```
   cd ~/Downloads
   unzip platform-tools-latest-linux.zip
   cd platform-tools
   ```

3. Connect the phone to the computer with a USB cable and run:

   ```
   ./adb devices
   ```

4. The phone will show "Allow USB debugging?". Check **Always allow from this computer** and tap **Allow**. Run `./adb devices` again: you should see a line ending with the word `device`. If you see `no permissions` instead, run:

   ```
   sudo ./adb kill-server
   sudo ./adb devices
   ```

5. Run this command:

   ```
   ./adb shell pm grant machine7y.grayforce android.permission.WRITE_SECURE_SETTINGS
   ```

   If nothing is printed, it worked.

</details>

### Step 3. Done

Go back to GrayForce: the settings will appear instead of the instructions.

Now you can turn off USB debugging and Developer options, and delete the downloaded files from the computer. The app will keep working. Turning off Developer options also turns grayscale off once, so just turn it on again in GrayForce.

App updates keep the permission. If you uninstall and install the app again, repeat the setup.

## Something went wrong?

- **The phone isn't in the list, or you see `unauthorized`:** unlock the phone, reconnect the cable and look for the "Allow USB debugging?" window on the phone. Try another cable or USB port: some cables can only charge.
- **Windows doesn't see a Samsung phone:** install the Samsung USB Driver from Samsung's website.
- **`adb is not recognized` or `command not found`:** the black window or Terminal isn't opened in the folder with adb. Repeat the step where you open it.
- **`SecurityException` or `GRANT_RUNTIME_PERMISSIONS`:** your phone needs the extra option from Step 1, point 3. Turn it on and run the command again.

## How it works

The app doesn't apply a color filter to its own UI. It changes the same `Settings.Secure` values that Android uses for **Simulate color space → Monochromacy**:

```text
accessibility_display_daltonizer = 0          # monochromacy
accessibility_display_daltonizer_enabled = 1  # on / off
```

`Settings.Secure` is protected, so a regular app can't write it. Declaring `WRITE_SECURE_SETTINGS` in the manifest isn't enough: the permission isn't shown in a runtime dialog and has to be granted by the device owner over ADB. After that, the app changes the setting directly and ADB is no longer needed.

```text
Computer ──USB / ADB──► pm grant WRITE_SECURE_SETTINGS (once)

GrayForce ──► Settings.Secure ──► system display color transform ──► grayscale on / off
```

To check that the permission is granted:

```
adb shell "dumpsys package machine7y.grayforce | grep WRITE_SECURE_SETTINGS"
```

The output should contain `android.permission.WRITE_SECURE_SETTINGS: granted=true`.

## Building from source

Open the project in Android Studio and run it, or build and install the debug APK from the command line:

```
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Then grant the permission as described in [Setup](#setup).
