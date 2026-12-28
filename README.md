# Luma Gallery

Android gallery prototype. The app reads media stored on the device; it does not require an app backend or account.

## Build the APK using only a phone

1. Download this ZIP and extract it with your phone's file manager or an archive app.
2. Create a GitHub repository and upload the **contents** of the `LumaGallery` folder (including the hidden `.github` folder).
3. Open the repository's **Actions** tab. If prompted, enable Actions.
4. Open **Build Luma Gallery APK** and tap **Run workflow** (or push to `main`).
5. When the run finishes, open it and download the `LumaGallery-debug-apk` artifact.
6. Extract the downloaded artifact ZIP. Install the APK on your phone.

The build is performed by GitHub-hosted runners. The installed app itself does not use GitHub or any server to display local photos.
