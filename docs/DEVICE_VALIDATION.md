# Device Validation Matrix

Do not mark platform capabilities complete based only on emulator success.

| Area | Required validation |
|---|---|
| Install/upgrade | Clean install, upgrade from previous version, interrupted update recovery |
| ABI | ARM64 primary; ARMv7 only if native artifacts are shipped for it |
| Android lifecycle | Activity recreation, process death, background/foreground transitions |
| Storage | App-private storage, SAF import/export, low-storage behavior |
| Terminal | Interactive input, PTY resize, Ctrl-C, exit status, long output, session cleanup |
| Linux userland | Bootstrap checksum, extraction, shell startup, package install/update |
| Networking | Loopback bind, port collision, readiness, stop server, offline behavior |
| Security | Malicious archive paths, oversized archives, command approval, secret redaction |
| Performance | Cold start, memory, CPU, battery, long-running process stability |

Record device model, Android version, ABI, app build, test procedure, and result for every run.
