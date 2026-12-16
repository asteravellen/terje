# TERJE Component Map

The current Android host is one Gradle application module. Kotlin package boundaries are established so high-coupling subsystems can later become independent Gradle modules without forcing premature module overhead.

| Package | Responsibility |
|---|---|
| core/model | Domain models and operation states |
| storage | App-private paths and encrypted credentials |
| linux | Linux rootfs contract and verified bootstrap metadata |
| engine/terminal | Termux-backed PTY session lifecycle and terminal client callbacks |
| engine/process | Bounded process execution primitives |
| runtime | Language runtime catalog |
| workspace | ZIP import safety and project stack detection |
| ai/provider | Provider contracts and OpenAI-compatible adapter |
| ai/agent | Planning coordinator and run states |
| ai/security | Tool registry and approval policy |
| mcp | MCP server configuration and capability model |

UI, process execution, provider networking, and credential storage must remain separate responsibilities.
