//! Plonky3-based Proof of Personhood for DSCUMI
//! 
//! This library provides zero-knowledge proof generation and verification
//! for proving identity ownership without revealing biometric data.

mod circuit;
mod proof;
mod types;

use jni::JNIEnv;
use jni::objects::{JByteArray, JClass, JObject, JString};
use jni::sys::{jboolean, jobject, JNI_TRUE, JNI_FALSE};
use std::panic;

pub use circuit::PersonhoodCircuit;
pub use proof::{Plonky3Prover, ProofData};
pub use types::{Plonky3Error, Plonky3Result};

#[cfg(target_os = "android")]
fn init_android_logger() {
    android_logger::init_once(
        android_logger::Config::default()
            .with_max_level(log::LevelFilter::Debug)
            .with_tag("Plonky3Prover"),
    );
}

/// JNI: Generate a Plonky3 proof for proof of personhood
/// 
/// # Arguments
/// * `biometric_hash` - SHA-256 hash of biometric data (32 bytes)
/// * `wallet_address` - Ethereum wallet address as string
/// 
/// # Returns
/// * `Plonky3Proof` Java object with commitment, challenge, response
#[no_mangle]
pub extern "system" fn Java_com_example_mydscumi_data_zkp_Plonky3Bridge_nativeGenerateProof<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    biometric_hash: JByteArray<'local>,
    wallet_address: JString<'local>,
) -> jobject {
    #[cfg(target_os = "android")]
    init_android_logger();
    
    let result = panic::catch_unwind(panic::AssertUnwindSafe(|| {
        // Convert JNI types to Rust types
        let biometric_bytes = env.convert_byte_array(&biometric_hash)
            .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
        
        let wallet_str: String = env.get_string(&wallet_address)
            .map_err(|e| Plonky3Error::JniError(e.to_string()))?
            .into();
        
        // Generate the proof
        let prover = Plonky3Prover::new();
        let proof_data = prover.generate_proof(&biometric_bytes, &wallet_str)?;
        
        Ok::<ProofData, Plonky3Error>(proof_data)
    }));
    
    match result {
        Ok(Ok(proof_data)) => {
            // Create Java Plonky3Proof object
            create_proof_object(&mut env, &proof_data)
                .unwrap_or(std::ptr::null_mut())
        }
        Ok(Err(e)) => {
            let _ = env.throw_new("java/lang/RuntimeException", format!("Proof generation failed: {}", e));
            std::ptr::null_mut()
        }
        Err(_) => {
            let _ = env.throw_new("java/lang/RuntimeException", "Panic during proof generation");
            std::ptr::null_mut()
        }
    }
}

/// JNI: Verify a Plonky3 proof
#[no_mangle]
pub extern "system" fn Java_com_example_mydscumi_data_zkp_Plonky3Bridge_nativeVerifyProof<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    proof_object: JObject<'local>,
    commitment: JByteArray<'local>,
) -> jboolean {
    #[cfg(target_os = "android")]
    init_android_logger();
    
    let result = panic::catch_unwind(panic::AssertUnwindSafe(|| {
        // Extract proof data from Java object
        let proof_data = extract_proof_from_object(&mut env, &proof_object)?;
        
        let commitment_bytes = env.convert_byte_array(&commitment)
            .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
        
        // Verify the proof
        let prover = Plonky3Prover::new();
        prover.verify_proof(&proof_data, &commitment_bytes)
    }));
    
    match result {
        Ok(Ok(true)) => JNI_TRUE,
        _ => JNI_FALSE,
    }
}

/// JNI: Generate commitment from biometric and wallet
/// This is used for on-chain storage without revealing biometric data
#[no_mangle]
pub extern "system" fn Java_com_example_mydscumi_data_zkp_Plonky3Bridge_nativeGenerateCommitment<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    biometric_hash: JByteArray<'local>,
    wallet_address: JString<'local>,
) -> jobject {
    #[cfg(target_os = "android")]
    init_android_logger();
    
    let result = panic::catch_unwind(panic::AssertUnwindSafe(|| {
        let biometric_bytes = env.convert_byte_array(&biometric_hash)
            .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
        
        let wallet_str: String = env.get_string(&wallet_address)
            .map_err(|e| Plonky3Error::JniError(e.to_string()))?
            .into();
        
        let prover = Plonky3Prover::new();
        prover.compute_commitment(&biometric_bytes, &wallet_str)
    }));
    
    match result {
        Ok(Ok(commitment)) => {
            env.byte_array_from_slice(&commitment)
                .map(|arr| arr.into_raw())
                .unwrap_or(std::ptr::null_mut())
        }
        Ok(Err(e)) => {
            let _ = env.throw_new("java/lang/RuntimeException", format!("Commitment generation failed: {}", e));
            std::ptr::null_mut()
        }
        Err(_) => {
            let _ = env.throw_new("java/lang/RuntimeException", "Panic during commitment generation");
            std::ptr::null_mut()
        }
    }
}

/// Helper: Create a Java Plonky3Proof object from ProofData
fn create_proof_object<'local>(
    env: &mut JNIEnv<'local>,
    proof_data: &ProofData,
) -> Result<jobject, Plonky3Error> {
    // Find the Plonky3Proof class
    let class = env.find_class("com/example/mydscumi/data/zkp/Plonky3Proof")
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    
    // Create byte arrays for each field
    let commitment_arr = env.byte_array_from_slice(&proof_data.commitment)
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    let challenge_arr = env.byte_array_from_slice(&proof_data.challenge)
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    let response_arr = env.byte_array_from_slice(&proof_data.response)
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    let proof_arr = env.byte_array_from_slice(&proof_data.proof_bytes)
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    
    // Create the object using constructor
    let obj = env.new_object(
        class,
        "([B[B[B[B)V",
        &[
            (&commitment_arr).into(),
            (&challenge_arr).into(),
            (&response_arr).into(),
            (&proof_arr).into(),
        ],
    ).map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    
    Ok(obj.into_raw())
}

/// Helper: Extract ProofData from Java Plonky3Proof object
fn extract_proof_from_object<'local>(
    env: &mut JNIEnv<'local>,
    obj: &JObject<'local>,
) -> Result<ProofData, Plonky3Error> {
    let commitment = get_byte_array_field(env, obj, "commitment")?;
    let challenge = get_byte_array_field(env, obj, "challenge")?;
    let response = get_byte_array_field(env, obj, "response")?;
    let proof_bytes = get_byte_array_field(env, obj, "proofBytes")?;
    
    Ok(ProofData {
        commitment,
        challenge,
        response,
        proof_bytes,
    })
}

/// Helper: Get byte array field from Java object
fn get_byte_array_field<'local>(
    env: &mut JNIEnv<'local>,
    obj: &JObject<'local>,
    field_name: &str,
) -> Result<Vec<u8>, Plonky3Error> {
    let field = env.get_field(obj, field_name, "[B")
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?;
    
    let array: JByteArray = field.l()
        .map_err(|e| Plonky3Error::JniError(e.to_string()))?
        .into();
    
    env.convert_byte_array(array)
        .map_err(|e| Plonky3Error::JniError(e.to_string()))
}

#[cfg(test)]
mod tests {
    use super::*;
    
    #[test]
    fn test_proof_generation() {
        let prover = Plonky3Prover::new();
        let biometric_hash = sha2::Sha256::digest(b"test_biometric").to_vec();
        let wallet = "0x1234567890abcdef1234567890abcdef12345678";
        
        let result = prover.generate_proof(&biometric_hash, wallet);
        assert!(result.is_ok());
        
        let proof = result.unwrap();
        assert!(!proof.commitment.is_empty());
        assert!(!proof.proof_bytes.is_empty());
    }
    
    #[test]
    fn test_proof_verification() {
        let prover = Plonky3Prover::new();
        let biometric_hash = sha2::Sha256::digest(b"test_biometric").to_vec();
        let wallet = "0x1234567890abcdef1234567890abcdef12345678";
        
        let proof = prover.generate_proof(&biometric_hash, wallet).unwrap();
        let commitment = prover.compute_commitment(&biometric_hash, wallet).unwrap();
        
        let result = prover.verify_proof(&proof, &commitment);
        assert!(result.is_ok());
        assert!(result.unwrap());
    }
}
