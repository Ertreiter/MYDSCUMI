# DSCUMI Deployment Guide

This guide provides detailed instructions for deploying the DSCUMI digital identity application on the Polygon testnet.

## Prerequisites

Before deploying, you'll need:

- **MetaMask Wallet**: Install the MetaMask browser extension
- **Polygon Testnet MATIC**: Get test tokens from the Amoy faucet
- **Infura Account**: For Polygon RPC access (or use Alchemy)
- **Node.js & npm**: For deploying smart contracts and running DApp
- **Android Studio**: For building and running the Android app

## 1. Setting Up Polygon Testnet

### Get Test Tokens

1. Go to the Amoy faucet: https://faucet.polygon.technology/
2. Connect your MetaMask wallet
3. Select Amoy testnet and request test tokens

### Configure RPC

1. Get an API key from Infura or Alchemy
2. Use the Amoy testnet endpoint:
   - Infura: `https://polygon-amoy.infura.io/v3/YOUR_PROJECT_ID`
   - Alchemy: `https://polygon-amoy.g.alchemy.com/v2/YOUR_API_KEY`

## 2. Deploy Smart Contracts

### Install Dependencies

```bash
# Navigate to the smart_contracts directory
cd smart_contracts

# Install Hardhat (if not already installed)
npm install --save-dev hardhat
```

### Configure Hardhat

Create a `hardhat.config.js` file:

```javascript
require("@nomicfoundation/hardhat-toolbox");

module.exports = {
  solidity: "0.8.19",
  networks: {
    amoy: {
      url: "YOUR_POLYGON_AMOY_RPC_URL",
      accounts: [`0x${process.env.PRIVATE_KEY}`] // Add your private key to .env file
    }
  }
};
```

### Compile Contracts

```bash
npx hardhat compile
```

### Deploy Contracts

```bash
# Create .env file with your private key
echo "PRIVATE_KEY=your_wallet_private_key" > .env

# Deploy to Amoy testnet
npx hardhat run scripts/deploy.js --network amoy
```

### Update Contract Addresses

After deployment, you'll receive contract addresses. Update them:

1. In `app/src/main/java/com/example/mydscumi/data/blockchain/PolygonBlockchainService.kt`:
   ```kotlin
   private const val CONTRACT_ADDRESS = "YOUR_DEPLOYED_CONTRACT_ADDRESS"
   ```

2. In `dapp/index.html`:
   ```javascript
   const contractAddress = "YOUR_DEPLOYED_CONTRACT_ADDRESS";
   ```

## 3. Build Android App

### Update Configuration

1. Open `app/src/main/java/com/example/mydscumi/DSCUMIApplication.kt`
2. Update the RPC URL:
   ```kotlin
   val infuraUrl = "YOUR_POLYGON_AMOY_RPC_URL"
   ```

### Build and Run

1. Open the project in Android Studio
2. Connect an Android device or start an emulator
3. Build the project (Build > Make Project)
4. Run the app (Shift + F10 on Windows/Linux, Control + R on macOS)

## 4. Deploy DApp

### Setup

```bash
# Navigate to the DApp directory
cd dapp

# Install dependencies
npm install
```

### Update Contract Address

1. Edit `dapp/index.html`
2. Update the `contractAddress` variable with your deployed contract address

### Serve DApp

```bash
# Option 1: Use npm script
npm run start

# Option 2: Use serve package directly
npx serve .
```

The DApp will be available at `http://localhost:3000` (or another port if 3000 is taken).

## 5. Complete Integration Test

1. **Register Identity**:
   - Open the Android app
   - Use fingerprint authentication to register a new identity
   - Verify the transaction completes on Polygon Amoy

2. **Verify Identity**:
   - Open the DApp in a browser
   - Connect MetaMask to Amoy testnet
   - Enter the wallet address from the Android app
   - Verify the identity data appears correctly

3. **Cross-Device Verification**:
   - On another device, install the Android app
   - Use the same biometric data to verify the existing identity
   - Confirm the identity is recognized across devices

## Security Considerations

### Production Deployments

- **Audit Contracts**: Have the smart contracts audited by a security firm
- **Multi-sig Wallets**: Use multi-sig wallets for contract ownership
- **Upgrade Mechanisms**: Implement proxy patterns for upgradable contracts
- **Rate Limiting**: Add rate limiting to prevent spam
- **Private Key Security**: Never store private keys in source code

### ZKP Implementation

- The current ZKP implementation is a simulation
- For production, integrate with a proven ZKP library
- Consider zk-SNARKs or zk-STARKs for better efficiency
- Implement proper key management for ZKP parameters

## Troubleshooting

### Common Issues

1. **Insufficient Balance**:
   - Ensure your wallet has MATIC tokens for gas fees
   - Amoy faucet: https://faucet.polygon.technology/

2. **Contract Not Found**:
   - Verify all contract addresses are correctly updated
   - Check network matches (Amoy testnet)

3. **Biometric Authentication Not Working**:
   - Ensure device has fingerprint scanner
   - Check app permissions in Settings > Apps > DSCUMI > Permissions

4. **Connection Issues**:
   - Verify RPC URL is correct
   - Check internet connection
   - Ensure MetaMask is connected to Amoy network

## Updating Smart Contracts

If you need to deploy updated contracts:

1. Make changes to Solidity files
2. Verify the changes work in a local Hardhat environment
3. Deploy new contracts (note the new addresses)
4. Update all references in the Android app and DApp
5. Update the contract addresses in the UI

## Maintenance

### Monitoring

- Monitor contract events using Polygon Explorer
- Track transaction success rates
- Monitor user registration and verification patterns

### Updates

- Keep dependencies updated (Web3j, Android libraries)
- Regularly audit smart contracts
- Update ZKP implementation as better libraries become available

Your DSCUMI application is now ready for deployment and testing on the Polygon testnet!