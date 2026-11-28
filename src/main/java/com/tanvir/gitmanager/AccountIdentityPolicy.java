package com.tanvir.gitmanager;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Compares the exact saved credential record captured by background work. */
final class AccountIdentityPolicy {
    private AccountIdentityPolicy() {}

    static String credentialFingerprint(String username, String encryptedToken) {
        if (username == null || username.trim().isEmpty() ||
                encryptedToken == null || encryptedToken.trim().isEmpty()) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] value = (username.trim().toLowerCase(java.util.Locale.ROOT) + "\\n" +
                encryptedToken).getBytes(StandardCharsets.UTF_8);
            byte[] hash = digest.digest(value);
            StringBuilder out = new StringBuilder(hash.length * 2);
            for (byte item : hash) out.append(String.format(java.util.Locale.ROOT, "%02x", item & 0xff));
            return out.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    static boolean matchesFingerprint(String expectedFingerprint, String savedUsername,
            String savedEncryptedToken) {
        return expectedFingerprint != null && !expectedFingerprint.trim().isEmpty() &&
            expectedFingerprint.equals(credentialFingerprint(savedUsername, savedEncryptedToken));
    }

    /** Allows legacy requests without a fingerprint, but requires an exact saved-record match otherwise. */
    static boolean mayContinueTransfer(String expectedFingerprint,
            String savedUsername, String savedEncryptedToken) {
        return expectedFingerprint == null || expectedFingerprint.trim().isEmpty() ||
            matchesFingerprint(expectedFingerprint, savedUsername, savedEncryptedToken);
    }

    static boolean matchesSavedCredential(String capturedUsername,
            String capturedEncryptedToken, String savedUsername,
            String savedEncryptedToken) {
        return capturedUsername != null && !capturedUsername.trim().isEmpty() &&
            capturedEncryptedToken != null && !capturedEncryptedToken.trim().isEmpty() &&
            savedUsername != null &&
            capturedUsername.trim().equalsIgnoreCase(savedUsername.trim()) &&
            capturedEncryptedToken.equals(savedEncryptedToken);
    }
}
