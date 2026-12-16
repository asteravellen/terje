# TERJE

TERJE is an Android-native development environment designed to bring a real Linux userland, interactive terminal sessions, language runtimes, project automation, and AI-assisted development to Android devices.

This repository contains the application implementation. It is not a web wrapper and it is not a UI-only prototype.

## Product goals

- Android-native UI built with Kotlin and Jetpack Compose.
- Isolated Linux userland with a reproducible bootstrap and package management.
- Interactive PTY-backed terminal sessions and process lifecycle management.
- Project import, stack detection, dependency setup, and local development-server preview.
- Extensible language runtime management.
- Provider-neutral AI orchestration, tool permissions, MCP integration, and usage accounting.
- Secure storage, explicit execution permissions, audit events, and recoverable operations.

## Engineering principles

1. A feature is not complete until it is implemented, tested, and documented.
2. Never report a command, install, build, or deployment as successful without checking its result.
3. Treat imported projects and AI-generated shell commands as untrusted.
4. Keep long-running work observable, cancellable, and recoverable.
5. Do not claim desktop Linux, Docker, kernel modules, GPU compute, or unrestricted background execution on Android unless the target device actually supports it.

## Current implementation status

The repository was initially empty. The first commit establishes the Android application foundation and product architecture. Linux userland, PTY, package management, AI providers, MCP, and project automation are separate engineering deliverables and must not be represented as implemented until their code and device tests exist.

## Build

Open the project in a current Android Studio installation with Android SDK Platform 35 installed, or build from a machine with the Android Gradle Plugin dependencies available.

The Android app module is `app`. See `docs/ARCHITECTURE.md` and `docs/ROADMAP.md` before implementing engine integrations.

## Security

See `docs/SECURITY.md`. TERJE must not execute AI-proposed commands silently. Shell execution requires a visible execution policy, bounded working directory, cancellation, and an auditable result.
