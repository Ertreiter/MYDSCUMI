// scripts/deploy.js
const { ethers } = require("hardhat");

async function main() {
    // Get the contract factories
    const ZKPVerifier = await ethers.getContractFactory("ZKPVerifier");
    const DSCUMIIdentityWithZKP = await ethers.getContractFactory("DSCUMIIdentityWithZKP");
    const DSCUMICommunityNFT = await ethers.getContractFactory("DSCUMICommunityNFT");
  
    // Deploy the ZKP Verifier first
    console.log("Deploying ZKPVerifier to Polygon Amoy testnet...");
    console.log("Transaction pending, this may take 1-3 minutes...");
    const zkpVerifier = await ZKPVerifier.deploy();
    console.log("Transaction sent, waiting for confirmation...");
    await zkpVerifier.deploymentTransaction().wait(); // Wait for deployment confirmation
    console.log("ZKPVerifier deployed successfully to:", zkpVerifier.target);
  
    // Deploy the main identity contract with ZKP, linking to the ZKP verifier
    console.log("\nDeploying DSCUMIIdentityWithZKP to Polygon Amoy testnet...");
    console.log("Transaction pending, this may take 1-3 minutes...");
    const identityContract = await DSCUMIIdentityWithZKP.deploy(zkpVerifier.target);
    console.log("Transaction sent, waiting for confirmation...");
    await identityContract.deploymentTransaction().wait(); // Wait for deployment confirmation
    console.log("DSCUMIIdentityWithZKP deployed successfully to:", identityContract.target);
    
    // Deploy the Community NFT contract
    console.log("\nDeploying DSCUMICommunityNFT to Polygon Amoy testnet...");
    console.log("Transaction pending, this may take 1-3 minutes...");
    const communityNFTContract = await DSCUMICommunityNFT.deploy(); // No parameters needed for the updated constructor
    console.log("Transaction sent, waiting for confirmation...");
    await communityNFTContract.deploymentTransaction().wait(); // Wait for deployment confirmation
    console.log("DSCUMICommunityNFT deployed successfully to:", communityNFTContract.target);
  
    // After deployment, assign the Founder (only needs to be done once)
    console.log("\nDeployer address:", await ethers.provider.getSigner().getAddress());
    
    // Note: In a real deployment, you would call mintFounderNFT with the founder's details
    // For this example, we're just logging what would need to be done
    console.log("\nAfter deployment, the contract owner needs to call mintFounderNFT() function");
    console.log("with the founder's name and details to assign the Founder tier.");
    console.log("This can only be done once and gives the founder special privileges.");
  
    console.log("\nDeployment completed successfully on Polygon Amoy testnet!");
    console.log("ZKPVerifier deployed to:", zkpVerifier.target);
    console.log("DSCUMIIdentityWithZKP deployed to:", identityContract.target);
    console.log("DSCUMICommunityNFT deployed to:", communityNFTContract.target);
    console.log("\nPlease update the CONTRACT_ADDRESSES in your Android app:");
    console.log("- Identity Contract Address:", identityContract.target);
    console.log("- Community NFT Contract Address:", communityNFTContract.target);
    console.log("\nNext steps:");
    console.log("1. Assign the Founder tier using mintFounderNFT function");
    console.log("2. Update your application with the new contract addresses");
}

main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });