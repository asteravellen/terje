# TERJE Architecture

## Product boundary

TERJE is an Android application hosting a Linux userspace and developer tooling. Android remains the host OS; a Linux userspace does not replace the Android kernel.

## Planned layers

- **Android host:** lifecycle, permissions, storage access framework, notifications, foreground execution, Compose UI.
- **Linux environment:** private app data root, bootstrap installer, distro/package metadata, environment variables, filesystem layout.
- **Execution engine:** PTY sessions, process supervision, signals, resize handling, exit status, output streaming.
- **Developer tools:** archive import, project detection, language runtimes, dependency installers, editor, local HTTP preview.
- **AI orchestration:** provider adapters, model catalog, planner, tool registry, policy gate, approval UI, audit log.
- **MCP:** transport adapters, capability discovery, explicit trust and permission boundaries.
- **Persistence:** Room-backed project/session metadata and encrypted secret storage.

## Linux compatibility strategy

The first Linux target should be an unprivileged ARM64 userspace. Use a documented bootstrap source and pin its release/checksum. A PRoot-style compatibility layer may provide filesystem and syscall translation where required; it does not provide a separate kernel. Do not promise Docker, systemd, kernel modules, privileged mounts, or desktop GUI compatibility by default.

## Terminal contract

A terminal backend must expose:
- createSession(workingDirectory, environment)
- write(sessionId, bytes)
- resize(sessionId, columns, rows)
- signal(sessionId, signal)
- streamOutput(sessionId)
- awaitExit(sessionId)
- close(sessionId)

The UI must not emulate a terminal by printing canned output. A real terminal requires a PTY master/slave pair, a shell process attached to the slave, terminal dimensions, byte streams, and lifecycle handling.

## AI tool execution

AI providers return proposed tool calls. A local policy engine validates tool name, arguments, workspace boundary, risk class, and user approval before execution. Secrets must never be placed in prompts or logs.

## Network preview

Development servers bind to loopback by default. Port ownership, readiness checks, process termination, and Android cleartext/network policy must be handled explicitly.
