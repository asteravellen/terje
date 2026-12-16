# TERJE Security Model

## Threat model

Inputs from imported archives, project scripts, package metadata, MCP servers, model outputs, and remote provider responses are untrusted.

## Required controls

- Keep projects in app-private storage unless the user explicitly chooses shared storage.
- Reject archive entries that escape the extraction root; enforce entry-count, expanded-size, and compression-ratio limits.
- Do not run package lifecycle scripts or project setup commands without a clear execution preview and user authorization.
- Run AI-proposed commands through an allowlisted tool interface and policy engine; never concatenate model text into a shell command as an authorization mechanism.
- Enforce working-directory boundaries and reject path traversal.
- Store API credentials using Android Keystore-backed encryption; redact secrets from logs and crash reports.
- Use TLS for provider and bootstrap downloads; verify pinned checksums/signatures where published.
- Bind preview servers to loopback by default and make network exposure an explicit user action.
- Provide cancellation, timeouts, output limits, and process cleanup.
- Record security-relevant execution events without recording secret values.

## Non-goals

The app must not claim that PRoot is a security boundary equivalent to a VM or container. Android app sandboxing remains the primary host boundary.
