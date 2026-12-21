# Mapple Music

![Mapple Music logo](assets/Mapple.png)

**My first Android app build.**

Mapple Music is an independent Android music app project I am building as I learn Kotlin and Android development. It is a work in progress, and some parts may still be experimental.

## Why I started this

I wanted to learn how a real Android app is put together: designing screens, organizing a larger codebase, and connecting music playback with song information and lyrics. This project gives me a place to practise those skills and improve the app step by step.

The starting point for this project is an existing open-source Android music app that I am learning from and adapting. Original copyright and license notices are kept in the repository; please check them before using or redistributing the code.

## What I am working on

The codebase includes areas for:

- Music browsing and playback
- Song and album information
- Lyrics and lyric synchronization
- Search and music discovery
- Playback and device integrations

Available features depend on the configured services and the current state of the project.

## Build and run

You will need Android Studio, the Android SDK, and the JDK version supported by this project's Gradle setup.

1. Clone this repository and open its folder in Android Studio.
2. Let Android Studio sync the Gradle project and install any required SDK components.
3. Select the app run configuration and launch it on an Android device or emulator.

To build a debug version from a terminal at the repository root, run:

```sh
./gradlew assembleDebug
```

For optional service setup, start with [SETUP.md](SETUP.md) and [gradle.properties.template](gradle.properties.template). Keep personal tokens and credentials out of Git.

## Project status

This is my first app build and a learning project. I am still working through setup, design, and testing, so bugs and unfinished features are expected. My next steps are to keep improving the app, test it on a device, and make the setup instructions easier to follow.

## License and credits

This repository is licensed under GPL-3.0; see [LICENSE](LICENSE). The codebase also uses open-source projects and third-party services. Their original notices and terms apply. Mapple Music is an independent project and is not affiliated with any music service provider.
