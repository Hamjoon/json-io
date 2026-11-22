package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Unit tests for {@link SealedSupplier}.
 *
 * The class under test is deliberately tiny – it only stores a volatile boolean flag
 * and exposes it via {@link SealedSupplier#get()} and {@link SealedSupplier#seal()}.
 *
 * The tests cover:
 * <ul>
 *   <li>Initial state (should be {@code false})</li>
 *   <li>State after invoking {@code seal()}</li>
 *   <li>Idempotence of {@code seal()}</li>
 *   <li>Visibility guarantees across threads (volatile semantics)</li>
 * </ul>
 */
public class SealedSupplierTest {

    /**
     * Verify that a newly created {@code SealedSupplier} reports {@code false}
     * before any sealing occurs.
     */
    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        // get() returns a Boolean object; we expect Boolean.FALSE
        Boolean result = supplier.get();
        assertNotNull("Result should never be null", result);
        assertFalse("New supplier must be unsealed (false)", result);
        // also verify with Hamcrest matcher for demonstration
        assertThat(result, is(false));
    }

    /**
     * After calling {@code seal()}, the supplier must return {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal(); // package‑private, accessible because test is in same package
        assertTrue("Supplier should be sealed after seal()", supplier.get());
        assertThat(supplier.get(), is(true));
    }

    /**
     * Calling {@code seal()} multiple times must not change the result after the first call.
     */
    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();
        Boolean first = supplier.get();
        supplier.seal(); // second call – should have no effect
        Boolean second = supplier.get();

        assertTrue("First seal should set flag to true", first);
        assertTrue("Second seal must leave flag true", second);
        assertSame("Both calls should return the same Boolean instance (Boolean.TRUE)", first, second);
    }

    /**
     * Verify that the {@code sealed} flag is visible across threads.
     * One thread seals the supplier, while many other threads repeatedly read the flag.
     * The reading threads should eventually see {@code true}.
     */
    @Test
    public void testVolatileVisibilityAcrossThreads() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final int readerCount = 10;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(readerCount);
        final AtomicBoolean sawTrue = new AtomicBoolean(false);
        final AtomicReference<Exception> error = new AtomicReference<>(null);

        // Create reader threads that wait for the start signal, then poll get()
        for (int i = 0; i < readerCount; i++) {
            Thread t = new Thread(() -> {
                try {
                    startLatch.await(); // wait until all threads are ready
                    // Keep polling until we see true or the test times out
                    while (!sawTrue.get()) {
                        if (Boolean.TRUE.equals(supplier.get())) {
                            sawTrue.set(true);
                        }
                        // small pause to avoid busy‑spin hogging CPU
                        Thread.sleep(5);
                    }
                } catch (Exception e) {
                    error.set(e);
                } finally {
                    doneLatch.countDown();
                }
            }, "Reader-" + i);
            t.start();
        }

        // Ensure all reader threads are ready, then seal the supplier
        Thread.sleep(20); // give readers a moment to start and block on latch
        startLatch.countDown(); // release readers
        // Slight delay before sealing to increase the chance readers read false first
        Thread.sleep(20);
        supplier.seal();

        // Wait for all readers to finish (they exit once they see true)
        boolean completed = doneLatch.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue("Reader threads should finish after seeing sealed state", completed);
        assertNull("No thread should have thrown an exception", error.get());
        assertTrue("At least one reader must have observed true", sawTrue.get());
        // Final sanity check from the main thread
        assertTrue("Main thread sees sealed flag as true", supplier.get());
    }

    /**
     * Verify that {@code get()} always returns a {@link Boolean} (not a primitive)
     * and that the same cached Boolean instance is used (Boolean.FALSE / Boolean.TRUE).
     */
    @Test
    public void testGetReturnsBooleanObjects() {
        SealedSupplier supplier = new SealedSupplier();

        // Before sealing – should be Boolean.FALSE
        Boolean before = supplier.get();
        assertEquals("Before sealing, get() must return Boolean.FALSE", Boolean.FALSE, before);
        assertSame("Should be the canonical Boolean.FALSE instance", Boolean.FALSE, before);

        // After sealing – should be Boolean.TRUE
        supplier.seal();
        Boolean after = supplier.get();
        assertEquals("After sealing, get() must return Boolean.TRUE", Boolean.TRUE, after);
        assertSame("Should be the canonical Boolean.TRUE instance", Boolean.TRUE, after);
    }
}
