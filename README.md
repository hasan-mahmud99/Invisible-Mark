# Invisible Mark (Java Steganography)

Invisible Mark is a Java Swing desktop app for embedding and verifying copyright watermark messages inside **images** and **WAV audio**.

- **Image watermarking:** LSB steganography in the image’s pixel data
- **Audio watermarking:** LSB steganography in WAV audio bytes
- **Verification:** a password-derived SHA-512 hash is embedded alongside the message and checked during extraction

> Note: This is a steganography/watermarking demo (not strong cryptography). If an attacker knows the scheme, the hidden payload can still be recovered by reading LSBs.

## Requirements

- **Java JDK 11+** (uses `readAllBytes()`)
- Windows/macOS/Linux

## Run (quick start)

From the project folder:

```bash
javac *.java
java StegoApp
```

On Windows, you can also use `javaw` to run without a console window:

```bash
javaw StegoApp
```

## How to use

### Embed message in an image

1. Click **Embed Image Message**
2. Drag & drop an image (or click **Select Image**)
3. Enter a message + password
4. Click **Embed & Save**

The app saves an output file next to the app (e.g. `output_1.png`, `output_2.png`, ...).

### Verify/extract message from an image

1. Click **Check Image Copyright**
2. Load the watermarked image
3. Enter the password
4. Click **Check Copyright**

If the password matches the embedded hash, the message is shown and the image is marked as verified.

### Embed message in a WAV audio file

1. Click **Embed Audio Message**
2. Select a **.wav** file
3. Enter a message + password

The app saves an output WAV next to the app (e.g. `audio_output_1.wav`, `audio_output_2.wav`, ...).

### Verify/extract message from a WAV audio file

1. Click **Check Audio Copyright**
2. Select the watermarked **.wav** file
3. Enter the password

If verified, the embedded message is displayed.

## Demo files

The [Demo/](Demo/) folder contains sample images and a WAV file you can use to test embedding/extraction.

## Project structure

- `StegoApp.java` — application entry point
- `StegoGUI.java` — Swing UI
- `StegoController.java` — image/audio embed/extract workflows
- `AudioStegoUtil.java` — WAV LSB steganography utilities
- `SHA512.java` — SHA-512 implementation used for verification

## Notes / limitations

- **Audio:** WAV input is required (other formats are not supported by this implementation).
- **Capacity:** large messages may not fit inside small images or short audio clips.
- **Security:** password hashing here is used for verification, not encryption.

## Credits

Creators (as shown in the app): Hasan Mahmud & Sidratur Nur
