package com.nt.utils;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Hex;
import org.bouncycastle.jcajce.provider.digest.SHA256;
import org.bouncycastle.jcajce.provider.digest.RIPEMD160;
import org.bitcoinj.core.Base58;

import java.security.*;
import java.util.ArrayList;
import java.util.List;
/**
 * @Author tutu
 * @Date 2024/5/23
 **/
public class TronWalletGenerator {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    public static class TronWallet {
        private String privateKey;
        private String address;

        public TronWallet(String privateKey, String address) {
            this.privateKey = privateKey;
            this.address = address;
        }

        public String getPrivateKey() {
            return privateKey;
        }

        public String getAddress() {
            return address;
        }

        @Override
        public String toString() {
            return "Address: " + address + ", Private Key: " + privateKey;
        }
    }

    public static TronWallet generateTronWallet() throws Exception {
        // 生成私钥
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC", "BC");
        keyGen.initialize(256, new SecureRandom());
        KeyPair keyPair = keyGen.generateKeyPair();
        PrivateKey privateKey = keyPair.getPrivate();
        byte[] privateKeyBytes = privateKey.getEncoded();
        String privateKeyHex = Hex.toHexString(privateKeyBytes).substring(0, 64);

        // 生成公钥
        PublicKey publicKey = keyPair.getPublic();
        byte[] publicKeyBytes = publicKey.getEncoded();
        byte[] publicKeyBytesWithoutHeader = new byte[64];
        System.arraycopy(publicKeyBytes, publicKeyBytes.length - 64, publicKeyBytesWithoutHeader, 0, 64);

        // 计算 SHA-256 哈希
        MessageDigest sha256Digest = SHA256.Digest.getInstance("SHA-256");
        byte[] sha256Hash = sha256Digest.digest(publicKeyBytesWithoutHeader);

        // 计算 RIPEMD-160 哈希
        MessageDigest ripemd160Digest = RIPEMD160.Digest.getInstance("RIPEMD160");
        byte[] ripemd160Hash = ripemd160Digest.digest(sha256Hash);

        // 添加地址前缀 (0x41)
        byte[] tronAddressBytes = new byte[21];
        tronAddressBytes[0] = 0x41;
        System.arraycopy(ripemd160Hash, 0, tronAddressBytes, 1, ripemd160Hash.length);

        // 计算地址的双 SHA-256 校验码
        byte[] sha256FirstHash = sha256Digest.digest(tronAddressBytes);
        byte[] sha256SecondHash = sha256Digest.digest(sha256FirstHash);
        byte[] checksum = new byte[4];
        System.arraycopy(sha256SecondHash, 0, checksum, 0, 4);

        // 得到最终的地址（带校验码）
        byte[] finalAddressBytes = new byte[tronAddressBytes.length + checksum.length];
        System.arraycopy(tronAddressBytes, 0, finalAddressBytes, 0, tronAddressBytes.length);
        System.arraycopy(checksum, 0, finalAddressBytes, tronAddressBytes.length, checksum.length);

        // 使用 Base58 编码
        String tronAddressBase58 = Base58.encode(finalAddressBytes);

        return new TronWallet(privateKeyHex, tronAddressBase58);
    }

}
