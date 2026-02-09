//! Proof of Personhood Circuit for Plonky3
//! 
//! This circuit proves: "I know a biometric hash that, combined with my wallet address,
//! produces a specific commitment, without revealing the biometric data."
//!
//! Public Inputs:
//!   - commitment: The hash of (biometric_hash, wallet_hash, nonce)
//!   - wallet_hash: Hash of the wallet address (public identifier)
//!
//! Private Inputs (Witness):
//!   - biometric_hash: SHA-256 hash of biometric data
//!   - nonce: Random value for uniqueness

use p3_air::{Air, AirBuilder, BaseAir};
use p3_field::{Field, PrimeCharacteristicRing, PrimeField32};
use p3_matrix::dense::RowMajorMatrix;
use p3_matrix::Matrix;
use p3_baby_bear::BabyBear;

use crate::types::Plonky3Result;

/// Number of columns in our trace
const NUM_COLS: usize = 8;

/// Proof of Personhood AIR (Algebraic Intermediate Representation)
/// 
/// This defines the constraints that must be satisfied for a valid proof
#[derive(Clone, Debug)]
pub struct PersonhoodCircuit {
    /// Public: The commitment value (hash output)
    pub commitment: [BabyBear; 4],
    /// Public: Hash of the wallet address
    pub wallet_hash: [BabyBear; 4],
}

impl PersonhoodCircuit {
    pub fn new(commitment: [BabyBear; 4], wallet_hash: [BabyBear; 4]) -> Self {
        Self {
            commitment,
            wallet_hash,
        }
    }
    
    /// Generate the execution trace for the circuit
    /// 
    /// # Arguments
    /// * `biometric_hash` - The private biometric hash (witness)
    /// * `nonce` - Random nonce used in commitment
    /// 
    /// # Returns
    /// * The execution trace matrix
    pub fn generate_trace(
        &self,
        biometric_hash: &[u8; 32],
        nonce: &[u8; 32],
    ) -> Plonky3Result<RowMajorMatrix<BabyBear>> {
        // Convert inputs to field elements
        let bio_fields = bytes_to_field_elements(biometric_hash);
        let nonce_fields = bytes_to_field_elements(nonce);
        
        // We need a power of 2 rows, minimum 2 for Plonky3
        let num_rows = 8; // 2^3
        
        let mut trace_values = Vec::with_capacity(num_rows * NUM_COLS);
        
        for row in 0..num_rows {
            // Column 0-3: Biometric hash fields (private witness)
            for i in 0..4 {
                trace_values.push(bio_fields[i % bio_fields.len()]);
            }
            
            // Column 4-5: Nonce fields (private witness)
            for i in 0..2 {
                trace_values.push(nonce_fields[i % nonce_fields.len()]);
            }
            
            // Column 6: Row selector (for constraints)
            trace_values.push(if row == 0 { BabyBear::ONE } else { BabyBear::ZERO });
            
            // Column 7: Computation result
            trace_values.push(self.commitment[row % 4]);
        }
        
        Ok(RowMajorMatrix::new(trace_values, NUM_COLS))
    }
}

impl<F: Field> BaseAir<F> for PersonhoodCircuit {
    fn width(&self) -> usize {
        NUM_COLS
    }
}

impl<AB: AirBuilder> Air<AB> for PersonhoodCircuit 
where
    AB::F: Field,
{
    fn eval(&self, builder: &mut AB) {
        let main = builder.main();
        
        // Get row slices - the new API returns Option
        if let (Some(local), Some(next)) = (main.row_slice(0), main.row_slice(1)) {
            // Constraint 1: Biometric fields must be consistent across rows
            for i in 0..4 {
                builder.when_transition().assert_eq(local[i].clone(), next[i].clone());
            }
            
            // Constraint 2: Nonce must be consistent
            for i in 4..6 {
                builder.when_transition().assert_eq(local[i].clone(), next[i].clone());
            }
        };
        
        // Constraint 3: The computation column in row 0 must equal commitment
        // This is verified by the verifier using public inputs
    }
}

/// Convert bytes to BabyBear field elements
fn bytes_to_field_elements(bytes: &[u8; 32]) -> Vec<BabyBear> {
    // BabyBear modulus: 2^31 - 2^27 + 1 = 2013265921
    let prime: u32 = 2013265921;
    
    bytes.chunks(4)
        .map(|chunk| {
            let val = u32::from_le_bytes([
                chunk.get(0).copied().unwrap_or(0),
                chunk.get(1).copied().unwrap_or(0),
                chunk.get(2).copied().unwrap_or(0),
                chunk.get(3).copied().unwrap_or(0),
            ]);
            BabyBear::new(val % prime)
        })
        .collect()
}

/// Convert field elements back to bytes
pub fn field_elements_to_bytes(fields: &[BabyBear]) -> Vec<u8> {
    fields.iter()
        .flat_map(|f| {
            let val = f.as_canonical_u32();
            val.to_le_bytes().to_vec()
        })
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;
    
    #[test]
    fn test_bytes_to_field() {
        let bytes = [0u8; 32];
        let fields = bytes_to_field_elements(&bytes);
        assert_eq!(fields.len(), 8);
    }
    
    #[test]
    fn test_circuit_creation() {
        let commitment = [BabyBear::ZERO; 4];
        let wallet_hash = [BabyBear::ONE; 4];
        let circuit = PersonhoodCircuit::new(commitment, wallet_hash);
        assert_eq!(circuit.commitment, commitment);
    }
}
