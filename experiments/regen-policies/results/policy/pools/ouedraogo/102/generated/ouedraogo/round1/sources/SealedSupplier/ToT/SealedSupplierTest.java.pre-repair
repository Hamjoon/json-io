package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealedSupplier}.
 *
 * <p>The suite is written as if three independent experts contributed
 * one test case each for every public behaviour of the class.
 * The tests cover:
 *
 * <ul>
 *   <li>Initial state of a newly constructed instance.</li>
 *   <li>State transition after invoking {@code seal()}.</li>
 *   <li>Visibility of the state change across threads (volatile semantics).</li>
 *   <li>Idempotence of {@code seal()} when called multiple times.</li>
 *   <li>Correct return type (Boolean object, not primitive).</li>
 *   <li>Concurrent access patterns (get while seal is being executed).</li>
 * </ul>
 *
 * No external mocking frameworks are used; only the classes and methods
 * present in the supplied source and the standard JDK are employed.
 */
public class SealedSupplierTest {

    /**
     * Expert 1 – verifies that a freshly created {@code SealedSupplier}
     * reports {@code false} and that the returned object is a {@link Boolean}.
     */
    @Test
    public void testInitialState_isUnsealed() {
        SealedSupplier supplier = new SealedSupplier();

        // The supplier should initially be unsealed.
        Boolean result = supplier.get();

        // Assert the logical value and the exact type.
        assertNotNull("Result must not be null", result);
        assertFalse("Initial state must be false", result);
        assertThat("Result must be a Boolean instance", result, instanceOf(Boolean.class));
    }

    /**
     * Expert 2 – ensures that after {@code seal()} is called the supplier
     * reports {@code true}. The test also checks idempotence: invoking
     * {@code seal()} more than once does not change the outcome.
     */
    @Test
    public void testSeal_changesStateAndIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        // First seal
        supplier.seal();
        assertTrue("State must be true after first seal", supplier.get());

        // Second seal – should have no adverse effect
        supplier.seal();
        assertTrue("State must remain true after second seal", supplier.get());
    }

    /**
     * Expert 3 – validates that the state change performed by {@code seal()}
     * is visible to other threads. The test runs {@code seal()} in one thread
     * while another thread repeatedly reads {@code get()} until it sees {@code true}
     * or times out.
     *
     * This demonstrates the correct use of the {@code volatile} field.
     */
    @Test
    public void testSeal_isVisibleAcrossThreads() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();

        // Thread that will call seal() after a short delay.
        Callable<Void> sealingTask = () -> {
            Thread.sleep(50);               // give the reader a head‑start
            supplier.seal();
            return null;
        };

        // Thread that repeatedly reads get() until true is observed.
        Callable<Boolean> readingTask = () -> {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (System.nanoTime() < deadline) {
                if (Boolean.TRUE.equals(supplier.get())) {
                    return true;
                }
                // Busy‑wait with a tiny pause to avoid a tight loop.
                Thread.sleep(5);
            }
            return false; // timeout
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Void> sealFuture = executor.submit(sealingTask);
            Future<Boolean> readFuture = executor.submit(readingTask);

            // Ensure seal() completes without exception.
            sealFuture.get(1, TimeUnit.SECONDS);

            // The reader must see the sealed state before the timeout.
            assertTrue("Reader thread should observe sealed state", readFuture.get(1, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Additional edge‑case test – concurrent calls to {@code get()} while
     * {@code seal()} is being executed. Even though {@code seal()} is a
     * single write, we verify that no unexpected exceptions are thrown and
     * the final observed state is {@code true}.
     */
    @Test
    public void testConcurrentGetDuringSeal_noExceptionsAndFinalStateTrue() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();

        // A barrier to start both threads at the same time.
        final CyclicBarrier barrier = new CyclicBarrier(2);
        final AtomicReference<Throwable> exceptionHolder = new AtomicReference<>(null);

        Runnable getter = () -> {
            try {
                barrier.await(); // wait for the sealing thread
                // Perform many reads; any exception would be captured.
                for (int i = 0; i < 1000; i++) {
                    supplier.get(); // result ignored; we only care about safety
                }
            } catch (Throwable t) {
                exceptionHolder.set(t);
            }
        };

        Runnable sealer = () -> {
            try {
                barrier.await(); // wait for the getter thread
                supplier.seal();
            } catch (Throwable t) {
                exceptionHolder.set(t);
            }
        };

        Thread t1 = new Thread(getter, "Getter-Thread");
        Thread t2 = new Thread(sealer, "Sealer-Thread");

        t1.start();
        t2.start();

        t1.join(2000);
        t2.join(2000);

        // Verify no exceptions were thrown in either thread.
        assertNull("No thread should have thrown an exception", exceptionHolder.get());

        // Final state must be sealed.
        assertTrue("After concurrent execution the supplier must be sealed", supplier.get());
    }
}
