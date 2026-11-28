package com.tanvir.gitmanager;

import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TransferFileRecordTest {
    @Test
    public void roundTripPreservesFileIdentityAndRetryMetadata() {
        TransferFileRecord original = new TransferFileRecord(
            "nested/file.bin", "/source/nested/file.bin",
            "release/nested/file.bin", 4096L,
            TransferFileRecord.FAILED, 65, "Network timeout",
            2, 123456L, "tanvir", "owner/repository", "main");

        TransferFileRecord restored = TransferFileRecord.fromJson(original.toJson());

        assertEquals(original.path, restored.path);
        assertEquals(original.source, restored.source);
        assertEquals(original.destination, restored.destination);
        assertEquals(original.size, restored.size);
        assertEquals(TransferFileRecord.FAILED, restored.status);
        assertEquals(65, restored.progress);
        assertEquals("Network timeout", restored.error);
        assertEquals(2, restored.retryCount);
        assertEquals(123456L, restored.lastRetryTime);
        assertEquals("tanvir", restored.account);
        assertEquals("owner/repository", restored.repository);
        assertEquals("main", restored.branch);
    }

    @Test
    public void clampsProgressAndRejectsUnknownStatus() {
        TransferFileRecord record = new TransferFileRecord(
            "file.txt", "", "", 1L, "UNKNOWN", 150, "", 0, 0L, "", "", "");

        assertEquals(TransferFileRecord.PENDING, record.status);
        assertEquals(100, record.progress);
    }

    @Test
    public void negativeProgressAndRetryCountsAreClamped() {
        TransferFileRecord record = new TransferFileRecord(
            "file.txt", "", "", -1L, TransferFileRecord.RUNNING,
            -10, "", -3, -5L, "", "", "");

        assertEquals(0L, record.size);
        assertEquals(0, record.progress);
        assertEquals(0, record.retryCount);
        assertEquals(0L, record.lastRetryTime);
    }
}
