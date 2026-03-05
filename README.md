# Мессенджер - Android Application

## Package Name
`itsok.shitmessanger`

## Overview
This is a native Android messenger application that connects to the Flask-based messenger backend. It provides real-time messaging capabilities using Socket.IO and includes all features from the web client optimized for mobile use.

## Features

### Authentication
- User registration with username, display name, and password
- User login with session management
- Automatic session persistence
- Secure logout

### Chat Management
- View list of all chats (DMs, groups, channels)
- Real-time chat updates via Socket.IO
- Search chats by name
- Pull-to-refresh chat list

### Messaging
- Send and receive text messages in real-time
- View message history with pagination
- Typing indicators
- Message timestamps
- Support for up to 4000 characters per message

### Chat Types
- **Direct Messages (DM)**: One-on-one private conversations
- **Groups**: Multi-user chat rooms with invite links
  - Create private groups (invite-only)
  - Create public groups
  - Regenerate invite links
- **Channels**: Broadcast-style messaging (only creator can post)
  - Create private channels (invite-only)
  - Create public channels

### User Features
- Search for users by username or display name
- Create new DMs with any user
- Create groups and channels
- Join groups/channels via invite links
- View chat members and their online status
- Leave chats

### Profile Management
- View and edit display name
- Add/edit bio (up to 500 characters)
- View username
- Logout functionality

## Technical Stack

### Architecture
- **Language**: Kotlin
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

### Libraries
- **Networking**: Retrofit 2.9.0 with OkHttp
- **JSON Parsing**: Gson
- **Real-time Communication**: Socket.IO Client 2.1.0
- **UI**: Material Design 3 Components
- **Async Operations**: Kotlin Coroutines
- **Emoji Support**: vanniktech emoji library

### Project Structure
```
app/src/main/java/itsok/shitmessanger/
├── activities/          # All Activity classes
│   ├── SplashActivity.kt
│   ├── LoginActivity.kt
│   ├── RegisterActivity.kt
│   ├── MainActivity.kt
│   ├── ChatActivity.kt
│   ├── UserSearchActivity.kt
│   ├── CreateGroupActivity.kt
│   ├── CreateChannelActivity.kt
│   ├── JoinByInviteActivity.kt
│   ├── ProfileActivity.kt
│   └── ChatInfoActivity.kt
├── adapters/            # RecyclerView Adapters
│   ├── ChatAdapter.kt
│   ├── MessageAdapter.kt
│   ├── UserAdapter.kt
│   └── MemberAdapter.kt
├── models/              # Data Models
│   ├── User.kt
│   ├── Chat.kt
│   ├── Message.kt
│   ├── Member.kt
│   └── Auth.kt
├── network/             # Networking Layer
│   ├── ApiService.kt
│   ├── RetrofitClient.kt
│   └── SocketManager.kt
└── utils/               # Utility Classes
    ├── SessionManager.kt
    ├── DateUtils.kt
    └── Result.kt
```

## API Configuration

The app connects to the backend at:
```
https://a9133-25f4.e.jrnm.app/
```

This URL is configured in `RetrofitClient.kt` and `SocketManager.kt`.

## Building the App

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17 or newer
- Android SDK with API 34

### Build Steps

1. Open the project in Android Studio
2. Sync Gradle files
3. Build → Make Project (Ctrl+F9)
4. Run → Run 'app' (Shift+F10)

### Build from Command Line

```bash
# Navigate to project directory
cd MessengerAndroid

# Make gradlew executable (Linux/Mac)
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

The APK will be generated at:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

## CI/CD - GitHub Actions

This project includes GitHub Actions workflows for automated building and releasing.

### Workflows

#### 1. Android CI (`android-ci.yml`)
Runs on every push and pull request:
- Runs unit tests
- Performs lint checks
- Builds debug APK

#### 2. Android Release Build (`android-release.yml`)
Runs on tagged releases:
- Builds debug and release APKs
- Signs release APK (with configured secrets)
- Creates GitHub release with APK attached
- Builds Android App Bundle (AAB)

### Setting Up Release Signing

1. **Generate a keystore**:
   ```bash
   keytool -genkey -v -keystore messenger.keystore -alias messenger -keyalg RSA -keysize 2048 -validity 10000
   ```

2. **Base64 encode the keystore**:
   ```bash
   base64 -i messenger.keystore -o keystore.base64
   ```

3. **Add secrets to GitHub repository**:
   - Go to Settings → Secrets and variables → Actions
   - Add these secrets:
     - `KEYSTORE_BASE64`: Contents of `keystore.base64`
     - `KEYSTORE_PASSWORD`: Your keystore password
     - `KEY_ALIAS`: Your key alias
     - `KEY_PASSWORD`: Your key password

### Creating a Release

1. Update version in `app/build.gradle`:
   ```gradle
   versionCode 2
   versionName "1.1"
   ```

2. Commit and push changes

3. Create and push a tag:
   ```bash
   git tag -a v1.1 -m "Release version 1.1"
   git push origin v1.1
   ```

4. GitHub Actions will automatically build and create a release

See [`.github/workflows/README.md`](.github/workflows/README.md) for detailed CI/CD documentation.

## Deep Link Support

The app supports joining chats via invite links:
```
https://a9133-25f4.e.jrnm.app/join/{invite_code}
```

When users click such links, the app will open and automatically prompt to join the chat.

## Session Management

- Sessions are stored using Android SharedPreferences
- Session persists across app restarts
- Automatic session validation on app launch
- Session cleared on logout

## Security

- Session-based authentication with cookies
- All API calls include session credentials
- Passwords are never stored locally
- Secure network communication (HTTPS)
- ProGuard/R8 code obfuscation for release builds

## UI/UX Features

- Dark theme optimized for messaging
- Material Design 3 components
- Smooth animations and transitions
- Responsive layout for different screen sizes
- Loading indicators for async operations
- Toast notifications for user feedback
- Pull-to-refresh on chat list

## Known Limitations

1. Emoji picker is basic (uses system keyboard)
2. No image/file sharing support
3. No push notifications
4. No message search within chats
5. No message editing functionality

## Future Enhancements

- [ ] Push notifications via Firebase
- [ ] Image and file sharing
- [ ] Voice messages
- [ ] Message reactions
- [ ] Message search
- [ ] Dark/Light theme toggle
- [ ] Biometric authentication

## License

This project is created for educational purposes.

## Credits

Created as a mobile client for the Flask Messenger backend.
