package com.tanvir.gitmanager;

import org.junit.Test;
import static org.junit.Assert.*;

public class TransferStartPolicyTest {
    @Test public void startsOnlyWhenEveryRecoveryRecordWasSaved() {
        assertTrue(TransferStartPolicy.canStart(true, true, true));
    }

    @Test public void refusesStartWhenInitialJobWasNotSaved() {
        assertFalse(TransferStartPolicy.canStart(false, true, true));
    }

    @Test public void refusesStartWhenRetryRequestWasNotSaved() {
        assertFalse(TransferStartPolicy.canStart(true, false, true));
    }

    @Test public void refusesStartWhenPerFileRecordsWereNotSaved() {
        assertFalse(TransferStartPolicy.canStart(true, true, false));
    }

    @Test public void downloadStartsOnlyWhenJobAndRetryRequestAreSaved() {
        assertTrue(TransferStartPolicy.canStartDownload(true, true));
    }

    @Test public void downloadRefusesStartWhenInitialJobWasNotSaved() {
        assertFalse(TransferStartPolicy.canStartDownload(false, true));
    }

    @Test public void downloadRefusesStartWhenSafRetryRequestWasNotSaved() {
        assertFalse(TransferStartPolicy.canStartDownload(true, false));
    }

    @Test public void activeWorkerIsNotInterruptedWhenNewRequestIsQueued() {
        assertFalse(TransferStartPolicy.shouldRecoverPreviousTransferBeforeStart(true, false));
    }

    @Test public void queueDispatchedRequestDoesNotRepeatRecoveryGate() {
        assertFalse(TransferStartPolicy.shouldRecoverPreviousTransferBeforeStart(false, true));
    }

    @Test public void freshManualRequestRecoversPreviousInactiveTransfer() {
        assertTrue(TransferStartPolicy.shouldRecoverPreviousTransferBeforeStart(false, false));
    }

    @Test public void timedOutServiceDoesNotContinueQueuedTransfers() {
        assertFalse(TransferStartPolicy.shouldContinueQueueAfterTimeout(true));
    }

    @Test public void serviceContinuesQueueAfterNormalCompletion() {
        assertTrue(TransferStartPolicy.shouldContinueQueueAfterTimeout(false));
    }

    @Test public void timeoutFailurePreservesInterruptedState() {
        assertTrue(TransferStartPolicy.shouldPreserveTimeoutInterruption(true, false));
    }

    @Test public void normalFailureDoesNotBecomeTimeoutInterruption() {
        assertFalse(TransferStartPolicy.shouldPreserveTimeoutInterruption(false, false));
    }

    @Test public void verifiedCompletionCanFinishAfterTimeoutCallback() {
        assertFalse(TransferStartPolicy.shouldPreserveTimeoutInterruption(true, true));
    }
    @Test public void staleControlIntentStopsIdleService() {
        assertTrue(TransferStartPolicy.shouldStopAfterControlIntent(false));
    }

    @Test public void controlIntentKeepsActiveWorkerServiceAlive() {
        assertFalse(TransferStartPolicy.shouldStopAfterControlIntent(true));
    }

    @Test public void timeoutRejectsLateNonCompletionFileStateWrites() {
        assertFalse(TransferStartPolicy.shouldAllowFileStateWriteAfterTimeout(true, false));
    }

    @Test public void timeoutAllowsOnlyConfirmedCompletionFileStateWrites() {
        assertTrue(TransferStartPolicy.shouldAllowFileStateWriteAfterTimeout(true, true));
    }

    @Test public void normalTransferAllowsNonCompletionFileStateWrites() {
        assertTrue(TransferStartPolicy.shouldAllowFileStateWriteAfterTimeout(false, false));
    }
}
