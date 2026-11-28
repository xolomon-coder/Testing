package com.tanvir.gitmanager;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GitWriteJournalTest {
    @Test
    public void preservesEveryCreatedBlobAcrossLaterStages() throws Exception {
        JSONObject journal = new JSONObject();
        GitWriteJournal.mergeStageDetails(journal, "BLOB_CREATE_PENDING",
            new JSONObject().put("path", "src/A.java").put("expectedBlobSha", "aaa"));
        assertTrue(journal.has("pendingBlob"));

        GitWriteJournal.mergeStageDetails(journal, "BLOB_CREATED",
            new JSONObject().put("path", "src/A.java").put("blobSha", "111").put("size", 10));
        GitWriteJournal.mergeStageDetails(journal, "BLOB_CREATE_PENDING",
            new JSONObject().put("path", "src/B.java").put("expectedBlobSha", "bbb"));
        GitWriteJournal.mergeStageDetails(journal, "BLOB_CREATED",
            new JSONObject().put("path", "src/B.java").put("blobSha", "222").put("size", 20));

        JSONArray records = journal.getJSONArray("blobRecords");
        assertEquals(2, records.length());
        assertEquals("src/A.java", records.getJSONObject(0).getString("path"));
        assertEquals("111", records.getJSONObject(0).getString("blobSha"));
        assertEquals("src/B.java", records.getJSONObject(1).getString("path"));
        assertEquals("222", records.getJSONObject(1).getString("blobSha"));
        assertFalse(journal.has("pendingBlob"));
    }

    @Test
    public void replacesRecordForSamePathInsteadOfDuplicatingIt() throws Exception {
        JSONObject journal = new JSONObject();
        GitWriteJournal.mergeStageDetails(journal, "BLOB_CREATED",
            new JSONObject().put("path", "data.bin").put("blobSha", "old").put("size", 3));
        GitWriteJournal.mergeStageDetails(journal, "BLOB_CREATED",
            new JSONObject().put("path", "data.bin").put("blobSha", "new").put("size", 4));
        JSONArray records = journal.getJSONArray("blobRecords");
        assertEquals(1, records.length());
        assertEquals("new", records.getJSONObject(0).getString("blobSha"));
        assertEquals(4L, records.getJSONObject(0).getLong("size"));
    }

    @Test
    public void retainsMismatchDetailsForManualDiagnosis() throws Exception {
        JSONObject journal = new JSONObject();
        GitWriteJournal.mergeStageDetails(journal, "BLOB_RESPONSE_MISMATCH",
            new JSONObject().put("path", "asset.dat")
                .put("expectedBlobSha", "expected").put("returnedBlobSha", "returned"));
        assertEquals("asset.dat", journal.getJSONObject("blobMismatch").getString("path"));
        assertEquals("returned", journal.getString("returnedBlobSha"));
    }
}
