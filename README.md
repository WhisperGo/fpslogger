# fpslogger

A minimal Fabric client mod that records the in-engine frame rate of
Minecraft Java Edition once per second to a CSV file. Written to obtain
per-second render-rate telemetry on macOS, where no OS-level frame-rate
counter is exposed for OpenGL applications.

## Environment

- Minecraft Java Edition 1.21.1
- Fabric Loader 0.16.x
- Fabric API 0.102.x
- Java 21

## Build

```
./gradlew build
```

The built jar appears in `build/libs/`. Place it in `.minecraft/mods/`
together with Fabric API.

## Behaviour

Logging starts automatically when the client launches. One CSV file is
written per session to `.minecraft/fpslog/`.

Columns:

| Column       | Description                          |
|--------------|--------------------------------------|
| epoch_millis | Unix timestamp in milliseconds       |
| wall_clock   | Local time, HH:mm:ss                 |
| fps          | Value of `MinecraftClient.getCurrentFps()` |

The mod reads the frame counter the client already maintains and appends
one row per second. It performs no rendering work and adds no per-frame
overhead.

## License

MIT. See LICENSE.