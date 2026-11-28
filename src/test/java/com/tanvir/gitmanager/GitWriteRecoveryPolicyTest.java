package com.tanvir.gitmanager;

import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

public class GitWriteRecoveryPolicyTest {
    @Test
    public void blobAndTreeStagesCanUseFreshContentPreflight() {
        assertFalse(GitWriteRecoveryPolicy.requiresExplicitReviewStage("BLOB_CREATE_PENDING"));
        assertFalse(GitWriteRecoveryPolicy.requiresExplicitReviewStage("BLOB_CREATED"));
        assertFalse(GitWriteRecoveryPolicy.requiresExplicitReviewStage("TREE_CREATE_PENDING"));
        assertFalse(GitWriteRecoveryPolicy.requiresExplicitReviewStage("TREE_CREATED"));
    }

    @Test
    public void commitAndRefAmbiguityRequireHumanReview() {
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReviewStage("COMMIT_CREATE_PENDING"));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReviewStage("COMMIT_CREATED"));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReviewStage("REF_UPDATE_PENDING"));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReviewStage("REF_UPDATED"));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReviewStage("REF_UPDATED_VERIFIED"));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReviewStage("BLOB_RESPONSE_MISMATCH"));
    }

    @Test
    public void onlyPendingKnownCommitMayAdvanceUnchangedParent() {
        assertTrue(GitWriteRecoveryPolicy.mayAdvanceCapturedParent(
            "COMMIT_CREATED", "parent", "parent"));
        assertTrue(GitWriteRecoveryPolicy.mayAdvanceCapturedParent(
            "REF_UPDATE_PENDING", "parent", "parent"));
        assertFalse(GitWriteRecoveryPolicy.mayAdvanceCapturedParent(
            "REF_UPDATED", "parent", "parent"));
        assertFalse(GitWriteRecoveryPolicy.mayAdvanceCapturedParent(
            "REF_UPDATED_VERIFIED", "parent", "parent"));
        assertFalse(GitWriteRecoveryPolicy.mayAdvanceCapturedParent(
            "REF_UPDATE_PENDING", "newer", "parent"));
    }

    @Test
    public void readsStageFromJournalAndInterruptionFallback() throws Exception {
        JSONObject journal = new JSONObject().put("stage", "REF_UPDATE_PENDING");
        JSONObject transfer = new JSONObject().put("git_write_journal", journal);
        assertEquals("REF_UPDATE_PENDING", GitWriteRecoveryPolicy.stage(transfer));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReview(transfer));

        JSONObject oldTransfer = new JSONObject().put(
            "last_interrupted_git_write_stage", "COMMIT_CREATED");
        assertEquals("COMMIT_CREATED", GitWriteRecoveryPolicy.stage(oldTransfer));
        assertTrue(GitWriteRecoveryPolicy.requiresExplicitReview(oldTransfer));
    }
}
