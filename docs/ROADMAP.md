# TERJE Engineering Roadmap

This roadmap is capability-based. A milestone is complete only when implementation, automated tests, and device validation are recorded.

## Foundation
- [x] Android application module and Compose entry point.
- [x] Initial dark design tokens and navigation shell.
- [ ] Verify Gradle build on CI and a physical Android device.
- [ ] Add database, dependency injection, structured logging, crash reporting.

## Linux environment
- [ ] Select and document bootstrap distribution and licensing.
- [ ] Implement archive download, checksum verification, extraction, and atomic install.
- [ ] Implement app-private root filesystem and environment initialization.
- [ ] Implement package-manager invocation and repository configuration.
- [ ] Add recovery, update, uninstall, and disk-usage reporting.

## Terminal and processes
- [ ] Integrate a maintained terminal emulator view.
- [ ] Implement native PTY bridge for supported ABIs.
- [ ] Add session manager, resize, signals, exit codes, and scrollback.
- [ ] Add foreground service and Android lifecycle policy for long-running tasks.
- [ ] Test interactive shells, job control, Ctrl-C, resize, and process cleanup.

## Developer workflow
- [ ] ZIP import using Storage Access Framework.
- [ ] Safe archive extraction with traversal and zip-bomb protections.
- [ ] Project stack detection from manifests and lockfiles.
- [ ] Runtime installation and version selection.
- [ ] Dependency setup with explicit preview of commands.
- [ ] Local server manager, readiness probe, WebView/browser preview, port controls.
- [ ] File explorer and code editor.

## AI and integrations
- [ ] Provider adapter contract and streaming.
- [ ] API key storage backed by Android Keystore.
- [ ] Model discovery, provider health checks, token/cost tracking, fallback.
- [ ] Tool registry, permission policy, approval prompts, audit log.
- [ ] MCP client transports and per-server capability permissions.
- [ ] Project-aware context and bounded file access.

## Quality gates
- [ ] Unit tests for parsers, archive validation, policies, and process state.
- [ ] Integration tests for bootstrap and PTY.
- [ ] Device tests across Android versions and ARM64/ARMv7 where supported.
- [ ] Resource, battery, storage, and long-session stress tests.
- [ ] Release signing, SBOM, license notices, and reproducible build documentation.
