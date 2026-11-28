package com.tanvir.gitmanager;

/** Pure decision gate for starting a remote upload after local recovery state is persisted. */
public final class TransferStartPolicy {
    private TransferStartPolicy() {}

    /**
     * A normal upload may begin network work only when its current job,
     * replay-safe retry request, and per-file recovery records are all durable.
     */
    public static boolean canStart(boolean jobSaved, boolean retryRequestSaved,
            boolean perFileRecordsSaved) {
        return jobSaved && retryRequestSaved && perFileRecordsSaved;
    }

    /** A stale control command must not keep a service alive when no worker exists. */
    public static boolean shouldStopAfterControlIntent(boolean workerStarted) {
        return !workerStarted;
    }

    /**
     * A new manual request may recover an old persisted job only when no
     * worker is active. Queue-dispatched work already passed that recovery gate.
     */
    public static boolean shouldRecoverPreviousTransferBeforeStart(boolean workerStarted,
            boolean queueDispatch) {
        return !workerStarted && !queueDispatch;
    }

    /** A timed-out data-sync service must leave queued work for a later explicit restart. */
    public static boolean shouldContinueQueueAfterTimeout(boolean stoppedForTimeout) {
        return !stoppedForTimeout;
    }

    /**
     * A timed-out operation remains interrupted unless its remote/local result
     * was fully confirmed. A late cancellation or failure callback is not a
     * valid replacement for the timeout recovery state.
     */
    public static boolean shouldPreserveTimeoutInterruption(boolean stoppedForTimeout,
            boolean operationSucceeded) {
        return stoppedForTimeout && !operationSucceeded;
    }

    /** A single-file download requires its job and exact SAF retry request to be durable. */
    public static boolean canStartDownload(boolean jobSaved, boolean retryRequestSaved) {
        return jobSaved && retryRequestSaved;
    }
    /** Rejects late non-success file callbacks after a service timeout was durably recorded. */
    public static boolean shouldAllowFileStateWriteAfterTimeout(boolean timeoutStopRequested,
            boolean completionConfirmed) {
        return !timeoutStopRequested || completionConfirmed;
    }
}
