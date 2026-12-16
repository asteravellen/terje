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

## Repository architecture

- `app/src/main/java/dev/terje/ui`: native Compose screens and terminal view host.
- `core/model`: domain models and engine states.
- `engine/terminal`: terminal sessions and Termux-compatible terminal emulator integration.
- `engine/process`: bounded commands and supervised long-running processes.
- `linux`: verified bootstrap, tar extraction, PRoot command construction, and APK package manager.
- `workspace`: ZIP import, project catalog, stack detection, file access, and setup planning/execution.
- `runtime`: installed-runtime catalog and inspection, plus the searchable 200-language target catalog in `LanguageCatalog.kt`.
- `docs/programming-languages/200-LANGUAGE-ROADMAP.md`: the deduplicated language ecosystem roadmap and support-state rules.
- `ai/provider`: provider protocol metadata and OpenAI-compatible adapter.
- `ai/agent`: planner, tool handlers, and policy-gated tool execution.
- `mcp`: MCP configuration and capability models.
- `preview`: loopback endpoint and managed preview lifecycle.
- `storage`: app-private workspace paths and encrypted secrets.
- `docs`: architecture, compatibility, security, and implementation status.

## Current implementation status

This is an actively developing codebase, not a finished Termux replacement. The repository now contains real implementations for project ZIP import, archive safety, workspace file boundaries, rootfs download verification/extraction, PRoot command construction, package-manager invocation, terminal emulator integration, process supervision, preview lifecycle, provider adapters, and approval-gated workspace tools. Linux bootstrap assets, PRoot binary distribution, first-boot wiring, provider/MCP configuration screens, and physical-device validation remain open work. See `docs/IMPLEMENTATION_STATUS.md` for the exact distinction between source code and verified user-facing capabilities.

## Build

Open the project in a current Android Studio installation with Android SDK Platform 35 installed, or build from a machine with the Android Gradle Plugin dependencies available.

The Android app module is `app`. See `docs/ARCHITECTURE.md` and `docs/ROADMAP.md` before implementing engine integrations.

## Security

See `docs/SECURITY.md`. TERJE must not execute AI-proposed commands silently. Shell execution requires a visible execution policy, bounded working directory, cancellation, and an auditable result.
