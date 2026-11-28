package com.tanvir.gitmanager;

import org.json.JSONObject;

/**
 * Conservative classification of persisted normal Git write checkpoints.
 * This policy never performs a remote write; it decides when a human must
 * inspect the captured branch before retrying an interrupted upload.
 */
public final class GitWriteRecoveryPolicy {
    private GitWriteRecoveryPolicy() {}

    public static String stage(JSONObject transfer) {
        if (transfer == null) return "";
        JSONObject journal = transfer.optJSONObject("git_write_journal");
        String value = journal == null ? "" : journal.optString("stage", "");
        if (value.isEmpty()) value = transfer.optString("last_interrupted_git_write_stage", "");
        return value;
    }

    public static boolean requiresExplicitReview(JSONObject transfer) {
        return requiresExplicitReviewStage(stage(transfer));
    }

    public static boolean requiresExplicitReviewStage(String stage) {
        if (stage == null) return false;
        switch (stage) {
            case "BLOB_RESPONSE_MISMATCH":
            case "COMMIT_CREATE_PENDING":
            case "COMMIT_CREATED":
            case "REF_UPDATE_PENDING":
            case "REF_UPDATED":
            case "REF_UPDATED_VERIFIED":
                return true;
            default:
                return false;
        }
    }

    /** Only a known child commit may advance a branch still at its captured parent. */
    public static boolean mayAdvanceCapturedParent(String stage,
            String observedBranchSha, String recordedParentSha) {
        return ("COMMIT_CREATED".equals(stage) || "REF_UPDATE_PENDING".equals(stage)) &&
            observedBranchSha != null && !observedBranchSha.isEmpty() &&
            recordedParentSha != null && !recordedParentSha.isEmpty() &&
            recordedParentSha.equals(observedBranchSha);
    }

    public static String explanation(String stage) {
        if ("COMMIT_CREATE_PENDING".equals(stage)) {
            return "GitHub may have created a commit object even though its response was not saved. The object may be unreferenced; its SHA cannot be inferred safely.";
        }
        if ("COMMIT_CREATED".equals(stage)) {
            return "A commit object was confirmed, but the branch update was not confirmed.";
        }
        if ("REF_UPDATE_PENDING".equals(stage)) {
            return "GitHub may have accepted the branch update even though the app did not save its response.";
        }
        if ("BLOB_RESPONSE_MISMATCH".equals(stage)) {
            return "GitHub returned a blob SHA that did not match the submitted bytes. Do not retry without inspecting the repository and source file.";
        }
        return "Inspect the captured branch before retrying.";
    }
}
