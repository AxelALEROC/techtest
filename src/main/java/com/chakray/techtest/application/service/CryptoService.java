package com.chakray.techtest.application.service;

public interface CryptoService {

    String encrypt(String plainText);

    String decrypt(String encryptedText);
}
