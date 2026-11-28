package com.tanvir.gitmanager;

import org.json.JSONObject;

/** Pure state transition used when a foreground transfer is found stale after process death. */
public final class GitLfsTransferState {
    private GitLfsTransferState() {}

    /** Only a currently RUNNING job needs a new process-death recovery history entry. */
    public static boolean shouldRecordRecoveryHistory(JSONObject current) {
        return current != null && "RUNNING".equals(current.optString("status"));
    }

    public static JSONObject interruptedCopy(JSONObject current) throws Exception {
        JSONObject copy = current == null ? new JSONObject() : new JSONObject(current.toString());
        if ("RUNNING".equals(copy.optString("status"))) {
            copy.put("status", copy.optBoolean("cancelRequestedByAccountRemoval", false)
                ? "CANCELLED" : "INTERRUPTED");
            copy.put("message", copy.optBoolean("cancelRequestedByAccountRemoval", false)
                ? "The transfer service stopped after the saved GitHub account was removed. The operation was cancelled; inspect the remote state before retrying."
                : "The transfer service stopped before completion. Retry starts a new protocol operation; it does not resume the previous byte stream.");
        }
        return copy;
    }
}
