# Third-party notices

## Termux terminal libraries

TERJE uses the published `terminal-view` library from the Termux Android application project (version 0.118.0), which transitively provides `terminal-emulator`.

The upstream Termux application repository is GPLv3-only, but its license explicitly identifies the terminal emulator libraries as an Apache-2.0 exception. TERJE depends on those published libraries rather than copying the Termux application source. Preserve the upstream license and notices when packaging the dependency, and re-check the exact release's license before upgrading.

- Upstream: https://github.com/termux/termux-app
- Library publishing guidance: https://github.com/termux/termux-app/wiki/Termux-Libraries
- Version: 0.118.0
