# DisplayFX — build from your phone

## Cloud build using GitHub Actions (no Android Studio)
1. On your phone, open https://github.com and create/sign in to an account.
2. Create a new **public** repository named `DisplayFX` (public repositories get GitHub Actions minutes without using a private-plan allowance).
3. On the new repository page, choose **Add file → Upload files**.
4. Extract this ZIP first using My Files, then upload the CONTENTS of the extracted folder (including `.github`, `app`, and the Gradle files) into the repository root. If the GitHub mobile page makes folder upload difficult, use the browser's Desktop site option.
5. Commit the files to the `main` branch.
6. Open the repository's **Actions** tab. Select **Build DisplayFX APK** and tap **Run workflow** if it has not started automatically.
7. Wait for the run to finish with a green check.
8. Open that successful run, scroll to **Artifacts**, and download `DisplayFX-debug-apk`.
9. Extract the downloaded artifact ZIP. Tap `app-debug.apk` to install it.
10. If Android asks, allow your browser or My Files to **Install unknown apps**, then retry the APK.

## Notes
- The project builds a debug APK, suitable for installing/testing on your own phone.
- The app can change system brightness after you grant Modify System Settings permission.
- Contrast, saturation and warmth currently affect only the in-app preview. Android does not let ordinary apps arbitrarily recolor all other apps' pixels. A transparent overlay would not perform true global pixel processing.
- Do not share passwords, recovery codes, or private signing keys.
