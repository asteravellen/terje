# Implementation Status

This document distinguishes committed source code from a validated end-user capability.

## Implemented source foundations
- Android application module, Jetpack Compose entry point, dark theme, and native navigation.
- Termux terminal-view/terminal-emulator integration, Kotlin terminal clients, session factory, and terminal pane. The maintained terminal library owns PTY creation, resizing, stream handling, and ANSI emulation.
- Bounded process execution with timeout, output caps, and explicit child environment.
- Long-running process supervision with bounded concurrency/history, strict argument/environment validation, and loopback preview process/readiness lifecycle.
- App-private project workspace, ZIP import UI, persistent project metadata, ZIP traversal/size guards, duplicate/collision rejection, and stack detection.
- Workspace file service with canonical path boundaries, bounded reads/writes, and symlink escape checks.
- Linux rootfs manifest model, HTTPS bootstrap downloader, SHA-256 verifier, gzip-tar extraction with traversal guards, and transactional installer.
- PRoot argument builder, APK package-manager adapter, and Linux terminal launcher contract.
- Alpine APK-backed runtime catalog for 22 initial toolchain entries (Python, Node.js/npm, Clang/LLVM, GCC/G++, Go, Rust/Cargo, Java runtime/compiler, Bash, PHP, Ruby, Lua, Perl, CMake, Make, Git, Ninja, pkgconf), runtime search, and runtime inspection primitive. Package installation is wired through the existing APK adapter; package availability and successful execution still require rootfs/device verification.
- Project setup planner and approval-gated PRoot command executor.
- OpenAI-compatible chat-completions adapter, provider registry, and protocol-aware provider catalog metadata.
- AI planning-only coordinator, workspace read/list/write tool handlers, tool registry, approval policy, and append-only audit log.
- MCP server/capability data models.
- Unit tests for project detection, ZIP extraction, tar extraction, bootstrap hashing, workspace file boundaries, process supervision, setup planning, tool approval, and preview endpoint validation.
- GitHub Actions workflow for Android unit tests and debug APK assembly.

## Not yet a completed end-user capability
- A reviewed, pinned Linux bootstrap release and a shipped PRoot executable for each supported ABI.
- Device-verified rootfs installation and first-boot setup.
- Terminal sessions cannot launch the Linux shell until the verified rootfs and PRoot executable are installed.
- Android foreground service for persistent sessions and process recovery after process death.
- Runtime installation, package repository selection, runtime version switching, and ABI coverage.
- Actual compiler/interpreter packaging and verification for the 500-language roadmap; all catalog-only entries remain planned.
- Full file explorer/editor UI and project-aware editor operations.
- Project setup screen, review UI, and end-to-end dependency installation against a real rootfs.
- Provider configuration UI, streaming, model discovery, native Anthropic/Gemini adapters, usage/cost accounting, and fallback.
- MCP transports, initialization, capability discovery, and per-tool consent.
- Agent planning-to-tool loop connected to a live provider, with approval UI, cancellation, and recovery.
- Physical-device, battery, storage, performance, and long-session stress validation.

## Latest CI evidence
- Run `49884160732` passed native ARM64 PRoot build, unit tests, debug APK assembly, and artifact upload on commit `9fdd9872e42fe30b05657109e01864ecde103448`.
- Subsequent process/archive hardening changes require a new green CI run before those changes are considered build-verified.
- CI success does not replace physical-device testing.

A source foundation is not a shipped capability. Do not mark items complete until CI and target-device validation pass.
