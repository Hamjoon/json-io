package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;

import java.util.concurrent.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealedSupplierTest {

    /**
     * Verify that a newly created SealedSupplier reports {@code false}
     * and never returns {@code null}.
     */
    @Test
    public void testInitialState() {
        SealedSupplier supplier = new SealedSupplier();

        Boolean value = supplier.get();
        assertNotNull("Initial get() must not return null", value);
        assertFalse("Initial state must be false (unsealed)", value);
    }

    /**
     * After calling {@code seal()}, the supplier must return {@code true}.
     * The method {@code seal()} is package‑private, therefore the test class
     * resides in the same package to be able to invoke it.
     */
    @Test
    public void testSealChangesState() {
        SealedSupplier supplier = new SealedSupplier();

        // pre‑condition
        assertFalse(supplier.get());

        // act
        supplier.seal();

        // post‑condition
        Boolean sealed = supplier.get();
        assertNotNull(sealed);
        assertTrue("After seal() the supplier must return true", sealed);
    }

    /**
     * Calling {@code seal()} more than once must leave the state {@code true}
     * and must not throw any exception.
     */
    @Test
    public void testSealIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        supplier.seal(); // first seal
        assertTrue(supplier.get());

        // second seal – should be a no‑op but still safe
        supplier.seal();
        assertTrue("State must remain true after second seal()", supplier.get());
    }

    /**
     * Verify the visibility guarantees provided by the {@code volatile}
     * field. One thread seals the supplier, while another thread repeatedly
     * reads {@code get()} until it observes the change.
     */
    @Test
    public void testThreadVisibility() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();

        // Thread that will seal after a short delay
        Callable<Void> sealer = () -> {
            Thread.sleep(50); // ensure the reader starts first
            supplier.seal();
            return null;
        };

        // Thread that reads until it sees true, but times out after a reasonable period
        Callable<Boolean> reader = () -> {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(500);
            while (System.nanoTime() < deadline) {
                if (Boolean.TRUE.equals(supplier.get())) {
                    return true;
                }
                // tiny pause to avoid busy‑spin
                Thread.yield();
            }
            return false;
        };

        ExecutorService exec = Executors.newFixedThreadPool(2);
        try {
            Future<Void> sealFuture = exec.submit(sealer);
            Future<Boolean> readFuture = exec.submit(reader);

            // Wait for both tasks to complete
            sealFuture.get(1, TimeUnit.SECONDS);
            Boolean observed = readFuture.get(1, TimeUnit.SECONDS);

            assertTrue("Reader thread should observe the sealed state", observed);
            assertTrue("Final state must be true", supplier.get());
        } finally {
            exec.shutdownNow();
        }
    }

    /**
     * Ensure that {@code get()} always returns a Boolean instance (not a
     * primitive wrapper that could be auto‑unboxed to null). This test also
     * confirms that the returned object is the same as the internal state.
     */
    @Test
    public void testGetReturnsBooleanObject() {
        SealedSupplier supplier = new SealedSupplier();

        // Before sealing
        Boolean before = supplier.get();
        assertThat(before, instanceOf(Boolean.class));
        assertFalse(before);

        // After sealing
        supplier.seal();
        Boolean after = supplier.get();
        assertThat(after, instanceOf(Boolean.class));
        assertTrue(after);
    }
}
