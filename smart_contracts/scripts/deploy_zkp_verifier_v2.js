// scripts/deploy_zkp_verifier_v2.js
// Deploys the updated Plonky3 ZKPVerifier contract

const hre = require("hardhat");

async function main() {
    console.log("Deploying updated ZKPVerifier with Plonky3 support...");

    // Deploy ZKPVerifier
    const ZKPVerifier = await hre.ethers.getContractFactory("ZKPVerifier");
    const zkpVerifier = await ZKPVerifier.deploy();
    await zkpVerifier.waitForDeployment();

    const zkpVerifierAddress = await zkpVerifier.getAddress();
    console.log(`ZKPVerifier deployed to: ${zkpVerifierAddress}`);

    // Deploy DSCUMIIdentityWithZKP with the new verifier
    const DSCUMIIdentityWithZKP = await hre.ethers.getContractFactory("DSCUMIIdentityWithZKP");
    const identityWithZKP = await DSCUMIIdentityWithZKP.deploy(zkpVerifierAddress);
    await identityWithZKP.waitForDeployment();

    const identityAddress = await identityWithZKP.getAddress();
    console.log(`DSCUMIIdentityWithZKP deployed to: ${identityAddress}`);

    console.log("\n========================================");
    console.log("Deployment complete!");
    console.log("========================================\n");
    console.log("Update these addresses in your local.properties:");
    console.log(`ZKP_VERIFIER_CONTRACT_ADDRESS=${zkpVerifierAddress}`);
    console.log(`ZKP_DSCUMI_CONTRACT_ADDRESS=${identityAddress}`);
    console.log("\nOr update in app/build.gradle.kts directly.");

    // Verify contracts on Polygonscan (optional)
    if (process.env.POLYGONSCAN_API_KEY) {
        console.log("\nVerifying contracts on Polygonscan...");
        try {
            await hre.run("verify:verify", {
                address: zkpVerifierAddress,
                constructorArguments: [],
            });

            await hre.run("verify:verify", {
                address: identityAddress,
                constructorArguments: [zkpVerifierAddress],
            });
            console.log("Contracts verified!");
        } catch (e) {
            console.log("Verification failed (may already be verified):", e.message);
        }
    }
}

main().catch((error) => {
    console.error(error);
    process.exitCode = 1;
});
