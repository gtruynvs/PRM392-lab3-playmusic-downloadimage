# Music Player & Image Downloader App

This Android application demonstrates the implementation of:

1. **Music Playback Foreground Service** - Plays music continuously with notification controls
2. **Image Download Service** - Downloads images from URLs using content providers
3. **Content Provider** - Manages downloaded images

## Features

### Music Service

- Foreground service that plays music continuously
- Notification with play/pause/stop controls
- Service binding for UI interaction
- Proper lifecycle management

### Image Download Service

- Downloads images from network URLs
- Uses coroutines for asynchronous operations
- Displays downloaded images in the UI
- Error handling for failed downloads

### Content Provider

- Manages image data access
- Provides URI-based access to images
- Supports file operations

## Setup Instructions

1. **Add Music File**: Place a music file (MP3, WAV, etc.) in `app/src/main/res/raw/` and name it `sample_music.mp3`

2. **Permissions**: The app requests the following permissions:

   - `INTERNET` - For downloading images
   - `READ_EXTERNAL_STORAGE` - For accessing files
   - `FOREGROUND_SERVICE` - For music playback service
   - `FOREGROUND_SERVICE_MEDIA_PLAYBACK` - For media playback

3. **Build and Run**: Build the project and run on an Android device or emulator

## Usage

1. **Music Controls**:

   - Tap "Play" to start music playback
   - Tap "Pause" to pause playback
   - Tap "Stop" to stop and release the service

2. **Image Download**:
   - Enter a valid image URL in the text field
   - Tap "Download Image" to download and display the image
   - The image will appear in the ImageView below

## Architecture

- **MusicService**: Foreground service handling music playback
- **ImageDownloadService**: Service for downloading images from URLs
- **ImageContentProvider**: Content provider for image data management
- **MainActivity**: UI controller managing service interactions

## Dependencies

- Kotlin Coroutines for asynchronous operations
- AndroidX libraries for UI components
- Standard Android services and content providers

## Notes

- The app uses foreground services to ensure music continues playing
- Image downloads are handled asynchronously to prevent UI blocking
- Content provider provides structured access to image data
- Proper service lifecycle management prevents memory leaks
