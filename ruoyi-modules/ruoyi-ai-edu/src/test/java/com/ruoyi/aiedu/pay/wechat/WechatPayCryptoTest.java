package com.ruoyi.aiedu.pay.wechat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;

import com.ruoyi.common.core.exception.ServiceException;

/**
 * 微信支付 v3 签名与回调解密。
 */
class WechatPayCryptoTest {

    @Test
    void signsWithParsedPrivateKeyAndVerifiesWithParsedPublicKey() throws Exception {
        KeyPair keyPair = rsaKeyPair();
        PrivateKey privateKey = WechatPayCrypto.parsePrivateKey(toPem("PRIVATE KEY", keyPair.getPrivate().getEncoded()));
        PublicKey publicKey = WechatPayCrypto.parsePublicKey(toPem("PUBLIC KEY", keyPair.getPublic().getEncoded()));

        String message = "POST\n/v3/pay/transactions/jsapi\n1700000000\nabc\n{}\n";
        String signature = WechatPayCrypto.sign(message, privateKey);

        assertThat(WechatPayCrypto.verify(message, signature, publicKey)).isTrue();
        assertThat(WechatPayCrypto.verify(message + "x", signature, publicKey)).isFalse();
        assertThat(WechatPayCrypto.verify(message, "not-base64", publicKey)).isFalse();
    }

    @Test
    void rejectsPkcs1PrivateKeyWithClearMessage() {
        assertThatThrownBy(() -> WechatPayCrypto.parsePrivateKey(
                "-----BEGIN RSA PRIVATE KEY-----\nMIIB\n-----END RSA PRIVATE KEY-----"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("apiclient_key.pem");
    }

    @Test
    void decryptsAesGcmResourceWithAssociatedData() throws Exception {
        String apiV3Key = "0123456789abcdef0123456789abcdef";
        String nonce = "abcdefghijkl";
        String aad = "transaction";
        String plain = "{\"out_trade_no\":\"AIE1\"}";
        String ciphertext = encryptGcm(plain, apiV3Key, nonce, aad);

        String decrypted = WechatPayCrypto.decryptAesGcm(ciphertext, nonce, aad, apiV3Key);

        assertThat(decrypted).isEqualTo(plain);
        assertThatThrownBy(() -> WechatPayCrypto.decryptAesGcm(ciphertext, nonce, aad,
                "ffffffffffffffffffffffffffffffff"))
                .isInstanceOf(ServiceException.class);
    }

    static KeyPair rsaKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    static String toPem(String type, byte[] der) {
        return "-----BEGIN " + type + "-----\n"
                + Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(der)
                + "\n-----END " + type + "-----\n";
    }

    static String encryptGcm(String plain, String key, String nonce, String aad) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES"),
                new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
        if (aad != null) {
            cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
        }
        return Base64.getEncoder().encodeToString(cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8)));
    }
}
