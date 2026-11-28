package com.tanvir.gitmanager;

import org.junit.Test;
import static org.junit.Assert.*;

public class GitLfsCommitPolicyTest {
    @Test public void exactPointerReadBackConfirmsDesiredState() {
        assertTrue(GitLfsCommitPolicy.matchesPointerText(
            "expected-pointer-text", "expected-pointer-text"));
    }

    @Test public void differentOrMissingPointerDoesNotConfirmDesiredState() {
        assertFalse(GitLfsCommitPolicy.matchesPointerText("expected", "different"));
        assertFalse(GitLfsCommitPolicy.matchesPointerText("expected", null));
        assertFalse(GitLfsCommitPolicy.matchesPointerText(null, "observed"));
    }

    @Test public void allowsCreatingNewPointer() {
        GitLfsCommitPolicy.requireOverwriteConfirmation(null, false);
        GitLfsCommitPolicy.requireOverwriteConfirmation("", false);
    }

    @Test public void blocksReplacingExistingPointerWithoutConfirmation() {
        try {
            GitLfsCommitPolicy.requireOverwriteConfirmation("existing-blob-sha", false);
            fail("Expected overwrite confirmation requirement");
        } catch (IllegalStateException expected) {}
    }

    @Test public void allowsReplacingAfterExplicitConfirmation() {
        GitLfsCommitPolicy.requireOverwriteConfirmation("existing-blob-sha", true);
    }
}
