package com.tanvir.gitmanager;

import org.json.JSONArray;
import org.json.JSONObject;

/** Keeps the durable normal-upload journal useful across multiple blob stages. */
final class GitWriteJournal {
    private GitWriteJournal() {}

    static void mergeStageDetails(JSONObject journal, String stage,
            JSONObject details) throws Exception {
        if (journal == null) throw new IllegalArgumentException("Missing Git write journal.");

        if ("BLOB_CREATE_PENDING".equals(stage) && details != null) {
            journal.put("pendingBlob", new JSONObject(details.toString()));
        } else if ("BLOB_CREATED".equals(stage) && details != null) {
            String path = details.optString("path", "");
            String sha = details.optString("blobSha", "");
            if (path.isEmpty() || sha.isEmpty()) {
                throw new IllegalArgumentException("A completed blob journal entry requires its path and SHA.");
            }
            JSONArray oldRecords = journal.optJSONArray("blobRecords");
            JSONArray records = new JSONArray();
            if (oldRecords != null) {
                for (int i = 0; i < oldRecords.length(); i++) {
                    JSONObject old = oldRecords.optJSONObject(i);
                    if (old == null || !path.equals(old.optString("path", ""))) {
                        if (old != null) records.put(new JSONObject(old.toString()));
                    }
                }
            }
            JSONObject record = new JSONObject();
            record.put("path", path);
            record.put("blobSha", sha);
            record.put("size", Math.max(0L, details.optLong("size", 0L)));
            records.put(record);
            journal.put("blobRecords", records);
            journal.remove("pendingBlob");
        } else if ("BLOB_RESPONSE_MISMATCH".equals(stage) && details != null) {
            journal.put("blobMismatch", new JSONObject(details.toString()));
        }

        if (details != null) {
            java.util.Iterator<String> keys = details.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                journal.put(key, details.get(key));
            }
        }
    }
}
