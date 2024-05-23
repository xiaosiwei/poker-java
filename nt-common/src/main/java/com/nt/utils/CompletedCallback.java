package com.nt.utils;

import org.web3j.protocol.core.methods.response.TransactionReceipt;

/**
 * @Author tutu
 * @Date 2024/2/4
 **/
public interface CompletedCallback {

    void onCompleted(TransactionReceipt transactionReceipt);

}
