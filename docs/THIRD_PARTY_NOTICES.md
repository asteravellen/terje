# Third-party notices

## Termux terminal libraries

TERJE uses the published `terminal-view` library from the Termux Android application project (version 0.118.0), which transitively provides `terminal-emulator`.

The upstream Termux application repository is GPLv3-only, but its license explicitly identifies the terminal emulator libraries as an Apache-2.0 exception. TERJE depends on those published libraries rather than copying the Termux application source. Preserve the upstream license and notices when packaging the dependency, and re-check the exact release's license before upgrading.

- Upstream: https://github.com/termux/termux-app
- Library publishing guidance: https://github.com/termux/termux-app/wiki/Termux-Libraries
- Version: 0.118.0


## PRoot Android runtime

TERJE builds an ARM64 PRoot executable and its ELF loaders from the pinned source revision `berilevi/proot-static@6f8ebfd8e24887dfba64c3f2d7d5fe9dc059b60e`. That repository is a Termux-patched PRoot source tree and includes talloc 2.4.2.

- PRoot is licensed under GNU GPL version 2 or (at the recipient's option) any later version. This build selects GPLv3.
- The statically linked talloc component is available under GPLv3 and LGPLv3; this build selects the GPLv3 option for the combined PRoot executable.
- Full license texts are kept in `third_party/licenses/PROOT-COPYING`, `third_party/licenses/TALLOC-COPYING-GPL-3`, and `third_party/licenses/TALLOC-COPYING-LGPL-3`.
- Build source and provenance: https://github.com/berilevi/proot-static/tree/6f8ebfd8e24887dfba64c3f2d7d5fe9dc059b60e
- Build entry point: `scripts/build-proot.sh`.

PRoot and its loaders are independent executable processes, not JNI-linked into TERJE. Keep the pinned source available with releases and provide the corresponding source and license notices required by GPLv3. Re-review the dependency and license chain before changing the pinned revision.
