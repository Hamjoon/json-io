package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Unit tests for {@link SealedSupplier}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic functionality of {@code get()} and {@code seal()}</li>
 *   <li>Repeated calls to {@code seal()}</li>
 *   <li>Thread‑visibility guarantees provided by the {@code volatile} field</li>
 *   <li>Concurrent sealing from multiple threads</li>
 * </ul>
 */
public class SealedSupplierTest {

    /**
     * Verify that a newly created {@code SealedSupplier} reports {@code false}
     * (i.e., not sealed) and never returns {@code null}.
     */
    @Test
    public void testGetInitiallyReturnsFalse() {
        SealedSupplier supplier = new SealedSupplier();

        // The supplier should initially be unsealed.
        Boolean result = supplier.get();
        assertNotNull("Result of get() must never be null", result);
        assertEquals("Initial state must be false", Boolean.FALSE, result);
        // Using identity check to confirm the exact Boolean constant is returned.
        assertSame("Initial Boolean instance should be Boolean.FALSE", Boolean.FALSE, result);
    }

    /**
     * After invoking {@code seal()}, {@code get()} must return {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();

        // Seal the supplier.
        supplier.seal();

        // Now get() must report true.
        Boolean result = supplier.get();
        assertNotNull(result);
        assertEquals(Boolean.TRUE, result);
        assertSame(Boolean.TRUE, result);
    }

    /**
     * Calling {@code seal()} more than once must not change the observable state
     * after the first call.
     */
    @Test
    public void testMultipleSealCallsLeaveStateTrue() {
        SealedSupplier supplier = new SealedSupplier();

        // First seal.
        supplier.seal();
        assertTrue(supplier.get());

        // Second seal – should be a no‑op but must keep the state true.
        supplier.seal();
        assertTrue(supplier.get());

        // Third seal – same expectation.
        supplier.seal();
        assertTrue(supplier.get());
    }

    /**
     * Verify that the {@code volatile} field provides visibility across threads.
     * One thread seals the supplier, another thread reads the state after a
     * synchronization point.
     */
    @Test
    public void testVisibilityAcrossThreads() throws InterruptedException {
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch sealLatch = new CountDownLatch(1);
        final CountDownLatch readLatch = new CountDownLatch(1);
        final AtomicReference<Boolean> observed = new AtomicReference<>(null);

        Thread sealer = new Thread(() -> {
            // Wait until the reader is ready.
            try {
                readLatch.await();
            } catch (InterruptedException ignored) { }
            supplier.seal();           // change the volatile field
            sealLatch.countDown();     // signal that seal is complete
        });

        Thread reader = new Thread(() -> {
            // Signal that we are about to read.
            readLatch.countDown();
            try {
                // Wait until the sealer has performed the seal.
                sealLatch.await();
            } catch (InterruptedException ignored) { }
            observed.set(supplier.get());
        });

        // Start both threads.
        reader.start();
        sealer.start();

        // Wait for both to finish.
        reader.join();
        sealer.join();

        // The reader must see the sealed state.
        assertNotNull("Reader should have observed a value", observed.get());
        assertTrue("Reader must see true after seal", observed.get());
    }

    /**
     * Stress test: concurrently invoke {@code seal()} from many threads.
     * After all threads complete, {@code get()} must be {@code true}.
     */
    @Test
    public void testConcurrentSealCalls() throws InterruptedException {
        final int THREAD_COUNT = 20;
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);

        for (int i = 0; i < THREAD_COUNT; i++) {
            new Thread(() -> {
                try {
                    // Ensure all threads start sealing at the same moment.
                    startLatch.await();
                } catch (InterruptedException ignored) { }
                supplier.seal();
                doneLatch.countDown();
            }).start();
        }

        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for all sealing threads to finish.
        doneLatch.await();

        // The final state must be sealed.
        assertTrue("After concurrent seals, supplier must be true", supplier.get());
    }
}
