# Implementation Status

This file distinguishes committed source from validated product capability.

## Source currently present
- Android application module and Compose shell.
- Initial dark theme and navigation.
- Native C++ PTY bridge source and Kotlin JNI wrapper.
- Terminal session manager source.
- Bounded process execution primitive.
- App-private workspace model, ZIP extraction guards, project stack detector.
- Linux environment interface and SHA-256 bootstrap verifier.
- Runtime catalog.
- OpenAI-compatible synchronous chat adapter and provider registry.
- AI planning-only coordinator.
- Agent tool registry and approval policy model.
- MCP server/capability data models.
- Encrypted provider secret store.
- Unit tests for project detection, archive traversal, tool policy, and bootstrap hashing.
- GitHub Actions Android build workflow.

## Not yet a completed capability
- Linux root filesystem download, extraction, configuration, and package manager.
- A complete interactive terminal emulator UI, shell integration, job control, and PTY device validation.
- Background process service and process recovery after Android process death.
- Runtime installation and version switching.
- ZIP import UI, editor, project explorer, and project setup execution.
- Local server lifecycle and preview UI.
- Streaming provider responses, model discovery, provider-specific adapters, token/cost accounting, and fallback.
- MCP transport/client, discovery, authentication, and permission UI.
- Agent tool execution loop and approval UI.
- Physical-device performance, stress, and security validation.

Do not move items into the completed list until automated tests and device validation pass.
