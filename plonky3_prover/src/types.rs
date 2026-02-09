//! Plonky3 Error Types

use thiserror::Error;

#[derive(Error, Debug)]
pub enum Plonky3Error {
    #[error("JNI error: {0}")]
    JniError(String),
    
    #[error("Proof generation failed: {0}")]
    ProofGenerationError(String),
    
    #[error("Proof verification failed: {0}")]
    VerificationError(String),
    
    #[error("Invalid input: {0}")]
    InvalidInput(String),
    
    #[error("Serialization error: {0}")]
    SerializationError(String),
    
    #[error("Circuit error: {0}")]
    CircuitError(String),
}

pub type Plonky3Result<T> = Result<T, Plonky3Error>;
