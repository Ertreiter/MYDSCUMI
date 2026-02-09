package com.example.mydscumi.data.contracts;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tuples.generated.Tuple4;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * <p>Auto generated code.
 * <p><strong>Do not modify!</strong>
 * <p>Please use the <a href="https://docs.web3j.io/latest/command_line_tools/#solidity-smart-contract-wrappers">web3j command line tools</a>,
 * or the org.web3j.codegen.SolidityFunctionWrapperGenerator plugin to regenerate this file.
 *
 * <p>Generated with web3j version 1.5.2.
 */
@SuppressWarnings("rawtypes")
public class DSCUMIIdentityWithZKP extends Contract {
    public static final String BINARY = "";

    public static final String FUNC_GETCOMMUNITYMEMBERSHIP = "getCommunityMembership";

    public static final String FUNC_GETIDENTITY = "getIdentity";

    public static final String FUNC_GRANTCOMMUNITYMEMBERSHIP = "grantCommunityMembership";

    public static final String FUNC_IDENTITYEXISTS = "identityExists";

    public static final String FUNC_ISCOMMUNITYMEMBER = "isCommunityMember";

    public static final String FUNC_REGISTERIDENTITY = "registerIdentity";

    public static final String FUNC_REGISTERIDENTITYWITHZKP = "registerIdentityWithZKP";

    public static final String FUNC_REMOVEIDENTITY = "removeIdentity";

    public static final String FUNC_REVOKECOMMUNITYMEMBERSHIP = "revokeCommunityMembership";

    public static final String FUNC_UPDATEIDENTITY = "updateIdentity";

    public static final String FUNC_UPDATEIDENTITYWITHZKP = "updateIdentityWithZKP";

    public static final String FUNC_VERIFYIDENTITY = "verifyIdentity";

    public static final String FUNC_ZKPVERIFIER = "zkpVerifier";

    public static final Event COMMUNITYMEMBERSHIPGRANTED_EVENT = new Event("CommunityMembershipGranted", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event COMMUNITYMEMBERSHIPREVOKED_EVENT = new Event("CommunityMembershipRevoked", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event IDENTITYREGISTERED_EVENT = new Event("IdentityRegistered", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Utf8String>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event IDENTITYUPDATED_EVENT = new Event("IdentityUpdated", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Utf8String>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event IDENTITYVERIFIED_EVENT = new Event("IdentityVerified", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Bool>() {}, new TypeReference<Uint256>() {}));
    ;

    @Deprecated
    protected DSCUMIIdentityWithZKP(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected DSCUMIIdentityWithZKP(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected DSCUMIIdentityWithZKP(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected DSCUMIIdentityWithZKP(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public RemoteFunctionCall<Tuple4<Boolean, BigInteger, BigInteger, Boolean>> getCommunityMembership(String wallet) {
        final Function function = new Function(FUNC_GETCOMMUNITYMEMBERSHIP, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, wallet)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Bool>() {}));
        return new RemoteFunctionCall<Tuple4<Boolean, BigInteger, BigInteger, Boolean>>(function, () -> {
            List<Type> results = (List<Type>) executeCallMultipleValueReturn(function);
            return new org.web3j.tuples.generated.Tuple4<Boolean, BigInteger, BigInteger, Boolean>(
                    (Boolean) results.get(0).getValue(),
                    (BigInteger) results.get(1).getValue(),
                    (BigInteger) results.get(2).getValue(),
                    (Boolean) results.get(3).getValue());
        });
    }

    public RemoteFunctionCall<Tuple4<String, String, BigInteger, Boolean>> getIdentity(String wallet) {
        final Function function = new Function(FUNC_GETIDENTITY, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, wallet)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Utf8String>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Uint256>() {}, new TypeReference<Bool>() {}));
        return new RemoteFunctionCall<Tuple4<String, String, BigInteger, Boolean>>(function, () -> {
            List<Type> results = (List<Type>) executeCallMultipleValueReturn(function);
            return new org.web3j.tuples.generated.Tuple4<String, String, BigInteger, Boolean>(
                    (String) results.get(0).getValue(),
                    (String) results.get(1).getValue(),
                    (BigInteger) results.get(2).getValue(),
                    (Boolean) results.get(3).getValue());
        });
    }

    public RemoteFunctionCall<TransactionReceipt> grantCommunityMembership(String wallet, BigInteger nftTokenId) {
        final Function function = new Function(
                FUNC_GRANTCOMMUNITYMEMBERSHIP, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, wallet), 
                new org.web3j.abi.datatypes.generated.Uint256(nftTokenId)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<Boolean> identityExists() {
        final Function function = new Function(FUNC_IDENTITYEXISTS, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<Boolean> isCommunityMember(String wallet) {
        final Function function = new Function(FUNC_ISCOMMUNITYMEMBER, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, wallet)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<TransactionReceipt> registerIdentity(String fingerprintHash, String zkpProof) {
        final Function function = new Function(
                FUNC_REGISTERIDENTITY, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(fingerprintHash), 
                new org.web3j.abi.datatypes.Utf8String(zkpProof)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> registerIdentityWithZKP(String fingerprintHash, String commitment, String challenge, String response) {
        final Function function = new Function(
                FUNC_REGISTERIDENTITYWITHZKP, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(fingerprintHash), 
                new org.web3j.abi.datatypes.Utf8String(commitment), 
                new org.web3j.abi.datatypes.Utf8String(challenge), 
                new org.web3j.abi.datatypes.Utf8String(response)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> removeIdentity() {
        final Function function = new Function(
                FUNC_REMOVEIDENTITY, 
                Arrays.<Type>asList(), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> revokeCommunityMembership(String wallet) {
        final Function function = new Function(
                FUNC_REVOKECOMMUNITYMEMBERSHIP, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, wallet)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> updateIdentity(String fingerprintHash, String zkpProof) {
        final Function function = new Function(
                FUNC_UPDATEIDENTITY, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(fingerprintHash), 
                new org.web3j.abi.datatypes.Utf8String(zkpProof)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> updateIdentityWithZKP(String fingerprintHash, String commitment, String challenge, String response) {
        final Function function = new Function(
                FUNC_UPDATEIDENTITYWITHZKP, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(fingerprintHash), 
                new org.web3j.abi.datatypes.Utf8String(commitment), 
                new org.web3j.abi.datatypes.Utf8String(challenge), 
                new org.web3j.abi.datatypes.Utf8String(response)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<Boolean> verifyIdentity(String wallet) {
        final Function function = new Function(FUNC_VERIFYIDENTITY, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, wallet)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<String> zkpVerifier() {
        final Function function = new Function(FUNC_ZKPVERIFIER, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    @Deprecated
    public static DSCUMIIdentityWithZKP load(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return new DSCUMIIdentityWithZKP(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    @Deprecated
    public static DSCUMIIdentityWithZKP load(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new DSCUMIIdentityWithZKP(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static DSCUMIIdentityWithZKP load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new DSCUMIIdentityWithZKP(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static DSCUMIIdentityWithZKP load(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new DSCUMIIdentityWithZKP(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<DSCUMIIdentityWithZKP> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider, String zkpVerifierAddress) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, zkpVerifierAddress)));
        return deployRemoteCall(DSCUMIIdentityWithZKP.class, web3j, credentials, contractGasProvider, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<DSCUMIIdentityWithZKP> deploy(Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit, String zkpVerifierAddress) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, zkpVerifierAddress)));
        return deployRemoteCall(DSCUMIIdentityWithZKP.class, web3j, credentials, gasPrice, gasLimit, BINARY, encodedConstructor);
    }

    public static RemoteCall<DSCUMIIdentityWithZKP> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider, String zkpVerifierAddress) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, zkpVerifierAddress)));
        return deployRemoteCall(DSCUMIIdentityWithZKP.class, web3j, transactionManager, contractGasProvider, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<DSCUMIIdentityWithZKP> deploy(Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit, String zkpVerifierAddress) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, zkpVerifierAddress)));
        return deployRemoteCall(DSCUMIIdentityWithZKP.class, web3j, transactionManager, gasPrice, gasLimit, BINARY, encodedConstructor);
    }
}
