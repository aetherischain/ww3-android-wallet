# Security Policy

WW3 Wallet is a self-custodial Android SPV wallet for Waya Wolf Coin V3 (`WWC3`). A security vulnerability can put users' funds or recovery phrases at direct risk, so please report security issues privately before any public disclosure.

## Reporting a Vulnerability

**Please do not open a public GitHub issue for security vulnerabilities.**

To report a vulnerability privately, please use GitHub Security Advisories on this repository:
`https://github.com/aetherischain/ww3-android-wallet/security/advisories/new`

When reporting, please include:
- A description of the vulnerability and its potential impact
- Steps to reproduce or a minimal proof of concept
- The affected version or commit hash and Android device / OS details
- Any suggested severity or remediation notes

## Scope

**In scope:**
- Key management, seed phrase generation/recovery, and Android Keystore usage
- Transaction construction, signing, and P2P broadcasting (`app/src/main/jni/core`, `app/src/main/jni/transition`)
- PIN and biometric authentication flows (`BiometricPrompt`)
- Native SPV block/header verification (`BRPeerManager`, `BRMerkleBlock`, `BRWallet`)

**Out of scope:**
- Vulnerabilities in third-party dependencies covered by their own upstream disclosure processes
- Attacks requiring physical access to an unlocked or rooted/compromised device
- Availability issues affecting external community nodes or the block explorer endpoint

## Supported Versions

| Version | Supported |
| ------- | :-------: |
| `WW3-Wallet-beta2` (`v4.14.0-beta2`, latest `main`) | Yes |
| Older builds | No |
