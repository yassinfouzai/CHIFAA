package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdentityProtectionServiceTest {

    @Test
    void encryptionUsesRandomNonceAndRoundTrips() {
        EncryptionService service = new EncryptionService();
        ReflectionTestUtils.setField(service, "encryptionKey",
                Base64.getEncoder().encodeToString(new byte[32]));

        byte[] first = service.encrypt("+21612345678");
        byte[] second = service.encrypt("+21612345678");

        assertFalse(Arrays.equals(first, second));
        assertEquals("+21612345678", service.decrypt(first));
    }

    @Test
    void phoneHashIsKeyedAndProducesAStableHexDigest() {
        PhoneHashService service = new PhoneHashService();
        ReflectionTestUtils.setField(service, "phoneHashKey",
                Base64.getEncoder().encodeToString(new byte[32]));

        String hash = service.hash("+21612345678");

        assertEquals(hash, service.hash("+21612345678"));
        assertNotEquals(hash, service.hash("+21687654321"));
        assertTrue(hash.matches("[0-9a-f]{64}"));
    }
}
