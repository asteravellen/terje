# PRoot runtime build

TERJE packages an ARM64 PRoot executable and companion ELF loaders in the Android native library directory. This is necessary because Android restricts execution of newly downloaded binaries from writable app-data locations; the runtime binaries are extracted as native libraries at install time and launched as separate processes.

## Pinned source

- Repository: https://github.com/berilevi/proot-static
- Commit: `6f8ebfd8e24887dfba64c3f2d7d5fe9dc059b60e`
- Immediate PRoot upstream: https://github.com/termux/proot
- Original upstream: https://github.com/proot-me/PRoot
- Bundled talloc: 2.4.2

The pinned builder has a bundled talloc source tree and produces a static Android PRoot plus `loader` and optional `loader32`. PRoot is GPL-2.0-or-later. The combined PRoot executable selects the GPLv3 option, matching the statically linked talloc GPLv3 option. License texts are in `third_party/licenses/`.

## Build locally

Install Android NDK 28.2.13676358, Python 3, Git, Make, and binutils, then run:

```bash
bash scripts/build-proot.sh
```

The script fetches the exact pinned commit, builds for ARM64/API 26, verifies ELF machine headers, and places executable artifacts in:

```
app/src/main/jniLibs/arm64-v8a/
  libproot.so
  libproot-loader.so
  libproot-loader32.so  # when emitted by upstream build
```

Generated binaries are ignored by Git and rebuilt by Android CI. Do not replace the pinned source or check in arbitrary prebuilt PRoot binaries without updating provenance, checksums, license review, and release source availability.

## Runtime paths

At runtime TERJE resolves the executable and loaders from `ApplicationInfo.nativeLibraryDir`, then supplies `PROOT_LOADER`, `PROOT_LOADER_32`, and `PROOT_TMP_DIR`. Do not move the executable into the writable Linux rootfs or project workspace.
