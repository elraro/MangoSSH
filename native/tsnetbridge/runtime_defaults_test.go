// Copyright 2026 MangoSSH contributors.
// SPDX-License-Identifier: Apache-2.0

//go:build mangossh_versioncheck

package tsnetbridge

import (
	"crypto/rand"
	"crypto/rsa"
	"testing"
)

// TestSecureRuntimeDefaults fails when a GOPATH build silently inherits the
// oldest GODEBUG compatibility settings instead of the pinned Go defaults.
// The RSA minimum is one observable member of that set, which also covers TLS.
func TestSecureRuntimeDefaults(t *testing.T) {
	if _, err := rsa.GenerateKey(rand.Reader, 512); err == nil {
		t.Fatal("legacy GODEBUG defaults are active: a 512-bit RSA key was accepted")
	}
}
