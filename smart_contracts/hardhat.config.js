// hardhat.config.js
require("@nomicfoundation/hardhat-toolbox");
require("@nomicfoundation/hardhat-verify");
require("dotenv").config();

/** @type import('hardhat/config').HardhatUserConfig */
module.exports = {
  solidity: {
    version: "0.8.19",
    settings: {
      optimizer: {
        enabled: true,
        runs: 200
      }
    }
  },
  networks: {
    amoy: {
      // Using a reliable public RPC endpoint 
      url: "https://polygon-amoy.drpc.org",
      accounts: [process.env.PRIVATE_KEY.startsWith('0x') ? process.env.PRIVATE_KEY : '0x' + process.env.PRIVATE_KEY],
      timeout: 600000, // Increased timeout to 10 minutes
      gasPrice: 50000000000, // 50 gwei (standard)
      maxPriorityFeePerGas: 2500000000, // 2.5 gwei
      maxFeePerGas: 100000000000, // 100 gwei
    },
    polygonAmoy_backup: {
      // Using a backup public RPC
      url: "https://polygon-amoy-bor-rpc.publicnode.com",
      accounts: [process.env.PRIVATE_KEY.startsWith('0x') ? process.env.PRIVATE_KEY : '0x' + process.env.PRIVATE_KEY],
      timeout: 600000, // Increased timeout to 10 minutes
      gasPrice: 50000000000, // 50 gwei
      maxPriorityFeePerGas: 2500000000, // 2.5 gwei
      maxFeePerGas: 100000000000, // 100 gwei
    },
    localhost: {
      url: "http://127.0.0.1:8545"
    }
  },
  gasReporter: {
    enabled: true,
    currency: 'USD',
    gasPrice: 30
  },
  etherscan: {
    apiKey: process.env.POLYGONSCAN_API_KEY, // For contract verification if needed
    customChains: [
      {
        network: "amoy",
        chainId: 80002,
        urls: {
          apiURL: "https://api-amoy.polygonscan.com/api",
          browserURL: "https://amoy.polygonscan.com"
        }
      }
    ]
  }
};
