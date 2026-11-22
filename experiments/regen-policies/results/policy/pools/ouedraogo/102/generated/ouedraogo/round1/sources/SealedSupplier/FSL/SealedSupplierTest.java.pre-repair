package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class SealedSupplierTest {

    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        // The supplier should report false before any seal operation.
        assertEquals(Boolean.FALSE, supplier.get());
        // Also verify that the returned object is the cached Boolean.FALSE instance.
        assertSame(Boolean.FALSE, supplier.get());
    }

    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();

        // Seal the supplier and verify the state changes.
        supplier.seal();
        assertEquals(Boolean.TRUE, supplier.get());
        assertSame(Boolean.TRUE, supplier.get());
    }

    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        // Call seal multiple times; the state must remain true.
        supplier.seal();
        assertTrue(supplier.get());

        supplier.seal(); // second call – should have no adverse effect
        assertTrue(supplier.get());

        // The Boolean object returned should still be the cached TRUE instance.
        assertSame(Boolean.TRUE, supplier.get());
    }

    @Test
    public void testConcurrentVisibilityOfSeal() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch startSeal = new CountDownLatch(1);
        final CountDownLatch sealDone = new CountDownLatch(1);
        final CountDownLatch readDone = new CountDownLatch(1);

        // Thread that will perform the seal operation.
        Thread sealingThread = new Thread(() -> {
            try {
                // Wait until the reading thread is ready.
                startSeal.await();
                supplier.seal();
                sealDone.countDown(); // signal that seal has been performed
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Thread that reads the supplier state after seal is done.
        final boolean[] observedValue = new boolean[1];
        Thread readingThread = new Thread(() -> {
            try {
                // Signal that we are ready and wait for the seal to happen.
                startSeal.countDown();
                // Wait a little to increase the chance of seeing the stale value if volatile were missing.
                if (!sealDone.await(2, TimeUnit.SECONDS)) {
                    fail("Seal operation did not complete in time");
                }
                observedValue[0] = supplier.get();
                readDone.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        sealingThread.start();
        readingThread.start();

        // Wait for both threads to finish.
        assertTrue("Reading thread timed out", readDone.await(5, TimeUnit.SECONDS));

        // The reading thread should see the sealed state as true.
        assertTrue("The supplier should be sealed after the concurrent operation", observedValue[0]);
    }

    @Test
    public void testGetReturnsNewBooleanObjectOnlyWhenStateChanges() {
        SealedSupplier supplier = new SealedSupplier();

        // Before sealing, get() returns Boolean.FALSE.
        Boolean beforeSeal = supplier.get();
        assertSame(Boolean.FALSE, beforeSeal);

        // Seal and verify get() now returns Boolean.TRUE.
        supplier.seal();
        Boolean afterSeal = supplier.get();
        assertSame(Boolean.TRUE, afterSeal);

        // Ensure that the two returned objects are not the same instance (they represent different boolean values).
        assertNotSame(beforeSeal, afterSeal);
    }
}
