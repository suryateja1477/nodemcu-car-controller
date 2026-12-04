# NodeMCU Car Controller

An Android app built with Kotlin and Jetpack Compose for controlling a NodeMCU (ESP8266) Wi-Fi RC car over a local network.

## Features

- **8-Directional D-Pad & Stop Control**: Supports forward, backward, left, right, four diagonal directions, and an instant stop button.
- **Hold-to-Drive Dispatch**: Continuously sends movement commands while a directional button is held down and automatically sends a stop (`S`) command on release.
- **Configurable Local IP Address**: Defaults to `192.168.4.1` (standard NodeMCU Access Point IP) with live validation for local IPv4 addresses.
- **Speed Slider UI**: Includes an interactive bottom speed slider control for display/representation.
- **Offline & Local-Only**: Communicates directly with your NodeMCU over Wi-Fi—no internet connection, login, or API keys required.

## Command Protocol

The app sends HTTP `GET` requests to `http://<IP_ADDRESS>/?State=<COMMAND>`:

| Direction / Action | Command |
| --- | --- |
| Forward | `F` |
| Backward | `B` |
| Turn Left | `L` |
| Turn Right | `R` |
| Forward Left | `G` |
| Forward Right | `I` |
| Backward Left | `H` |
| Backward Right | `J` |
| Stop | `S` |

## Getting Started

1. Power on your NodeMCU Wi-Fi car (configured in Access Point mode, e.g. Wi-Fi SSID `NodeMCU Car` at `192.168.4.1`).
2. Connect your Android phone to the car's Wi-Fi network.
3. Open **NodeMCU Car** on your phone.
4. Confirm the IP address (`192.168.4.1` by default) and use the D-pad to drive.

> **Note:** Android network security configuration restricts cleartext HTTP traffic to `192.168.4.1` by default. If your NodeMCU uses a different local IP (for example in Station mode), add that IP to `app/src/main/res/xml/network_security_config.xml`.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose & Material 3
- **Networking**: OkHttp
- **Testing**: JUnit, Robolectric, Compose UI Test

## Build & Test

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit and Robolectric tests
./gradlew testDebugUnitTest
```
