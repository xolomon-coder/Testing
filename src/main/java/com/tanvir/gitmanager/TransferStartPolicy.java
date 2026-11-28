package com.tanvir.gitmanager;

/** Pure decision gate for starting a remote upload after local recovery state is persisted. */
public final class TransferStartPolicy {
    private TransferStartPolicy() {}
    public static boolean canStart(boolean jobSaved, boolean retryRequestSaved, boolean perFileRecordsSaved) {
        return jobSaved && retryRequestSaved && perFileRecordsSaved;
    }
    public static boolean shouldStopAfterControlIntent(boolean workerStarted) { return !workerStarted; }
    public static boolean shouldRecoverPreviousTransferBeforeStart(boolean workerStarted, boolean queueDispatch) {
        return !workerStarted && !queueDispatch;
    }
    public static boolean shouldContinueQueueAfterTimeout(boolean stoppedForTimeout) { return !stoppedForTimeout; }
    public static boolean shouldPreserveTimeoutInterruption(boolean stoppedForTimeout, boolean operationSucceeded) {
        return stoppedForTimeout && !operationSucceeded;
    }
    public static boolean canStartDownload(boolean jobSaved, boolean retryRequestSaved) {
        return jobSaved && retryRequestSaved;
    }
    /** Rejects late non-success file callbacks after a service timeout was durably recorded. */
    public static boolean shouldAllowFileStateWriteAfterTimeout(boolean timeoutStopRequested,
            boolean completionConfirmed) {
        return !timeoutStopRequested || completionConfirmed;
    }
}
