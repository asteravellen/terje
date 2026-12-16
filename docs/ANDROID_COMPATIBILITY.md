# Android Compatibility

- Minimum SDK: API 26 (Android 8.0).
- ARM64 is the primary target. ARMv7 and x86_64 are included in initial native build filters but require device/emulator validation before release.
- Android remains the host kernel. A Linux userspace requires compatible binaries and a syscall/filesystem compatibility strategy.
- Android background execution is constrained. Long-running builds and servers need a user-visible foreground service and lifecycle handling.
- Shared storage must use the Storage Access Framework.
- Preview servers should bind to loopback unless the user explicitly enables network exposure.
- Docker, privileged mounts, systemd, kernel modules, CUDA, and desktop GUI compatibility are not baseline capabilities.
