// scripts/clearNonce.js
const { ethers } = require("hardhat");

async function main() {
  const [deployer] = await ethers.getSigners();
  const deployerAddress = await deployer.getAddress();
  
  console.log("Deployer address:", deployerAddress);
  
  // Get the current nonce
  const currentNonce = await deployer.provider.getTransactionCount(deployerAddress, "latest");
  console.log("Current nonce:", currentNonce);
  
  // Send a simple 0 ETH transaction to clear the pending transaction
  console.log("Sending a simple transaction to clear the nonce...");
  
  const clearTx = await deployer.sendTransaction({
    to: deployerAddress, // Send to self
    value: 0,            // Send 0 ETH
    gasLimit: 21000,     // Standard gas limit for simple transfers
    gasPrice: ethers.parseUnits('55', 'gwei'), // Higher than the minimum requirement
    nonce: currentNonce, // Use the current nonce
  });
  
  console.log("Transaction sent:", clearTx.hash);
  console.log("Waiting for confirmation...");
  
  const receipt = await clearTx.wait();
  console.log("Transaction confirmed:", receipt.hash);
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });