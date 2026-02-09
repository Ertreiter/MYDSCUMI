// scripts/deploy_chainlink_verifier.js
// Deploy the ChainlinkAttestationVerifier once you have a funded subscription
const { ethers } = require("hardhat");

async function main() {
    const [deployer] = await ethers.getSigners();
    console.log("Deploying ChainlinkAttestationVerifier with the account:", deployer.address);

    // --- CHAINLINK FUNCTIONS CONFIGURATION ---
    // Update these values with your actual Chainlink Functions subscription details
    const functionsRouterAddress = "0xbf05A92F3C8015a0E49F7c274475A122Ff07D6d7"; // Polygon Amoy Chainlink Functions Router
    const subscriptionId = 516; // YOUR_SUBSCRIPTION_ID - UPDATE THIS WITH YOUR ACTUAL SUBSCRIPTION ID
    const donIdStr = "fun-polygon-amoy-1"; // The DON ID for Polygon Amoy
    const donIdBytes32 = ethers.encodeBytes32String(donIdStr);
    const chainlinkFunctionsJobId = "0x0000000000000000000000000000000000000000000000000000000000000000"; // YOUR_JOB_ID_IN_BYTES32
    const requestPrice = ethers.parseUnits("0.1", 18); // Example: 0.1 LINK, in Juels

    // Verify that user has updated placeholder values
    if (chainlinkFunctionsJobId === "0x0000000000000000000000000000000000000000000000000000000000000000") {
        console.log("WARNING: Using placeholder job ID. You may proceed with deployment but will need to create and set a real job ID later.");
        console.log("You have provided Subscription ID: 516");
    }

    // Get the contract factory
    const ChainlinkAttestationVerifier = await ethers.getContractFactory("ChainlinkAttestationVerifier");

    // Deploy the Chainlink Attestation Verifier
    console.log("\nDeploying ChainlinkAttestationVerifier to Polygon Amoy testnet...");
    console.log("Using Router:", functionsRouterAddress);
    console.log("Using Subscription ID:", subscriptionId);
    console.log("Using DON ID:", donIdStr);
    
    const attestationVerifier = await ChainlinkAttestationVerifier.deploy(
        deployer.address, // owner
        functionsRouterAddress,
        subscriptionId,
        donIdBytes32,
        chainlinkFunctionsJobId,
        requestPrice
    );
    await attestationVerifier.waitForDeployment();
    console.log("ChainlinkAttestationVerifier deployed successfully to:", await attestationVerifier.getAddress());

    // --- DEPLOYMENT SUMMARY ---
    console.log("\n✅ ChainlinkAttestationVerifier deployment completed successfully!");
    console.log("====================================================");
    console.log("Deployed on Polygon Amoy:");
    console.log("- ChainlinkAttestationVerifier:", await attestationVerifier.getAddress());
    console.log("====================================================");

    console.log("\nNext Steps:");
    console.log("1. Link this verifier to your DSCUMIIdentity_v2 contract using setAttestationVerifier()");
    console.log("2. Ensure your Chainlink Functions subscription is funded with LINK tokens.");
    console.log("3. Create your off-chain JavaScript source code for verifying Android Key Attestation.");
    console.log("====================================================");
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });