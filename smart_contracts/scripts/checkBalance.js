// scripts/checkBalance.js
const { ethers } = require("hardhat");

async function main() {
  // Get the deployer's address
  const [deployer] = await ethers.getSigners();
  console.log("Checking balance for account:", await deployer.getAddress());
  
  // Get the balance
  const balance = await deployer.provider.getBalance(await deployer.getAddress());
  console.log("Account balance:", ethers.formatEther(balance), "MATIC");
  
  // Estimate deployment costs for reference
  console.log("\nEstimated deployment costs:");
  console.log("- Deploying 3 contracts typically costs 0.05-0.2 MATIC on Amoy testnet");
  console.log("- You need at least 0.25 MATIC for a safe buffer");
  
  // Check if balance is sufficient
  const balanceInEther = parseFloat(ethers.formatEther(balance));
  if (balanceInEther < 0.1) {
    console.log("\n⚠️  WARNING: Balance is low. You may need more test tokens.");
    console.log("Please get test MATIC from: https://faucet.polygon.technology/");
  } else {
    console.log("\n✅ Balance appears sufficient for deployment.");
  }
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });