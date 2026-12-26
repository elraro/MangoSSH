#!/usr/bin/env bash
# Shared, reproducible identity for the embedded Tailscale release.
_MANGOSSH_TSNET_LIB_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=tools/lib/toolchains.sh
source "$_MANGOSSH_TSNET_LIB_DIR/toolchains.sh"
# gomobile binds in GOPATH mode, where Go has no go.mod version and falls back to
# its oldest GODEBUG defaults (SHA-1 TLS signatures, RSA keys below 1024 bits, no
# ML-KEM). An empty default restores the pinned toolchain's own secure settings.
TAILSCALE_LDFLAGS="-X runtime.godebugDefault= -X tailscale.com/version.longStamp=${TAILSCALE_VERSION#v} -X tailscale.com/version.shortStamp=${TAILSCALE_VERSION#v} -X tailscale.com/version.gitCommitStamp=$TAILSCALE_COMMIT"
