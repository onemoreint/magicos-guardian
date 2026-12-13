# Release 0.1.0 · José Lugo

Use a trusted Mac or Linux computer, a clean checkout of main, Gradle 8.9, JDK 17, Android SDK 35 with Build Tools 35.0.0, and authenticated GitHub CLI with release write access. Review the workflow, dependencies and script before signing. Never give a password or keystore to chat, Actions or git.

Create the signing identity **once** in a private home directory. If an identity exists, reuse it. Store the password separately in a password manager. Back up the key encrypted offline and test recovery before publishing.

```sh
umask 077
mkdir -p "$HOME/.guardian"
keytool -genkeypair -keystore "$HOME/.guardian/release.p12" -storetype PKCS12 -alias guardian -keyalg RSA -keysize 4096 -validity 12000 -dname "CN=Jose Lugo"
```

Run `bash scripts/release.sh`. Check the displayed certificate fingerprint against `keytool -list -v -keystore "$HOME/.guardian/release.p12"`. While paused, install the resulting APK from your home folder on a physical phone, following TESTING.md. Only type PUBLISH after success. This creates a public tag and release, downloads all assets again and compares them. On failure after upload, inspect the existing release before retrying. Do not replace a published APK silently.

Consumers should use `shasum -a 256 -c SHA256SUMS` and `apksigner verify --verbose --print-certs MagicOS-Guardian-0.1.0.apk`. Compare the fingerprint over a separate trusted channel. A checksum on the same server alone cannot establish authorship.

For the website, select **GitHub Actions** in Settings → Pages → Build and deployment, then run Pages from Actions. No custom domain needed.
