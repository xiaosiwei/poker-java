package com.nt.model.bo;

import lombok.Data;

import java.util.List;

@Data
public class TronTransactionInfo {
    private String id;
    private long fee;
    private long blockNumber;
    private long blockTimeStamp;
    private List<String> contractResult;
    private String contract_address;
    private Receipt receipt;
    private List<Log> log;

    @Data
    public static class Receipt {
        private long energy_fee;
        private long energy_usage_total;
        private long net_usage;
        private String result;
        private long energy_penalty_total;
    }

    @Data
    public static class Log {
        private String address;
        private List<String> topics;
        private String data;
    }
}
