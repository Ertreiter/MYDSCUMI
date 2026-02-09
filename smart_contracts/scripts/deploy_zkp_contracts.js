// scripts/deploy_zkp_contracts.js
// Deploy ZKP contracts for DSCUMI system
const { ethers } = require("hardhat");

async function main() {
    const [deployer] = await ethers.getSigners();
    console.log("Deploying ZKP contracts with the account:", deployer.address);

    // Get the contract factories
    const ZKPVerifier = await ethers.getContractFactory("ZKPVerifier");
    const DSCUMIIdentityWithZKP = await ethers.getContractFactory("DSCUMIIdentityWithZKP");

    // Deploy the ZKP Verifier first
    console.log("Deploying ZKPVerifier to Polygon Amoy testnet...");
    const zkpVerifier = await ZKPVerifier.deploy();
    await zkpVerifier.waitForDeployment();
    console.log("ZKPVerifier deployed successfully to:", await zkpVerifier.getAddress());

    // Deploy the main identity contract with ZKP, linking to the ZKP verifier
    console.log("\nDeploying DSCUMIIdentityWithZKP to Polygon Amoy testnet...");
    const identityContractWithZKP = await DSCUMIIdentityWithZKP.deploy(await zkpVerifier.getAddress());
    await identityContractWithZKP.waitForDeployment();
    console.log("DSCUMIIdentityWithZKP deployed successfully to:", await identityContractWithZKP.getAddress());

    // --- DEPLOYMENT SUMMARY ---
    console.log("\n✅ ZKP Contracts Deployment completed successfully!");
    console.log("====================================================");
    console.log("NEW Deployed ZKP Contracts on Polygon Amoy:");
    console.log("- ZKPVerifier:", await zkpVerifier.getAddress());
    console.log("- DSCUMIIdentityWithZKP:", await identityContractWithZKP.getAddress());
    console.log("\nEXISTING Contracts (to continue using):");
    console.log("- DSCUMIIdentity_v2:", "0xF03391dE66F5EAe9a4A53350E480fB0310C5b43b"); // The one we deployed earlier
    console.log("- DSCUMICommunityNFT:", "0x823C7de79b09738b3AC04e31A7afB61F9d94EA55");
    console.log("====================================================");

    console.log("\nNext Steps:");
    console.log("1. Update your Android app to use the new ZKP-enabled identity contract");
    console.log("2. Integrate mobile ZKP library with fingerprint scanner");
    console.log("3. Connect with MetaMask wallet for registration and verification");
    console.log("====================================================");
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });