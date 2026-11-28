package com.tanvir.gitmanager;

/** Fail-closed gate for deleting credentials after transfer cancellation. */
final class AccountRemovalSafetyPolicy {
    private AccountRemovalSafetyPolicy() {}
    static boolean mayRemoveCredentials(int normalTransfersCancelled, int lfsTransfersCancelled) {
        return normalTransfersCancelled >= 0 && lfsTransfersCancelled >= 0;
    }
}
