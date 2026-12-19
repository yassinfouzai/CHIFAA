package tn.tp.chifaa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Base64;
import java.security.GeneralSecurityException;

@Service
public class PhoneHashService {

    @Value("${chifaa.phone-hash.key}")
    private String phoneHashKey;

    public String hash(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(phoneHashKey);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "CHIFAA_PHONE_HASH_KEY must be valid Base64", exception);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "CHIFAA_PHONE_HASH_KEY must decode to at least 32 bytes");
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            return HexFormat.of().formatHex(
                    mac.doFinal(phoneNumber.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not hash phone number",
                    exception);
        }
    }
}