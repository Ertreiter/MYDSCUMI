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
public class DSCUMICommunityNFT extends Contract {
    public static final String BINARY = "";

    public static final String FUNC_FOUNDEREXISTS = "founderExists";

    public static final String FUNC_GETMEMBERTIER = "getMemberTier";

    public static final String FUNC_GETMEMBERINFO = "getMemberInfo";

    public static final String FUNC_GETMEMBERNAME = "getMemberName";

    public static final String FUNC_ISCOMMUNITYMEMBER = "isCommunityMember";

    public static final String FUNC_ISCOLEADERORLEADER = "isCoLeaderOrLeader";

    public static final String FUNC_ISFOUNDER = "isFounder";

    public static final String FUNC_MEMBERTOTOKENID = "memberToTokenId";

    public static final String FUNC_MINTCOMMUNITYNFT = "mintCommunityNFT";

    public static final String FUNC_MINTCOMMUNITYNFTFORMEMBER = "mintCommunityNFTForMember";

    public static final String FUNC_MINTFOUNDERNFT = "mintFounderNFT";

    public static final String FUNC_TOKENTOMEMBERADDRESS = "tokenToMemberAddress";

    public static final String FUNC_UPDATEMEMBERTIER = "updateMemberTier";
    
    public static final String FUNC_BURNCOMMUNITYNFT = "burnCommunityNFT";

    public static final Event FOUNDERASSIGNED_EVENT = new Event("FounderAssigned",
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>() {}, new TypeReference<Utf8String>() {}));
    ;

    public static final Event MEMBERADDED_EVENT = new Event("MemberAdded",
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<Address>(true) {}, new TypeReference<Utf8String>() {}, new TypeReference<org.web3j.abi.datatypes.generated.Uint8>() {}));
    ;

    public static final Event MEMBERREMOVED_EVENT = new Event("MemberRemoved",
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<Utf8String>() {}));
    ;

    public static final Event MEMBERTIERUPDATED_EVENT = new Event("MemberTierUpdated",
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<org.web3j.abi.datatypes.generated.Uint8>() {}));
    ;

    @Deprecated
    protected DSCUMICommunityNFT(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected DSCUMICommunityNFT(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected DSCUMICommunityNFT(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected DSCUMICommunityNFT(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public RemoteFunctionCall<Tuple4<String, org.web3j.abi.datatypes.generated.Uint8, BigInteger, Boolean>> getMemberInfo(BigInteger tokenId) {
        final Function function = new Function(FUNC_GETMEMBERINFO,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(tokenId)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Utf8String>() {}, new TypeReference<org.web3j.abi.datatypes.generated.Uint8>() {}, new TypeReference<Uint256>() {}, new TypeReference<Bool>() {}));
        return new RemoteFunctionCall<Tuple4<String, org.web3j.abi.datatypes.generated.Uint8, BigInteger, Boolean>>(function, () -> {
            List<Type> results = (List<Type>) executeCallMultipleValueReturn(function);
            return new org.web3j.tuples.generated.Tuple4<String, org.web3j.abi.datatypes.generated.Uint8, BigInteger, Boolean>(
                    (String) results.get(0).getValue(),
                    (org.web3j.abi.datatypes.generated.Uint8) results.get(1).getValue(),
                    (BigInteger) results.get(2).getValue(),
                    (Boolean) results.get(3).getValue()
            );
        });
    }

    public RemoteFunctionCall<Boolean> isCommunityMember(String addr) {
        final Function function = new Function(FUNC_ISCOMMUNITYMEMBER,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, addr)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<Boolean> isCoLeaderOrLeader(String addr) {
        final Function function = new Function(FUNC_ISCOLEADERORLEADER,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, addr)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<Boolean> isFounder(String addr) {
        final Function function = new Function(FUNC_ISFOUNDER,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, addr)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<BigInteger> memberToTokenId(String addr) {
        final Function function = new Function(FUNC_MEMBERTOTOKENID,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, addr)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<TransactionReceipt> mintFounderNFT(String to, String name, BigInteger periodJoined) {
        final Function function = new Function(
                FUNC_MINTFOUNDERNFT,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, to),
                new org.web3j.abi.datatypes.Utf8String(name),
                new org.web3j.abi.datatypes.generated.Uint256(periodJoined)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> mintCommunityNFTForMember(String name, BigInteger periodJoined) {
        final Function function = new Function(
                FUNC_MINTCOMMUNITYNFTFORMEMBER,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(name),
                new org.web3j.abi.datatypes.generated.Uint256(periodJoined)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> mintCommunityNFT(String to, String name, BigInteger tier, BigInteger periodJoined) {
        final Function function = new Function(
                FUNC_MINTCOMMUNITYNFT,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, to),
                new org.web3j.abi.datatypes.Utf8String(name),
                new org.web3j.abi.datatypes.generated.Uint256(tier),
                new org.web3j.abi.datatypes.generated.Uint256(periodJoined)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<BigInteger> getMemberTier(BigInteger tokenId) {
        final Function function = new Function(FUNC_GETMEMBERTIER,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(tokenId)),
                Arrays.<TypeReference<?>>asList(new TypeReference<org.web3j.abi.datatypes.generated.Uint8>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<String> getMemberName(BigInteger tokenId) {
        final Function function = new Function(FUNC_GETMEMBERNAME,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(tokenId)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Utf8String>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<TransactionReceipt> burnCommunityNFT(BigInteger tokenId) {
        final Function function = new Function(
                FUNC_BURNCOMMUNITYNFT,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(tokenId)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> updateMemberTier(BigInteger tokenId, BigInteger newTier) {
        final Function function = new Function(
                FUNC_UPDATEMEMBERTIER,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(tokenId),
                new org.web3j.abi.datatypes.generated.Uint256(newTier)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<String> tokenToMemberAddress(BigInteger tokenId) {
        final Function function = new Function(FUNC_TOKENTOMEMBERADDRESS,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(tokenId)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<Boolean> founderExists() {
        final Function function = new Function(FUNC_FOUNDEREXISTS,
                Arrays.<Type>asList(),
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    @Deprecated
    public static DSCUMICommunityNFT load(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return new DSCUMICommunityNFT(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    @Deprecated
    public static DSCUMICommunityNFT load(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new DSCUMICommunityNFT(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static DSCUMICommunityNFT load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new DSCUMICommunityNFT(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static DSCUMICommunityNFT load(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new DSCUMICommunityNFT(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<DSCUMICommunityNFT> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList());
        return deployRemoteCall(DSCUMICommunityNFT.class, web3j, credentials, contractGasProvider, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<DSCUMICommunityNFT> deploy(Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList());
        return deployRemoteCall(DSCUMICommunityNFT.class, web3j, credentials, gasPrice, gasLimit, BINARY, encodedConstructor);
    }

    public static RemoteCall<DSCUMICommunityNFT> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList());
        return deployRemoteCall(DSCUMICommunityNFT.class, web3j, transactionManager, contractGasProvider, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<DSCUMICommunityNFT> deploy(Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        String encodedConstructor = org.web3j.abi.FunctionEncoder.encodeConstructor(Arrays.<Type>asList());
        return deployRemoteCall(DSCUMICommunityNFT.class, web3j, transactionManager, gasPrice, gasLimit, BINARY, encodedConstructor);
    }
}