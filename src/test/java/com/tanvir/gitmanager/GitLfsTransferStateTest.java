package com.tanvir.gitmanager;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class GitLfsTransferStateTest {
    @Test public void recordsRecoveryHistoryOnlyForRunningJobs() throws Exception {
        JSONObject job = new JSONObject();
        job.put("status", "RUNNING");
        assertTrue(GitLfsTransferState.shouldRecordRecoveryHistory(job));
        job.put("status", "INTERRUPTED");
        assertFalse(GitLfsTransferState.shouldRecordRecoveryHistory(job));
        job.put("status", "CANCELLED");
        assertFalse(GitLfsTransferState.shouldRecordRecoveryHistory(job));
        job.put("status", "COMPLETED");
        assertFalse(GitLfsTransferState.shouldRecordRecoveryHistory(job));
    }

    @Test public void marksStaleRunningTransferInterrupted() throws Exception {
        JSONObject job = new JSONObject();
        job.put("status", "RUNNING");
        JSONObject result = GitLfsTransferState.interruptedCopy(job);
        assertEquals("INTERRUPTED", result.getString("status"));
        assertTrue(result.getString("message").contains("does not resume"));
    }

    @Test public void preservesAccountRemovalCancellationAfterProcessDeath() throws Exception {
        JSONObject job = new JSONObject();
        job.put("status", "RUNNING");
        job.put("cancelRequestedByAccountRemoval", true);
        JSONObject result = GitLfsTransferState.interruptedCopy(job);
        assertEquals("CANCELLED", result.getString("status"));
        assertTrue(result.getString("message").contains("account"));
    }

    @Test public void preservesCompletedTransfer() throws Exception {
        JSONObject job = new JSONObject();
        job.put("status", "COMPLETED");
        JSONObject result = GitLfsTransferState.interruptedCopy(job);
        assertEquals("COMPLETED", result.getString("status"));
    }
}
