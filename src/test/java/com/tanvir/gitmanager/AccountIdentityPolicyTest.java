package com.tanvir.gitmanager;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AccountIdentityPolicyTest {
    @Test
    public void acceptsSameUsernameAndExactSavedCredential() {
        assertTrue(AccountIdentityPolicy.matchesSavedCredential(
            "Tanvir", "encrypted-token-v1", "tanvir", "encrypted-token-v1"));
    }

    @Test
    public void credentialFingerprintMatchesOnlyTheSameSavedRecord() {
        String original = AccountIdentityPolicy.credentialFingerprint("Tanvir", "encrypted-token-a");
        assertFalse(original.isEmpty());
        assertTrue(AccountIdentityPolicy.matchesFingerprint(original, "tanvir", "encrypted-token-a"));
        assertFalse(AccountIdentityPolicy.matchesFingerprint(original, "tanvir", "encrypted-token-b"));
        assertFalse(AccountIdentityPolicy.matchesFingerprint(original, "another-user", "encrypted-token-a"));
    }

    @Test
    public void rejectsRemovedOrReplacedCredential() {
        assertFalse(AccountIdentityPolicy.matchesSavedCredential(
            "tanvir", "encrypted-token-v1", null, null));
        assertFalse(AccountIdentityPolicy.matchesSavedCredential(
            "tanvir", "encrypted-token-v1", "tanvir", "encrypted-token-v2"));
        assertFalse(AccountIdentityPolicy.matchesSavedCredential(
            "tanvir", "encrypted-token-v1", "other", "encrypted-token-v1"));
    }
    @Test
    public void transferCheckpointAcceptsUnchangedCredentialAndLegacyRequest() {
        String fingerprint = AccountIdentityPolicy.credentialFingerprint("Tanvir", "encrypted-token-a");
        assertTrue(AccountIdentityPolicy.mayContinueTransfer(fingerprint, "tanvir", "encrypted-token-a"));
        assertTrue(AccountIdentityPolicy.mayContinueTransfer("", null, null));
    }

    @Test
    public void transferCheckpointRejectsReplacedOrRemovedCredential() {
        String fingerprint = AccountIdentityPolicy.credentialFingerprint("Tanvir", "encrypted-token-a");
        assertFalse(AccountIdentityPolicy.mayContinueTransfer(fingerprint, "tanvir", "encrypted-token-b"));
        assertFalse(AccountIdentityPolicy.mayContinueTransfer(fingerprint, null, null));
    }
}
