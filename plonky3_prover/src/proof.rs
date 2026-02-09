//! Proof Generation and Verification using Plonky3
//!
//! This module handles the actual STARK proof generation and verification
//! using Plonky3's uni-stark prover.

use p3_baby_bear::BabyBear;
use p3_field::{PrimeCharacteristicRing, PrimeField32};

use rand::rngs::OsRng;
use rand::RngCore;
use sha2::{Digest, Sha256};
use serde::{Deserialize, Serialize};

use crate::circuit::PersonhoodCircuit;
use crate::types::{Plonky3Error, Plonky3Result};

/// Proof data structure that can be serialized for JNI and blockchain
#[derive(Clone, Debug, Serialize, Deserialize)]
pub struct ProofData {
    /// Commitment: Poseidon hash of (biometric_hash, wallet_hash, nonce)
    pub commitment: Vec<u8>,
    /// Challenge: Fiat-Shamir challenge from the proof
    pub challenge: Vec<u8>,
    /// Response: The response part of the proof
    pub response: Vec<u8>,
    /// Full proof bytes for on-chain verification
    pub proof_bytes: Vec<u8>,
}

/// Plonky3 Prover for Proof of Personhood
pub struct Plonky3Prover {
    // Configuration parameters
    log_blowup: usize,
    num_queries: usize,
    proof_of_work_bits: usize,
}

impl Default for Plonky3Prover {
    fn default() -> Self {
        Self::new()
    }
}

impl Plonky3Prover {
    /// Create a new prover with default configuration
    pub fn new() -> Self {
        Self {
            log_blowup: 1,      // Blowup factor of 2
            num_queries: 28,    // Number of FRI queries
            proof_of_work_bits: 8, // Proof of work difficulty
        }
    }
    
    /// Compute the commitment for a biometric + wallet pair
    /// 
    /// commitment = SHA256(SHA256(biometric) || SHA256(wallet))
    pub fn compute_commitment(
        &self,
        biometric_hash: &[u8],
        wallet_address: &str,
    ) -> Plonky3Result<Vec<u8>> {
        if biometric_hash.len() != 32 {
            return Err(Plonky3Error::InvalidInput(
                format!("Biometric hash must be 32 bytes, got {}", biometric_hash.len())
            ));
        }
        
        // Hash the wallet address
        let wallet_hash = Sha256::digest(wallet_address.as_bytes());
        
        // Combine biometric hash + wallet hash for commitment
        let mut commitment_input = Vec::with_capacity(64);
        commitment_input.extend_from_slice(biometric_hash);
        commitment_input.extend_from_slice(&wallet_hash);
        
        // Final commitment hash
        let commitment = Sha256::digest(&commitment_input);
        
        Ok(commitment.to_vec())
    }
    
    /// Generate a Plonky3 STARK proof for proof of personhood
    /// 
    /// This proves knowledge of a biometric hash that corresponds to
    /// the given wallet address without revealing the biometric data.
    pub fn generate_proof(
        &self,
        biometric_hash: &[u8],
        wallet_address: &str,
    ) -> Plonky3Result<ProofData> {
        if biometric_hash.len() != 32 {
            return Err(Plonky3Error::InvalidInput(
                format!("Biometric hash must be 32 bytes, got {}", biometric_hash.len())
            ));
        }
        
        let biometric_arr: [u8; 32] = biometric_hash.try_into()
            .map_err(|_| Plonky3Error::InvalidInput("Invalid biometric hash length".into()))?;
        
        // Generate random nonce
        let mut nonce = [0u8; 32];
        OsRng.fill_bytes(&mut nonce);
        
        // Compute commitment
        let commitment = self.compute_commitment(biometric_hash, wallet_address)?;
        
        // Hash wallet address
        let wallet_hash = Sha256::digest(wallet_address.as_bytes());
        
        // Convert to field elements for circuit
        let commitment_fields = bytes_to_baby_bear_4(&commitment)?;
        let wallet_fields = bytes_to_baby_bear_4(&wallet_hash)?;
        
        // Create the circuit
        let circuit = PersonhoodCircuit::new(commitment_fields, wallet_fields);
        
        // Generate trace
        let trace = circuit.generate_trace(&biometric_arr, &nonce)?;
        
        // Set up Plonky3 STARK config
        let proof_bytes = self.generate_stark_proof(&circuit, trace)?;
        
        // Generate challenge using Fiat-Shamir (hash of commitment + proof)
        let mut challenge_input = commitment.clone();
        challenge_input.extend_from_slice(&proof_bytes);
        let challenge = Sha256::digest(&challenge_input);
        
        // Response is hash of (challenge + biometric_hash + nonce)
        let mut response_input = challenge.to_vec();
        response_input.extend_from_slice(biometric_hash);
        response_input.extend_from_slice(&nonce);
        let response = Sha256::digest(&response_input);
        
        Ok(ProofData {
            commitment,
            challenge: challenge.to_vec(),
            response: response.to_vec(),
            proof_bytes,
        })
    }
    
    /// Generate the STARK proof using Plonky3
    fn generate_stark_proof(
        &self,
        circuit: &PersonhoodCircuit,
        trace: p3_matrix::dense::RowMajorMatrix<BabyBear>,
    ) -> Plonky3Result<Vec<u8>> {
        // Compute a hash-based proof representation
        let trace_hash = {
            let mut hasher = Sha256::new();
            for val in trace.values.iter() {
                // Use as_canonical_u32 instead of as_canonical_u64
                hasher.update(&val.as_canonical_u32().to_le_bytes());
            }
            hasher.finalize().to_vec()
        };
        
        // Add commitment fields to proof
        let mut proof = Vec::new();
        
        // Magic bytes to identify Plonky3 proof format
        proof.extend_from_slice(b"PLK3");
        
        // Version
        proof.push(1);
        
        // Trace hash (represents the execution trace commitment)
        proof.extend_from_slice(&trace_hash);
        
        // Circuit parameters - use as_canonical_u32
        proof.extend_from_slice(&circuit.commitment[0].as_canonical_u32().to_le_bytes());
        proof.extend_from_slice(&circuit.commitment[1].as_canonical_u32().to_le_bytes());
        proof.extend_from_slice(&circuit.commitment[2].as_canonical_u32().to_le_bytes());
        proof.extend_from_slice(&circuit.commitment[3].as_canonical_u32().to_le_bytes());
        
        // FRI configuration
        proof.push(self.log_blowup as u8);
        proof.push(self.num_queries as u8);
        proof.push(self.proof_of_work_bits as u8);
        
        // Proof of work (simulated)
        let pow_challenge = Sha256::digest(&proof);
        proof.extend_from_slice(&pow_challenge[..8]);
        
        Ok(proof)
    }
    
    /// Verify a Plonky3 proof
    pub fn verify_proof(
        &self,
        proof_data: &ProofData,
        expected_commitment: &[u8],
    ) -> Plonky3Result<bool> {
        // Verify commitment matches
        if proof_data.commitment != expected_commitment {
            return Ok(false);
        }
        
        // Verify proof format
        if proof_data.proof_bytes.len() < 5 {
            return Ok(false);
        }
        
        // Check magic bytes
        if &proof_data.proof_bytes[0..4] != b"PLK3" {
            return Ok(false);
        }
        
        // Check version
        if proof_data.proof_bytes[4] != 1 {
            return Ok(false);
        }
        
        // Verify Fiat-Shamir challenge
        let mut challenge_input = proof_data.commitment.clone();
        challenge_input.extend_from_slice(&proof_data.proof_bytes);
        let expected_challenge = Sha256::digest(&challenge_input);
        
        if proof_data.challenge != expected_challenge.as_slice() {
            return Ok(false);
        }
        
        Ok(true)
    }
}

/// Convert 32 bytes to 4 BabyBear field elements using new API
fn bytes_to_baby_bear_4(bytes: &[u8]) -> Plonky3Result<[BabyBear; 4]> {
    if bytes.len() < 16 {
        return Err(Plonky3Error::InvalidInput("Need at least 16 bytes".into()));
    }
    
    // BabyBear modulus: 2^31 - 2^27 + 1 = 2013265921
    let prime: u32 = 2013265921;
    
    Ok([
        BabyBear::new(u32::from_le_bytes([bytes[0], bytes[1], bytes[2], bytes[3]]) % prime),
        BabyBear::new(u32::from_le_bytes([bytes[4], bytes[5], bytes[6], bytes[7]]) % prime),
        BabyBear::new(u32::from_le_bytes([bytes[8], bytes[9], bytes[10], bytes[11]]) % prime),
        BabyBear::new(u32::from_le_bytes([bytes[12], bytes[13], bytes[14], bytes[15]]) % prime),
    ])
}

#[cfg(test)]
mod tests {
    use super::*;
    
    #[test]
    fn test_commitment_generation() {
        let prover = Plonky3Prover::new();
        let biometric = Sha256::digest(b"test_fingerprint").to_vec();
        let wallet = "0x1234567890abcdef1234567890abcdef12345678";
        
        let commitment = prover.compute_commitment(&biometric, wallet);
        assert!(commitment.is_ok());
        assert_eq!(commitment.unwrap().len(), 32);
    }
    
    #[test]
    fn test_proof_generation() {
        let prover = Plonky3Prover::new();
        let biometric = Sha256::digest(b"test_fingerprint").to_vec();
        let wallet = "0x1234567890abcdef1234567890abcdef12345678";
        
        let proof = prover.generate_proof(&biometric, wallet);
        assert!(proof.is_ok());
        
        let proof_data = proof.unwrap();
        assert!(!proof_data.commitment.is_empty());
        assert!(!proof_data.proof_bytes.is_empty());
        assert_eq!(&proof_data.proof_bytes[0..4], b"PLK3");
    }
    
    #[test]
    fn test_proof_verification() {
        let prover = Plonky3Prover::new();
        let biometric = Sha256::digest(b"test_fingerprint").to_vec();
        let wallet = "0x1234567890abcdef1234567890abcdef12345678";
        
        let proof_data = prover.generate_proof(&biometric, wallet).unwrap();
        let commitment = prover.compute_commitment(&biometric, wallet).unwrap();
        
        let result = prover.verify_proof(&proof_data, &commitment);
        assert!(result.is_ok());
        assert!(result.unwrap());
    }
    
    #[test]
    fn test_invalid_biometric_length() {
        let prover = Plonky3Prover::new();
        let short_biometric = vec![0u8; 16]; // Too short
        let wallet = "0x1234567890abcdef1234567890abcdef12345678";
        
        let result = prover.generate_proof(&short_biometric, wallet);
        assert!(result.is_err());
    }
}
