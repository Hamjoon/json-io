package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Unit tests for {@link SealedSupplier}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract of {@code get()}</li>
 *   <li>Behaviour of the package‑private {@code seal()} method</li>
 *   <li>Idempotence of {@code seal()}</li>
 *   <li>Thread‑safety guarantees offered by the {@code volatile} field</li>
 * </ul>
 */
public class SealedSupplierTest {

    /**
     * Verify that a newly created supplier reports {@code false}
     * (i.e., not sealed) and never returns {@code null}.
     */
    @Test
    public void testInitialState() {
        SealedSupplier supplier = new SealedSupplier();
        Boolean result = supplier.get();

        // The result must be non‑null and false by default.
        assertNotNull("get() should never return null", result);
        assertFalse("New supplier must not be sealed", result);
    }

    /**
     * After invoking {@code seal()}, the supplier must report {@code true}.
     */
    @Test
    public void testSealChangesState() {
        SealedSupplier supplier = new SealedSupplier();

        // pre‑condition
        assertFalse(supplier.get());

        // seal the supplier (package‑private, but test is in the same package)
        supplier.seal();

        // post‑condition
        assertTrue("seal() should set the state to true", supplier.get());
    }

    /**
     * Calling {@code seal()} more than once must not toggle the state back to {@code false}
     * and must leave the state unchanged after the first call.
     */
    @Test
    public void testSealIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        supplier.seal();               // first seal
        assertTrue(supplier.get());    // must be true

        supplier.seal();               // second seal – should be a no‑op
        assertTrue("seal() must be idempotent", supplier.get());
    }

    /**
     * The supplier implements {@link java.util.function.Supplier},
     * therefore it should be usable wherever a Supplier<Boolean> is required.
     */
    @Test
    public void testSupplierFunctionalInterface() {
        SealedSupplier supplier = new SealedSupplier();

        // Use it as a Supplier<Boolean>
        java.util.function.Supplier<Boolean> func = supplier;
        assertFalse(func.get());

        supplier.seal();
        assertTrue(func.get());
    }

    /**
     * Concurrency test: multiple threads call {@code get()} while another thread calls {@code seal()}.
     * Because the {@code sealed} field is {@code volatile}, all threads must eventually observe the
     * sealed state as {@code true}.
     */
    @Test
    public void testConcurrentSealAndGet() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final int readerThreads = 10;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(readerThreads);
        final AtomicReference<Throwable> error = new AtomicReference<>(null);

        // Reader threads that repeatedly call get()
        for (int i = 0; i < readerThreads; i++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // wait for the seal thread to start
                    // Loop until we see the sealed flag become true
                    while (!supplier.get()) {
                        // busy‑wait – acceptable for a short test
                        Thread.yield();
                    }
                } catch (Throwable t) {
                    error.set(t);
                } finally {
                    doneLatch.countDown();
                }
            }, "Reader-" + i).start();
        }

        // Thread that performs the seal operation
        Thread sealer = new Thread(() -> {
            try {
                startLatch.await(); // ensure all readers are ready
                supplier.seal();    // perform the state change
            } catch (Throwable t) {
                error.set(t);
            }
        }, "Sealer");
        sealer.start();

        // Release all threads simultaneously
        startLatch.countDown();

        // Wait for readers to finish
        doneLatch.await();

        // Verify no unexpected exception occurred
        if (error.get() != null) {
            fail("Unexpected exception in concurrent test: " + error.get());
        }

        // Final assertion – supplier must be sealed
        assertTrue("Supplier should be sealed after concurrent execution", supplier.get());
    }
}
