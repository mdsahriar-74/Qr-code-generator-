# QR Studio

A fast, offline QR code generator for Android. Built with Kotlin, Jetpack
Compose and ZXing.

## Features

- Text / URL, Wi-Fi, email, phone and vCard QR codes
- Wi-Fi and vCard payload escaping that works with common scanner apps
- Eight colour presets plus adjustable size and quiet zone
- Save as PNG or JPG in `Downloads/QR Studio`
- Share the generated image through any installed app
- Copy the encoded payload to the clipboard
- No internet permission and no analytics: everything runs on-device

## Build locally

Requirements:

- JDK 17
- Android SDK Platform 34 and Build Tools 34.0.0

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

For a release build:

```bash
./gradlew assembleRelease
```

If no signing key is configured, the release APK is signed with the debug key so
it remains installable for testing.

## GitHub Actions

`.github/workflows/build-release.yml` runs on every push to `main`/`master`, on
pull requests, on manual dispatch, and on `v*` tags.

- Every run executes the JVM unit tests and builds `app-release.apk`.
- The APK is uploaded as a workflow artifact.
- Every push to `main` refreshes the **Latest build** GitHub Release, so there
  is always a directly downloadable APK.
- Pushing a tag such as `v1.2.0` creates a versioned GitHub Release with the APK
  attached.

### Optional: sign releases with your own key

Create a keystore once:

```bash
keytool -genkeypair \
  -v \
  -keystore release.keystore \
  -alias qrstudio \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Base64-encode it:

```bash
base64 -w 0 release.keystore > release.keystore.b64
```

Add these repository secrets in **Settings → Secrets and variables → Actions**:

| Secret | Value |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | Contents of `release.keystore.b64` |
| `RELEASE_STORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | `qrstudio` (or your alias) |
| `RELEASE_KEY_PASSWORD` | Key password |

Never commit the keystore or passwords. `keystore.properties`, `*.jks` and
`*.keystore` are ignored by Git.

For local signed release builds, create a `keystore.properties` file in the
project root:

```properties
storeFile=release.keystore
storePassword=your-store-password
keyAlias=qrstudio
keyPassword=your-key-password
```

## Project structure

```text
app/src/main/java/com/qrcode/studio/
├── model/          QrType and form data
├── repository/     Pure payload builder + bitmap generator
├── ui/             Compose screens and theme
├── util/           MediaStore saving and FileProvider sharing
└── viewmodel/      State and generation orchestration
```

## License

No license file is included yet. Add one before distributing the app.
