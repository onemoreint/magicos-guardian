#!/usr/bin/env bash
# Run in a fresh checkout after inspecting the release commit.
set -euo pipefail
umask 077
repo=onemoreint/magicos-guardian
tag=v0.1.0
sdk="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/35.0.0"
key="${GUARDIAN_KEY:-$HOME/.guardian/release.p12}"
test -x "$sdk/apksigner"
test -x "$sdk/zipalign"
test -z "$(git status --porcelain)"
head=$(git rev-parse HEAD)
test "$head" = "$(gh api "repos/$repo/commits/main" --jq .sha)"
gh api "repos/$repo/actions/workflows/android.yml/runs?head_sha=$head&event=push" --jq '.workflow_runs[0].conclusion' | grep -qx success
gradle clean :app:testDebugUnitTest :app:lintDebug :app:assembleRelease --no-daemon
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
apk=MagicOS-Guardian-0.1.0.apk
"$sdk/zipalign" -c 4 app/build/outputs/apk/release/app-release-unsigned.apk
test -f "$key" || { echo "Missing private keystore: follow RELEASE.md"; exit 1; }
"$sdk/apksigner" sign --ks "$key" --ks-key-alias guardian --out "$work/$apk" app/build/outputs/apk/release/app-release-unsigned.apk
cd "$work"
"$sdk/apksigner" verify --verbose --print-certs "$apk" | tee certificate.txt
"$sdk/aapt" dump badging "$apk" > manifest.txt
grep -F "package: name='com.onemoreint.magicosguardian' versionCode='1' versionName='0.1.0'" manifest.txt
if grep -E 'application-debuggable|android.permission.INTERNET' manifest.txt; then exit 1; fi
shasum -a 256 "$apk" > SHA256SUMS
shasum -a 256 -c SHA256SUMS
cp "$apk" "$HOME/$apk"
echo "Test $HOME/$apk on a phone and verify your encrypted backup first."
read -r -p "Type PUBLISH to publish this exact build: " answer
test "$answer" = PUBLISH
gh release create "$tag" "$apk" certificate.txt SHA256SUMS -R "$repo" --target "$head" --title "MagicOS Guardian 0.1.0" --notes "Android 8+ · Offline diagnostics by José Lugo. Compare process sampling and Android scheduling. ES / EN / PT / 中文. Verify SHA256SUMS and certificate.txt."
mkdir check
cd check
gh release download "$tag" -R "$repo"
cmp ../SHA256SUMS SHA256SUMS
cmp ../certificate.txt certificate.txt
shasum -a 256 -c SHA256SUMS
"$sdk/apksigner" verify "$apk"
