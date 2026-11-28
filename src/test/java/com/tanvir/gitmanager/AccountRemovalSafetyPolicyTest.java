package com.tanvir.gitmanager;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AccountRemovalSafetyPolicyTest {
    @Test
    public void allowsRemovalWhenBothCancellationStoresCommit() {
        assertTrue(AccountRemovalSafetyPolicy.mayRemoveCredentials(0, 0));
        assertTrue(AccountRemovalSafetyPolicy.mayRemoveCredentials(2, 1));
    }

    @Test
    public void blocksRemovalWhenEitherCancellationStoreFails() {
        assertFalse(AccountRemovalSafetyPolicy.mayRemoveCredentials(-1, 0));
        assertFalse(AccountRemovalSafetyPolicy.mayRemoveCredentials(0, -1));
        assertFalse(AccountRemovalSafetyPolicy.mayRemoveCredentials(-1, -1));
    }
}
