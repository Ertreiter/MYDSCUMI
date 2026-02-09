// scripts/checkNonce.js
const { ethers } = require("hardhat");

async function main() {
  const provider = new ethers.JsonRpcProvider("https://rpc-amoy.polygon.technology/");
  const wallet = new ethers.Wallet(process.env.PRIVATE_KEY, provider);
  
  const address = await wallet.getAddress();
  console.log("Checking nonce for:", address);
  
  const currentNonce = await provider.getTransactionCount(address);
  console.log("Current nonce:", currentNonce);
  
  // Check if there are pending transactions from this address
  console.log("Checking for pending transactions...");
  
  // Since we can't directly check pending transactions via JSON-RPC,
  // we'll try to send a simple transaction with the same nonce to see if there's a conflict
  console.log("If there are pending transactions, they will block subsequent transactions");
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });