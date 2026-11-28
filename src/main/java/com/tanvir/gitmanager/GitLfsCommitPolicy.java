package com.tanvir.gitmanager;

/** Enforces explicit confirmation before an existing repository pointer is replaced. */
public final class GitLfsCommitPolicy {
    private GitLfsCommitPolicy() {}
    public static boolean matchesPointerText(String expectedPointer, String observedPointer) {
        return expectedPointer != null && observedPointer != null &&
            !expectedPointer.isEmpty() && expectedPointer.equals(observedPointer);
    }
    public static void requireOverwriteConfirmation(String existingBlobSha, boolean overwriteConfirmed) {
        if (existingBlobSha != null && !existingBlobSha.isEmpty() && !overwriteConfirmed) {
            throw new IllegalStateException("The destination file already exists. Explicit overwrite confirmation is required.");
        }
    }
}
