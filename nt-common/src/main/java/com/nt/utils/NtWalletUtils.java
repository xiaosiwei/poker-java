package com.nt.utils;

import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.ChainAddrBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.WalletUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
public class NtWalletUtils {

    private static final String WALLET_DIR = "wallet_work";

    private static final String AES_IV = "2024D09021403030";

    private static final String AES_KEY = "2024D092024D09021403030021403030";

    public static String randomPass(int length) {
        return RandomStringUtils.random(32, "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz");
    }

    public static String encrypt(String content) {
        if (StringUtils.isBlank(content)) {
            return content;
        }
        return AESUtils.encryptCBC(content, AES_KEY, AES_IV);
    }

    public static String decrypt(String content) {
        return AESUtils.decryptCBC(content, AES_KEY, AES_IV);
    }

    public static File getWalletDir(String parentDir, Long userId) {
        String fullDir = parentDir + "/" + userId;
        Path path = Paths.get(fullDir);
        if (Files.notExists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                log.error("create dir exception", e);
            }
        }
        return path.toFile();
    }

    public static ChainAddrBO create(Long userId) {
        File workDir = NtWalletUtils.getWalletDir(WALLET_DIR, userId);
        String password = NtWalletUtils.randomPass(20);
        try {
            String walletFileName = WalletUtils.generateNewWalletFile(password, workDir);

            String walletDir = workDir.getPath().concat("/").concat(walletFileName);

            Credentials credentials = WalletUtils.loadCredentials(password, walletDir);

            String addr = credentials.getAddress();
            String privateKey = credentials.getEcKeyPair().getPrivateKey().toString(16);

            ChainAddrBO addrBO = new ChainAddrBO();
            addrBO.setAddr(addr);
            addrBO.setPassword(password);
            addrBO.setPrivateKey(privateKey);
            addrBO.setWalletDir(walletDir);
            return addrBO;
        } catch (Throwable t) {
            log.error("gen wall exception", t);
        }
        throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
    }

    public static String getAddrShortView(String addr) {
        return addr.substring(0, 8) + "..." + addr.substring(addr.length() - 6);
    }
}
