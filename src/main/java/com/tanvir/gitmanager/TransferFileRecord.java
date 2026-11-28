package com.tanvir.gitmanager;

import org.json.JSONObject;

/** Durable per-file state used by the normal multi-file transfer history. */
public final class TransferFileRecord {
    public static final String PENDING = "PENDING";
    public static final String RUNNING = "RUNNING";
    public static final String COMPLETED = "COMPLETED";
    public static final String FAILED = "FAILED";
    public static final String CANCELLED = "CANCELLED";
    public static final String RETRYING = "RETRYING";

    public final String path;
    public final String source;
    public final String destination;
    public final long size;
    public final String status;
    public final int progress;
    public final String error;
    public final int retryCount;
    public final long lastRetryTime;
    public final String account;
    public final String repository;
    public final String branch;

    public TransferFileRecord(String path, String source, String destination,
            long size, String status, int progress, String error, int retryCount,
            long lastRetryTime, String account, String repository, String branch) {
        this.path = safe(path);
        this.source = safe(source);
        this.destination = safe(destination);
        this.size = Math.max(0L, size);
        this.status = validStatus(status) ? status : PENDING;
        this.progress = Math.max(0, Math.min(100, progress));
        this.error = safe(error);
        this.retryCount = Math.max(0, retryCount);
        this.lastRetryTime = Math.max(0L, lastRetryTime);
        this.account = safe(account);
        this.repository = safe(repository);
        this.branch = safe(branch);
    }

    public JSONObject toJson() {
        JSONObject value = new JSONObject();
        try {
            value.put("path", path);
            value.put("source", source);
            value.put("destination", destination);
            value.put("size", size);
            value.put("status", status);
            value.put("progress", progress);
            value.put("error", error);
            value.put("retry_count", retryCount);
            value.put("last_retry_time", lastRetryTime);
            value.put("account", account);
            value.put("repository", repository);
            value.put("branch", branch);
        } catch (Exception ignored) {}
        return value;
    }

    public static TransferFileRecord fromJson(JSONObject value) {
        if (value == null) return new TransferFileRecord("", "", "", 0,
            PENDING, 0, "", 0, 0, "", "", "");
        return new TransferFileRecord(value.optString("path", ""),
            value.optString("source", ""), value.optString("destination", ""),
            value.optLong("size", 0), value.optString("status", PENDING),
            value.optInt("progress", 0), value.optString("error", ""),
            value.optInt("retry_count", 0), value.optLong("last_retry_time", 0),
            value.optString("account", ""), value.optString("repository", ""),
            value.optString("branch", ""));
    }

    private static boolean validStatus(String value) {
        return PENDING.equals(value) || RUNNING.equals(value) ||
            COMPLETED.equals(value) || FAILED.equals(value) ||
            CANCELLED.equals(value) || RETRYING.equals(value);
    }

    private static String safe(String value) { return value == null ? "" : value; }
}
