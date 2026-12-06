package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit4 test suite for {@link SealedSupplier}.
 *
 * <p>All public and package‑private behaviour is exercised:
 * <ul>
 *   <li>Initial state is {@code false}.</li>
 *   <li>Calling {@code seal()} flips the state to {@code true}.</li>
 *   <li>Repeated calls to {@code seal()} are idempotent.</li>
 *   <li>Visibility of the {@code sealed} flag across threads (volatile semantics).</li>
 *   <li>The {@code get()} method never returns {@code null} and always returns a {@link Boolean} instance.</li>
 * </ul>
 */
public class SealedSupplierTest {

    /**
     * Verify that a newly constructed {@code SealedSupplier} reports {@code false}.
     */
    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        Boolean result = supplier.get();

        // The result must be a non‑null Boolean instance representing false.
        assertNotNull("get() should never return null", result);
        assertFalse("New supplier should be unsealed (false)", result);
        assertThat(result, Matchers.is(Boolean.FALSE));
    }

    /**
     * After invoking {@code seal()}, the supplier must report {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal(); // package‑private, accessible because test is in same package

        Boolean result = supplier.get();

        assertNotNull("get() should never return null after sealing", result);
        assertTrue("Supplier should be sealed (true) after seal()", result);
        assertThat(result, Matchers.is(Boolean.TRUE));
    }

    /**
     * Calling {@code seal()} multiple times must leave the state as {@code true}
     * and must not throw or change the outcome.
     */
    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        // First seal
        supplier.seal();
        Boolean first = supplier.get();
        assertTrue("First seal should set state to true", first);

        // Second seal – should have no adverse effect
        supplier.seal();
        Boolean second = supplier.get();
        assertTrue("Second seal should keep state true", second);
        assertSame("Both calls should return the same Boolean instance (TRUE)", first, second);
    }

    /**
     * Verify that the {@code sealed} flag is correctly published across threads.
     *
     * <p>We start several reader threads that continuously invoke {@code get()}
     * until they observe {@code true}. Meanwhile a writer thread invokes {@code seal()}
     * after a short pause. The test asserts that all readers eventually see {@code true},
     * confirming the volatile semantics of the {@code sealed} field.
     */
    @Test
    public void testThreadVisibilityOfSeal() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final int readerCount = 10;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(readerCount);
        final List<AtomicBoolean> observedTrue = new ArrayList<>();

        // Create and start reader threads
        for (int i = 0; i < readerCount; i++) {
            final AtomicBoolean sawTrue = new AtomicBoolean(false);
            observedTrue.add(sawTrue);
            Thread t = new Thread(() -> {
                try {
                    // Wait until all threads are ready
                    startLatch.await();
                    // Keep reading until true is observed
                    while (!sawTrue.get()) {
                        Boolean val = supplier.get();
                        if (Boolean.TRUE.equals(val)) {
                            sawTrue.set(true);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }, "Reader-" + i);
            t.start();
        }

        // Writer thread: sleep briefly then seal
        Thread writer = new Thread(() -> {
            try {
                // Ensure readers are blocked on startLatch
                Thread.sleep(50);
                startLatch.countDown(); // Release readers
                Thread.sleep(50); // Give readers a moment to observe false
                supplier.seal(); // Perform the state change
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Writer");
        writer.start();

        // Wait for all readers to finish (i.e., they observed true)
        boolean completed = doneLatch.await(5, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue("All reader threads should have observed the sealed state within timeout", completed);

        // Verify each reader indeed saw true
        for (int i = 0; i < observedTrue.size(); i++) {
            assertTrue("Reader " + i + " should have observed true after seal()", observedTrue.get(i).get());
        }
    }

    /**
     * Ensure that {@code get()} never returns {@code null} under any circumstances.
     */
    @Test
    public void testGetNeverReturnsNull() {
        SealedSupplier supplier = new SealedSupplier();

        // Before sealing
        assertNotNull("get() must not return null before sealing", supplier.get());

        // After sealing
        supplier.seal();
        assertNotNull("get() must not return null after sealing", supplier.get());
    }
}
