# DSCUMI - Digital Student Community Identity System

## Project Overview
DSCUMI is a comprehensive digital identity system for the Developer Student Club at Universitas Muslim Indonesia, combining biometric verification, Zero-Knowledge Proofs (ZKP), blockchain technology, and NFT-based community membership.

## Core Features
- **Hardware-backed Identity Verification**: Uses Android Keystore for secure biometric key generation
- **Zero-Knowledge Proof Integration**: ZKP-based verification without revealing biometric data
- **Blockchain-based Identity**: Smart contracts on Polygon Amoy testnet for identity management
- **NFT Community Tiers**: Membership system with role-based access (Member, Core Team, Co-Leader, Leader, Founder)
- **Wallet Integration**: Metamask support for user authentication
- **Cross-Device Recognition**: Ability to verify identity across different devices

## Deployed Smart Contracts (Polygon Amoy Testnet)

### Identity Contracts
- **DSCUMIIdentityWithZKP**: `0x844a139660F1BAB8697Ff4F30a9bAD81E677F416`
  - Enables ZKP-based identity registration and verification
  - Links to ZKPVerifier for biometric proof verification

- **ZKPVerifier**: `0xFBe733e0aBbf724011700e222DfA41b0f63620fD`
  - Verifies Zero-Knowledge Proofs for biometric authentication

- **DSCUMIIdentity_v2**: `0xF03391dE66F5EAe9a4A53350E480fB0310C5b43b`
  - Supports hardware-backed identity verification with future Chainlink Functions integration

### Community Contract
- **DSCUMICommunityNFT**: `0x823C7de79b09738b3AC04e31A7afB61F9d94EA55`
  - Manages community membership tiers and NFT minting

## Architecture Components

### Android App Features
- Fingerprint biometric authentication
- Metamask wallet integration
- ZKP generation for identity proof
- Cross-device identity recognition
- Community membership management
- Hardware-backed key attestation

### Security Features
- Biometric data never stored or transmitted
- Zero-Knowledge Proofs for privacy-preserving verification
- Hardware-backed key generation with Android Keystore
- On-chain identity verification
- Chainlink Functions for secure off-chain verification (future)

## Project Structure
```
├── app/                    # Android application
│   ├── src/main/java/com/example/mydscumi/
│   │   ├── data/          # Data models, repositories, services
│   │   ├── ui/            # Compose UI components
│   │   ├── utils/         # Utility classes
│   │   └── ...
│   └── build.gradle.kts   # Configuration with deployed contract addresses
├── smart_contracts/       # Solidity smart contracts
│   ├── contracts/         # DSCUMI identity contracts
│   ├── scripts/           # Deployment scripts
│   └── ...
└── README.md
```

## Current Status
- ✅ Smart contracts deployed and operational on Polygon Amoy
- ✅ Android app builds successfully with all contract integrations
- ✅ Biometric authentication with ZKP functionality
- ✅ Wallet integration with Metamask
- ✅ NFT-based community system
- 🔧 Chainlink Functions integration (requires subscription setup)

## Quick Start
1. Install the Android app on a device with fingerprint scanner
2. Connect your Metamask wallet
3. Register your identity using fingerprint biometrics
4. Participate in the community with NFT-based membership tiers

## Future Enhancements
- Complete Chainlink Functions integration for enhanced hardware attestation
- Advanced ZKP circuit implementation (Plonky3)
- Cross-chain identity verification
- Enhanced privacy features