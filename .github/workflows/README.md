# GitHub Actions Workflows

This directory contains GitHub Actions workflows for building and releasing the Мессенджер Android app.

## Workflows

### 1. Android CI (`android-ci.yml`)

Runs on every push and pull request to `main` or `master` branches.

**Jobs:**
- **test**: Runs unit tests
- **lint**: Runs Kotlin lint and Android lint checks
- **build**: Builds debug APK (depends on test and lint passing)

**Artifacts:**
- Debug APK (retained for 14 days)
- Test results
- Lint reports

### 2. Android Release Build (`android-release.yml`)

Runs on tagged releases (tags starting with `v`) and can be triggered manually.

**Jobs:**
- **build-debug**: Builds debug APK, runs tests and lint
- **build-release**: Builds signed release APK and creates GitHub release
- **build-bundle**: Builds Android App Bundle (AAB) for Play Store
- **notify**: Sends build status notification (optional)

**Artifacts:**
- Debug APK (retained for 30 days)
- Release APK (retained for 90 days)
- App Bundle (retained for 90 days)
- Lint reports

## Setting Up Signing for Release Builds

To create signed release APKs, you need to configure signing secrets in your GitHub repository.

### Option 1: Using GitHub Secrets (Recommended)

1. **Generate a keystore** (if you don't have one):
   ```bash
   keytool -genkey -v -keystore messenger.keystore -alias messenger -keyalg RSA -keysize 2048 -validity 10000
   ```

2. **Base64 encode the keystore**:
   ```bash
   base64 -i messenger.keystore -o keystore.base64
   ```

3. **Add secrets to your GitHub repository**:
   - Go to Settings → Secrets and variables → Actions
   - Add the following secrets:
     - `KEYSTORE_BASE64`: Contents of `keystore.base64`
     - `KEYSTORE_PASSWORD`: Your keystore password
     - `KEY_ALIAS`: Your key alias
     - `KEY_PASSWORD`: Your key password

### Option 2: Unsigned Release Builds

If you don't configure signing secrets, the workflow will still build release APKs but they will be unsigned. You can sign them manually later:

```bash
jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
  -keystore your.keystore \
  app-release-unsigned.apk \
  your_key_alias

zipalign -v 4 app-release-unsigned.apk app-release.apk
```

## Creating a Release

### Automatic Release on Tag Push

1. Update version in `app/build.gradle`:
   ```gradle
   versionCode 2
   versionName "1.1"
   ```

2. Commit and push:
   ```bash
   git add app/build.gradle
   git commit -m "Bump version to 1.1"
   git push
   ```

3. Create and push a tag:
   ```bash
   git tag -a v1.1 -m "Release version 1.1"
   git push origin v1.1
   ```

4. GitHub Actions will automatically:
   - Build debug and release APKs
   - Sign the release APK (if secrets are configured)
   - Create a GitHub release with the APK attached

### Manual Release

1. Go to Actions tab in your GitHub repository
2. Select "Android Release Build" workflow
3. Click "Run workflow"
4. Optionally enter a custom release name
5. Click "Run workflow"

## Workflow Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `JAVA_VERSION` | `17` | Java version for building |
| `GRADLE_VERSION` | `8.2` | Gradle version |

### Secrets

| Secret | Required | Description |
|--------|----------|-------------|
| `KEYSTORE_BASE64` | No | Base64-encoded keystore file |
| `KEYSTORE_PASSWORD` | No | Keystore password |
| `KEY_ALIAS` | No | Key alias |
| `KEY_PASSWORD` | No | Key password |
| `SLACK_WEBHOOK_URL` | No | Slack webhook for notifications |
| `GITHUB_TOKEN` | Yes (auto) | GitHub token for creating releases |

## Troubleshooting

### Build Failures

1. **Gradle cache issues**: Clear cache by adding `[skip cache]` to commit message
2. **Memory issues**: Increase Gradle heap size in `gradle.properties`
3. **Dependency conflicts**: Run `./gradlew app:dependencies` to analyze

### Signing Issues

1. Verify keystore secrets are correctly set
2. Check keystore file is valid: `keytool -list -v -keystore keystore.jks`
3. Ensure key alias matches exactly

### Release Not Created

1. Ensure tag starts with `v` (e.g., `v1.0`, `v2.1.0`)
2. Check workflow has permission to create releases
3. Verify `GITHUB_TOKEN` has correct permissions

## Local Testing

Test workflows locally using [act](https://github.com/nektos/act):

```bash
# Install act
brew install act

# Run CI workflow
act -j build

# Run release workflow (requires secrets)
act -j build-release --secret-file .secrets
```

## Security Notes

- Never commit `keystore.jks` or `keystore.properties` to version control
- Use GitHub Secrets for sensitive data
- Rotate signing keys periodically
- Store keystore backups securely
