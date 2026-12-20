# WW3 Wallet (Android SPV)

Self-custodial **SPV (Simplified Payment Verification)** Android wallet for **WW3 / Waya Wolf Coin V3 (WWC3)**.

Built in Kotlin & Jetpack Compose over the native C SPV core (`BRPeerManager`, `BRMerkleBlock`, `BRWallet`, `secp256k1`) adapted for **WWC3 Mainnet** (`HMQ1725` PoW/PoS, transaction `nTime`, Base58 `W...` addresses, P2P port `9952`).

## Release Beta 1

- **APK Download**: [`releases/WW3-Wallet-beta1.apk`](releases/WW3-Wallet-beta1.apk) (`v4.13.0`, Android 10+ / API 29+, `arm64-v8a` & `armeabi-v7a`)

## Features

- **Native SPV P2P Sync**: Connects directly to live WWC3 full nodes on port `9952` (`/canis-lupus/`), verifies `HMQ1725` PoW/PoS headers & merkle blocks from embedded chain checkpoints (`0`, `25`, `750000`, `780000`, `790000`, `797000`, `797800`), with HTTP block explorer fallback (`http://5.189.147.158:3030`).
- **Live SPV Terminal**: Real-time in-app console (`WALLET WW3` header `>_` button, live sync pill, and `ACCOUNT SETTINGS` → `Terminal SPV`) displaying connected peer sockets, protocol versions, ping latency, block heights, and native `BRPeer` / `BRPeerManager` logs.
- **WW3 Obsidian UI**: Dark/Light theme (`WALLET WW3`, `SEND WW3`, `TRANSACTION HISTORY`, `PIAȚĂ WW3`, `ACCOUNT SETTINGS`) with Romanian & English localization.
- **Security**:
  - 6-digit PIN protection
  - Android Fingerprint / Biometric unlock and send confirmation (`BiometricPrompt`)
  - Typed 12-word recovery phrase verification during wallet creation
  - Android Keystore encrypted key & seed storage

## Default WWC3 Nodes

- P2P Seeds (`:9952`): `161.97.124.118`, `95.146.94.117`, `194.103.107.14` (plus configurable Trusted Node IP/hostname in Settings)
- Explorer API: `http://5.189.147.158:3030`

## Building from Source

- **Requirements**: JDK 21, Android SDK 36 (`minSdk 29`, `targetSdk 36`), NDK `25.1.8937393`, CMake `3.22.1`.

```bash
./gradlew :app:assembleBrainwalletDebug -x detekt
./gradlew :app:assembleBrainwalletRelease -x detekt -x lintVitalBrainwalletRelease
```

## License

MIT — see [`LICENSE`](LICENSE). Based on open-source Breadwallet / Brainwallet SPV components.
