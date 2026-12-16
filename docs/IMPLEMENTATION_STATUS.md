# Implementation Status

This document distinguishes committed source code from a validated end-user capability.

## Implemented source foundations
- Android application module, Jetpack Compose entry point, dark theme, and native navigation.
- Native C++ PTY bridge source, Kotlin JNI wrapper, terminal session manager, and child-process cleanup.
- Bounded process execution with timeout, output caps, and an explicit child environment.
- App-private project workspace, ZIP import UI, persistent project metadata, ZIP traversal/size guards, and stack detection.
- Workspace file service with canonical path boundaries, bounded reads/writes, and symlink escape checks.
- Linux rootfs manifest model, HTTPS bootstrap downloader, SHA-256 verifier, gzip-tar extraction with traversal guards, and transactional installer.
- PRoot argument builder and APK package-manager command adapter.
- Language runtime catalog and runtime inspection primitive.
- OpenAI-compatible chat-completions adapter, provider registry, and protocol-aware provider catalog metadata.
- AI planning-only coordinator, tool registry, risk policy, and append-only execution audit log.
- MCP server/capability data models.
- Loopback-only preview endpoint and port probe.
- Unit tests for project detection, ZIP extraction, tar extraction, bootstrap hashing, workspace file boundaries, tool approval policy, and preview endpoint validation.
- GitHub Actions workflow for Android unit tests and debug APK assembly.

## Not yet a completed end-user capability
- A reviewed, pinned Linux bootstrap release and a shipped PRoot executable for each supported ABI.
- Device-verified rootfs installation and first-boot setup.
- Interactive terminal emulator UI, terminal escape-sequence rendering, job control, and verified PTY behavior on Android devices.
- Android foreground service for persistent sessions and process recovery after process death.
- Runtime installation, package repository selection, runtime version switching, and ABI coverage.
- Full file explorer/editor UI and project-aware editor operations.
- Project setup planner that safely installs dependencies and runs stack-specific scripts.
- Managed local server start/stop/readiness lifecycle and live preview UI.
- Provider configuration UI, streaming, model discovery, native Anthropic/Gemini adapters, usage/cost accounting, and fallback.
- MCP transports, initialization, capability discovery, and per-tool consent.
- Agent execution loop with real tool handlers, approvals, cancellation, and recovery.
- Physical-device, battery, storage, performance, and long-session stress validation.

A source foundation is not a shipped capability. Do not mark items complete until CI and target-device validation pass.
