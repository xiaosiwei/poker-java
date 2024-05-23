package com.nt.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.nt.components.TronRequest;
import org.bitcoinj.core.Base58;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class TronHttpTransfer {

    public static String getTronAddress(String privateKey) {
        try {
            byte[] privKeyBytes = Base64.getDecoder().decode(privateKey);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(privKeyBytes);
            byte[] addressBytes = new byte[21];
            addressBytes[0] = (byte) 0x41; // TRON address prefix
            System.arraycopy(hash, 0, addressBytes, 1, 20);
            return base58CheckEncode(addressBytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String base58ToHex(String base58) {
        byte[] bytes = Base58.decode(base58);
        return byteArrayToHexString(bytes);
    }

    public static String createTransferFunctionData(String toAddressHex, BigInteger amount) {
        return "a9059cbb" + // method ID of transfer(address,uint256)
               String.format("%064x", new BigInteger(toAddressHex, 16)) + // pad to 32 bytes
               String.format("%064x", amount); // pad to 32 bytes
    }

    public static String signTransaction(String txJson, String privateKey) throws Exception {
        JSONObject txObject = JSONObject.parseObject(txJson);
        String rawDataHex = txObject.getString("raw_data_hex");
        byte[] rawData = hexStringToByteArray(rawDataHex);
        byte[] hash = sha256(rawData);
        byte[] signature = signData(hash, privateKey);
        String signatureHex = byteArrayToHexString(signature);
        txObject.put("signature", signatureHex);
        return txObject.toString();
    }

    public static byte[] sha256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return digest.digest(data);
    }

    private static byte[] signData(byte[] data, String privateKey) throws Exception {
        KeyFactory keyFactory = KeyFactory.getInstance("EC", new org.bouncycastle.jce.provider.BouncyCastleProvider());
        PrivateKey privKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKey)));

        Signature ecdsaSign = Signature.getInstance("SHA256withECDSA", new org.bouncycastle.jce.provider.BouncyCastleProvider());
        ecdsaSign.initSign(privKey);
        ecdsaSign.update(data);

        return ecdsaSign.sign();
    }

    private static String base58CheckEncode(byte[] input) throws Exception {
        byte[] checksum = sha256(sha256(input));
        byte[] result = new byte[input.length + 4];
        System.arraycopy(input, 0, result, 0, input.length);
        System.arraycopy(checksum, 0, result, input.length, 4);
        return Base58.encode(result);
    }

    private static String byteArrayToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}

