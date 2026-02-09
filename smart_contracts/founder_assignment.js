// founder_assignment.js
const { ethers } = require("ethers");

// Load environment variables
require('dotenv').config();

async function assignFounder() {
    try {
        // Use the RPC URL from hardhat config
        const provider = new ethers.JsonRpcProvider("https://polygon-amoy-bor-rpc.publicnode.com");
        
        // Get the private key from environment
        const privateKey = process.env.PRIVATE_KEY.startsWith('0x') ? process.env.PRIVATE_KEY : '0x' + process.env.PRIVATE_KEY;
        const wallet = new ethers.Wallet(privateKey, provider);
        
        console.log("Using wallet address:", wallet.address);
        
        // DSCUMICommunityNFT contract ABI (abbreviated for founder function)
        const communityNFTABI = [
            {
                "inputs": [
                    { "internalType": "address", "name": "to", "type": "address" },
                    { "internalType": "string", "name": "name", "type": "string" },
                    { "internalType": "uint256", "name": "periodJoined", "type": "uint256" }
                ],
                "name": "mintFounderNFT",
                "outputs": [
                    { "internalType": "uint256", "name": "", "type": "uint256" }
                ],
                "stateMutability": "nonpayable",
                "type": "function"
            }
        ];
        
        // Create contract instance
        const communityNFTContract = new ethers.Contract(
            "0x823C7de79b09738b3AC04e31A7afB61F9d94EA55", 
            communityNFTABI, 
            wallet
        );
        
        // Prepare parameters
        const name = "Muh. Rafianto"; // Your name
        const periodJoined = Math.floor(Date.now() / 1000); // Current timestamp in seconds
        
        console.log("Attempting to assign founder...");
        console.log("Parameters:");
        console.log("- Name:", name);
        console.log("- Period Joined:", new Date(periodJoined * 1000).toISOString());
        
        // Call the mintFounderNFT function
        const tx = await communityNFTContract.mintFounderNFT(
            wallet.address, // The to address (the founder)
            name, // Founder's name
            periodJoined // Period joined as timestamp
        );
        
        console.log("Transaction sent:", tx.hash);
        console.log("Waiting for confirmation...");
        
        // Wait for the transaction to be mined
        const receipt = await tx.wait();
        
        console.log("Transaction confirmed!");
        console.log("Transaction Hash:", receipt.hash);
        console.log("Successfully assigned you as the Founder!");
        console.log("You now have founder privileges in the DSCUMI system.");
        
    } catch (error) {
        console.error("Error assigning founder:", error);
        if (error.reason) {
            console.error("Error reason:", error.reason);
        }
    }
}

// Run the assignment function
assignFounder();