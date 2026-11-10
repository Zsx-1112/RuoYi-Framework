package com.ruoyi.aiedu.pay.wechat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.ruoyi.common.core.exception.ServiceException;

/**
 * 微信支付 v3 用到的密码学工具：RSA-SHA256 签名、AES-256-GCM 解密、PEM 解析。
 *
 * <p>全部基于 JDK 自带实现，不引入第三方 SDK，便于审计与升级。</p>
 *
 * @author ruoyi
 */
public final class WechatPayCrypto {

    private static final String SIGN_ALGORITHM = "SHA256withRSA";
    private static final String AES_ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;

    private WechatPayCrypto() {
    }

    /**
     * 使用商户私钥做 SHA256-RSA 签名。
     *
     * @param message 待签名原文
     * @param key     商户私钥
     * @return Base64 签名
     */
    public static String sign(String message, PrivateKey key) {
        try {
            Signature signer = Signature.getInstance(SIGN_ALGORITHM);
            signer.initSign(key);
            signer.update(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signer.sign());
        } catch (GeneralSecurityException ex) {
            throw new ServiceException("微信支付签名失败: " + ex.getMessage());
        }
    }

    /**
     * 用平台公钥校验 SHA256-RSA 签名。
     *
     * @param message       待验签原文
     * @param signatureBase64 平台返回的 Base64 签名
     * @param key           平台公钥
     * @return true 为验签通过
     */
    public static boolean verify(String message, String signatureBase64, PublicKey key) {
        if (signatureBase64 == null || signatureBase64.isEmpty()) {
            return false;
        }
        try {
            Signature verifier = Signature.getInstance(SIGN_ALGORITHM);
            verifier.initVerify(key);
            verifier.update(message.getBytes(StandardCharsets.UTF_8));
            return verifier.verify(Base64.getDecoder().decode(signatureBase64));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * AES-256-GCM 解密回调 resource。
     *
     * @param ciphertextBase64 密文（Base64，含 GCM tag）
     * @param nonce            随机串
     * @param associatedData   附加数据（可为空）
     * @param apiV3Key         APIv3 密钥（32 位）
     * @return 明文字符串
     */
    public static String decryptAesGcm(String ciphertextBase64, String nonce, String associatedData,
                                       String apiV3Key) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            SecretKeySpec key = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS,
                    nonce.getBytes(StandardCharsets.UTF_8)));
            if (associatedData != null && !associatedData.isEmpty()) {
                cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            }
            byte[] plain = cipher.doFinal(Base64.getDecoder().decode(ciphertextBase64));
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new ServiceException("微信支付回调报文解密失败: " + ex.getMessage());
        }
    }

    /**
     * 解析 PKCS#8 私钥（apiclient_key.pem）。
     *
     * @param pem PEM 文本
     * @return 私钥
     */
    public static PrivateKey parsePrivateKey(String pem) {
        try {
            byte[] der = decodePem(pem, "PRIVATE KEY");
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new ServiceException("商户私钥解析失败，请使用微信商户平台下载的 apiclient_key.pem（PKCS#8）: "
                    + ex.getMessage());
        }
    }

    /**
     * 解析 X.509 证书（平台证书）。
     *
     * @param pem PEM 文本
     * @return 证书
     */
    public static X509Certificate parseCertificate(String pem) {
        try (java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream(
                decodePem(pem, "CERTIFICATE"))) {
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            return (X509Certificate) factory.generateCertificate(in);
        } catch (GeneralSecurityException | IOException | IllegalArgumentException ex) {
            throw new ServiceException("微信支付平台证书解析失败: " + ex.getMessage());
        }
    }

    /**
     * 解析公钥（公钥模式商户的微信支付平台公钥）。
     *
     * @param pem PEM 文本
     * @return 公钥
     */
    public static PublicKey parsePublicKey(String pem) {
        try {
            byte[] der;
            if (pem.contains("BEGIN RSA PUBLIC KEY")) {
                der = java.security.KeyFactory.getInstance("RSA")
                        .generatePublic(new X509EncodedKeySpec(
                                wrapRsaPublicKey(decodePem(pem, "RSA PUBLIC KEY")))).getEncoded();
            } else {
                der = decodePem(pem, "PUBLIC KEY");
            }
            return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new ServiceException("微信支付平台公钥解析失败: " + ex.getMessage());
        }
    }

    /**
     * 读取 PEM 文件内容。
     *
     * @param path 文件路径
     * @return PEM 文本
     */
    public static String readPem(String path) {
        try {
            return Files.readString(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ServiceException("读取支付密钥文件失败: " + path + " (" + ex.getMessage() + ")");
        }
    }

    private static byte[] decodePem(String pem, String type) {
        if (pem == null || pem.isBlank()) {
            throw new IllegalArgumentException("PEM 内容为空");
        }
        String body = pem.replace("-----BEGIN " + type + "-----", "")
                .replace("-----END " + type + "-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(body);
    }

    /**
     * PKCS#1 → X.509 SubjectPublicKeyInfo 包装（仅用于罕见的 RSA PUBLIC KEY 格式）。
     */
    private static byte[] wrapRsaPublicKey(byte[] pkcs1) {
        byte[] algorithm = new byte[] {
            0x30, 0x0d, 0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86,
            (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01, 0x05, 0x00
        };
        byte[] bitString = concat(new byte[] {0x03}, derLength(pkcs1.length + 1),
                new byte[] {0x00}, pkcs1);
        return concat(new byte[] {0x30}, derLength(algorithm.length + bitString.length),
                algorithm, bitString);
    }

    private static byte[] derLength(int length) {
        if (length < 0x80) {
            return new byte[] {(byte) length};
        }
        if (length <= 0xFF) {
            return new byte[] {(byte) 0x81, (byte) length};
        }
        return new byte[] {(byte) 0x82, (byte) (length >> 8), (byte) length};
    }

    private static byte[] concat(byte[]... parts) {
        int total = 0;
        for (byte[] part : parts) {
            total += part.length;
        }
        byte[] result = new byte[total];
        int offset = 0;
        for (byte[] part : parts) {
            System.arraycopy(part, 0, result, offset, part.length);
            offset += part.length;
        }
        return result;
    }
}
