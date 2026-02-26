package com.chakray.techtest.infrastructure.crypto;

import com.chakray.techtest.application.service.CryptoService;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AesGcmCryptoService implements CryptoService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final String KEY_ALGORITHM = "AES";
    private static final int GCM_TAG_BITS = 128;
    private static final int IV_LENGTH_BYTES = 12;
    private static final int AES_256_KEY_BYTES = 32;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmCryptoService(@Value("${app.crypto.key-b64}") String keyBase64) {
        this.secretKey = new SecretKeySpec(decodeAndValidateKey(keyBase64), KEY_ALGORITHM);
    }

    @Override
    public String encrypt(String plainText) {
        Objects.requireNonNull(plainText, "plainText must not be null");
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            byte[] payload = new byte[IV_LENGTH_BYTES + cipherBytes.length];
            System.arraycopy(iv, 0, payload, 0, IV_LENGTH_BYTES);
            System.arraycopy(cipherBytes, 0, payload, IV_LENGTH_BYTES, cipherBytes.length);
            return Base64.getEncoder().encodeToString(payload);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Could not encrypt password", ex);
        }
    }

    @Override
    public String decrypt(String encryptedText) {
        Objects.requireNonNull(encryptedText, "encryptedText must not be null");
        try {
            byte[] payload = Base64.getDecoder().decode(encryptedText);
            if (payload.length <= IV_LENGTH_BYTES) {
                throw new IllegalArgumentException("Encrypted payload is too short");
            }

            byte[] iv = Arrays.copyOfRange(payload, 0, IV_LENGTH_BYTES);
            byte[] cipherBytes = Arrays.copyOfRange(payload, IV_LENGTH_BYTES, payload.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] plainBytes = cipher.doFinal(cipherBytes);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (GeneralSecurityException ex) {
            throw new IllegalArgumentException("Could not decrypt password", ex);
        }
    }

    private static byte[] decodeAndValidateKey(String keyBase64) {
        Objects.requireNonNull(keyBase64, "app.crypto.key-b64 must not be null");
        byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
        if (keyBytes.length != AES_256_KEY_BYTES) {
            throw new IllegalArgumentException("AES-256 key must be exactly 32 bytes after Base64 decoding");
        }
        return keyBytes;
    }
}
