package com.chakray.techtest.infrastructure.crypto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AesGcmCryptoServiceTest {

    private static final String VALID_AES_256_KEY_B64 =
            "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    @Test
    void shouldEncryptAndDecryptRoundTrip() {
        AesGcmCryptoService cryptoService = new AesGcmCryptoService(VALID_AES_256_KEY_B64);

        String encrypted = cryptoService.encrypt("Pass1234!");
        String decrypted = cryptoService.decrypt(encrypted);

        assertEquals("Pass1234!", decrypted);
    }

    @Test
    void shouldNotStorePasswordAsPlainText() {
        AesGcmCryptoService cryptoService = new AesGcmCryptoService(VALID_AES_256_KEY_B64);

        String encrypted = cryptoService.encrypt("Pass1234!");

        assertNotEquals("Pass1234!", encrypted);
    }

    @Test
    void shouldUseRandomIvSoSameInputProducesDifferentCiphertext() {
        AesGcmCryptoService cryptoService = new AesGcmCryptoService(VALID_AES_256_KEY_B64);

        String encrypted1 = cryptoService.encrypt("Pass1234!");
        String encrypted2 = cryptoService.encrypt("Pass1234!");

        assertNotEquals(encrypted1, encrypted2);
    }

    @Test
    void shouldRejectInvalidKeyLength() {
        assertThrows(IllegalArgumentException.class, () -> new AesGcmCryptoService("AQID"));
    }
}
