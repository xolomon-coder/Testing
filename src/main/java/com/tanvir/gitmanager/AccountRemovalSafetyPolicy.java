package com.tanvir.gitmanager;

/** Fail-closed gate for deleting credentials after transfer cancellation. */
final class AccountRemovalSafetyPolicy {
    private AccountRemovalSafetyPolicy() {}

    /**
     * Cancellation methods return -1 when their durable queue/history update
     * could not be committed. A zero result is valid: no matching transfer
     * needed cancellation.
     */
    static boolean mayRemoveCredentials(int normalTransfersCancelled,
            int lfsTransfersCancelled) {
        return normalTransfersCancelled >= 0 && lfsTransfersCancelled >= 0;
    }
}
