// scripts/deploy_v2.js
// This script deploys the new DSCUMIIdentity_v2 and its accompanying ChainlinkAttestationVerifier.
const { ethers } = require("hardhat");

async function main() {
    const [deployer] = await ethers.getSigners();
    console.log("Deploying contracts with the account:", deployer.address);

    // --- USER-CONFIGURABLE CHAINLINK FUNCTIONS PARAMETERS ---
    // Please update these values based on your Chainlink Functions setup on Polygon Amoy.
    // You can find these details in your Chainlink Functions subscription dashboard.
    // IMPORTANT: You need to set up a Chainlink Functions subscription first
    // Go to https://functions.chain.link/ to create a subscription on Polygon Amoy
    // Fund it with LINK tokens, and get your subscription ID
    const functionsRouterAddress = "0x6E2dc0F9DBbD013ee983d4EC65D5BD9AB0d977AD"; // Polygon Amoy Router
    const subscriptionId = 516; // YOUR_SUBSCRIPTION_ID - UPDATE THIS WITH YOUR ACTUAL SUBSCRIPTION ID
    const donIdStr = "fun-polygon-amoy-1"; // The DON ID for Polygon Amoy
    const donIdBytes32 = ethers.encodeBytes32String(donIdStr);
    // The job ID should be in bytes32 format; 516 would become:
    const chainlinkFunctionsJobId = "0x0000000000000000000000000000000000000000000000000000000000000204"; // Hex representation of 516
    const requestPrice = ethers.parseUnits("0.1", 18); // Example: 0.1 LINK, in Juels

    // Verify user has updated placeholder values
    if (subscriptionId === 516 ||
        (subscriptionId === 0 ||
        chainlinkFunctionsJobId === "0x0000000000000000000000000000000000000000000000000000000000000204")) {
        console.log("WARNING: Using placeholder values for Chainlink Functions. Update subscriptionId and job ID before production.");
        // For now, continue with deployment but warn user
    }

    // Get the contract factories
    const DSCUMIIdentity_v2 = await ethers.getContractFactory("DSCUMIIdentity_v2");
    const ChainlinkAttestationVerifier = await ethers.getContractFactory("ChainlinkAttestationVerifier");
  
    // 1. Deploy the main identity contract (v2)
    console.log("\nDeploying DSCUMIIdentity_v2 to Polygon Amoy testnet...");
    const identityContract = await DSCUMIIdentity_v2.deploy(deployer.address);
    await identityContract.waitForDeployment();
    console.log("DSCUMIIdentity_v2 deployed successfully to:", await identityContract.getAddress());

    // 2. Deploy the Chainlink Attestation Verifier
    console.log("\nDeploying ChainlinkAttestationVerifier to Polygon Amoy testnet...");
    const attestationVerifier = await ChainlinkAttestationVerifier.deploy(
        deployer.address,
        functionsRouterAddress,
        subscriptionId,
        donIdBytes32,
        chainlinkFunctionsJobId,
        requestPrice
    );
    await attestationVerifier.waitForDeployment();
    console.log("ChainlinkAttestationVerifier deployed successfully to:", await attestationVerifier.getAddress());

    // 3. Link the Identity contract to the Verifier contract
    console.log("\nSetting the attestation verifier on the DSCUMIIdentity_v2 contract...");
    const tx = await identityContract.setAttestationVerifier(await attestationVerifier.getAddress());
    await tx.wait();
    console.log("Attestation verifier set successfully.");
    
    // --- DEPLOYMENT SUMMARY ---
    console.log("\n✅ Deployment and setup completed successfully!");
    console.log("====================================================");
    console.log("NEW Deployed Contracts on Polygon Amoy:");
    console.log("- DSCUMIIdentity_v2:", await identityContract.getAddress());
    console.log("- ChainlinkAttestationVerifier:", await attestationVerifier.getAddress());
    console.log("\nEXISTING Contract to continue using:");
    console.log("- DSCUMICommunityNFT:", "0x823C7de79b09738b3AC04e31A7afB61F9d94EA55"); // From your gradle file
    console.log("====================================================");

    console.log("\n🚨 IMPORTANT NEXT STEPS 🚨");
    console.log("1. Update your Android app's `local.properties` or `build.gradle.kts` with the new `DSCUMIIdentity_v2` address:");
    console.log(`   DSCUMI_CONTRACT_ADDRESS=${await identityContract.getAddress()}`);
    console.log("2. Ensure your Chainlink Functions subscription is funded with LINK tokens.");
    console.log("3. Create your off-chain JavaScript source code for verifying Android Key Attestation and use its Job ID in this script.");
    console.log("====================================================");
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });
