package com.cedarsoftware.io;

// Required imports for the tests
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealedSupplier}.
 *
 * <p>These tests cover:
 * <ul>
 *   <li>Default state of a newly created instance.</li>
 *   <li>State transition after invoking {@code seal()}.</li>
 *   <li>Idempotence of {@code seal()} (multiple calls do not change behaviour).</li>
 *   <li>Correct implementation of {@link Supplier} (return type, assignment compatibility).</li>
 *   <li>Visibility guarantees provided by the {@code volatile} field under concurrent access.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; all objects are real instances created via their public
 * constructors or factory methods, respecting the constraints of the prompt.
 */
public class SealedSupplierTest {

    /**
     * Verify that a freshly constructed {@code SealedSupplier} reports {@code false}
     * (i.e., not sealed) when {@code get()} is called.
     */
    @Test
    public void testInitialStateReturnsFalse() {
        SealedSupplier supplier = new SealedSupplier();

        // The supplier should initially be un‑sealed.
        Boolean result = supplier.get();
        assertNotNull("get() must never return null", result);
        assertFalse("Initial state must be false (un‑sealed)", result);
    }

    /**
     * After calling {@code seal()}, {@code get()} must return {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();

        // Pre‑condition: not sealed.
        assertFalse(supplier.get());

        // Seal the supplier.
        supplier.seal();

        // Post‑condition: sealed.
        assertTrue("After seal() the supplier must report true", supplier.get());
    }

    /**
     * Calling {@code seal()} more than once must not alter the observable behaviour.
     * The method is idempotent.
     */
    @Test
    public void testSealIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        // First seal – should turn true.
        supplier.seal();
        assertTrue(supplier.get());

        // Subsequent seals must leave the state unchanged.
        supplier.seal();
        supplier.seal();
        assertTrue("Repeated seal() calls must keep the state true", supplier.get());
    }

    /**
     * The class implements {@link Supplier}<Boolean>. This test confirms that an
     * instance can be assigned to a {@code Supplier<Boolean>} reference and that
     * the {@code get()} contract matches the interface definition.
     */
    @Test
    public void testSupplierInterfaceCompatibility() {
        Supplier<Boolean> supplier = new SealedSupplier(); // implicit up‑cast
        assertFalse("Initially the Supplier must return false", supplier.get());

        // Cast back and seal, then verify via the interface reference.
        ((SealedSupplier) supplier).seal();
        assertTrue("After sealing, the Supplier must return true", supplier.get());
    }

    /**
     * Concurrency test verifying that the {@code volatile} field provides visibility
     * guarantees across threads. One thread repeatedly reads {@code get()} while the
     * main thread performs {@code seal()}. The reader thread must eventually observe
     * the change.
     *
     * @throws Exception if the latch times out (indicating a visibility failure)
     */
    @Test
    public void testConcurrentSealVisibility() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch observedTrue = new CountDownLatch(1);
        final CountDownLatch readyToSeal = new CountDownLatch(1);

        // Reader thread: polls until it sees true, then counts down the latch.
        Thread reader = new Thread(() -> {
            // Signal that the thread has started and is about to poll.
            readyToSeal.countDown();
            while (!supplier.get()) {
                // Busy‑wait; intentionally simple for the test.
                Thread.yield();
            }
            observedTrue.countDown();
        }, "SealedSupplier-Reader");

        reader.start();

        // Ensure the reader is actively polling before we seal.
        assertTrue("Reader thread did not start in time",
                readyToSeal.await(1, TimeUnit.SECONDS));

        // Give the reader a moment to enter the loop.
        Thread.sleep(50);

        // Seal the supplier – the volatile write must become visible to the reader.
        supplier.seal();

        // Verify that the reader observed the change within a reasonable time.
        assertTrue("Reader thread did not observe sealed state within timeout",
                observedTrue.await(2, TimeUnit.SECONDS));

        // Clean‑up: ensure the thread finishes.
        reader.join(100);
        assertFalse("Reader thread should have terminated", reader.isAlive());
    }
}
