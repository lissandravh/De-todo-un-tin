# Android release signing — Apklis

This app must be signed with the same private key whose certificate SHA-1 is registered in Apklis:

`BA:2B:6D:0B:09:24:A5:37:2C:38:10:99:41:64:E7:7A:0A:E1:A4:52`

A SHA-1 fingerprint is only a certificate identifier. It cannot recreate a lost `.jks`/`.keystore` file or its private key. Do not generate a replacement key for an update until Apklis confirms the supported key-reset/re-registration process.

## 1. Search for the existing keystore on Windows

Run PowerShell locally (do not upload the keystore to chat or commit it to Git):

```powershell
$roots = @(
  "$env:USERPROFILE",
  "$env:USERPROFILE\.android",
  "$env:USERPROFILE\Documents",
  "$env:USERPROFILE\Desktop",
  "$env:USERPROFILE\Downloads"
) | Select-Object -Unique

Get-ChildItem -Path $roots -Recurse -File -Include *.jks,*.keystore -ErrorAction SilentlyContinue |
  Select-Object FullName, Length, LastWriteTime
```

Also check OneDrive, Google Drive, external disks, old Android Studio project folders, and encrypted backups. A common debug keystore location is `%USERPROFILE%\.android\debug.keystore`, but do not assume it is the Apklis key.

## 2. Compare each candidate certificate locally

For each candidate, run:

```powershell
keytool -list -v -keystore "C:\full\path\to\candidate.jks"
```

Enter the keystore password only in the local terminal. Find the SHA1 line and compare it with the fingerprint above (case and colons do not matter). If the keystore contains several aliases, inspect the required alias as well:

```powershell
keytool -list -v -keystore "C:\full\path\to\candidate.jks" -alias "ALIAS"
```

Do not send the keystore, passwords, private key, or Base64 contents to anyone. If a candidate matches, make at least two encrypted backups before using it.

## 3. Configure GitHub Actions without committing secrets

In the repository, open **Settings → Secrets and variables → Actions → New repository secret** and add:

- `ANDROID_KEYSTORE_BASE64`: Base64 representation of the matching keystore file.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: matching key alias.
- `ANDROID_KEY_PASSWORD`: private-key password.

Create the Base64 value locally in PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\full\path\to\matching.jks")) | Set-Clipboard
```

Paste it directly into the GitHub secret field. Never put it in a repository file, commit, issue, pull request, or chat message.

## 4. Build and verify

The branch workflow always runs Android lint and builds a debug QA APK. It creates a release APK only when all four secrets exist. Before uploading the release APK, it runs `apksigner verify` and compares the embedded certificate SHA-1 with the registered Apklis fingerprint. A mismatch fails the release job.

If no matching keystore can be found, stop before release signing and contact Apklis support about the account's registered certificate and the official recovery process. A new keystore will have a different fingerprint and may not be accepted as an update.


CI validation note: the Android release workflow is re-run after the original Apklis keystore secrets are configured, and the generated APK certificate SHA-1 must match the registered fingerprint before publication.
