package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SealedSupplierTest {

    /**
     * Verify that a newly created SealedSupplier reports {@code false}
     * for {@code get()} (i.e., it is not sealed).
     */
    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        Boolean result = supplier.get();
        assertNotNull("get() should never return null", result);
        assertThat("New supplier must be unsealed", result, is(false));
    }

    /**
     * Verify that invoking {@code seal()} changes the state to {@code true}
     * and that subsequent calls to {@code get()} keep returning {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();

        // before sealing
        assertThat(supplier.get(), is(false));

        // seal once
        supplier.seal();
        assertThat(supplier.get(), is(true));

        // seal again – should remain true (idempotent)
        supplier.seal();
        assertThat(supplier.get(), is(true));
    }

    /**
     * Verify that calling {@code seal()} multiple times does not throw
     * any exception and the state remains {@code true}.
     */
    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        // first seal
        supplier.seal();
        assertTrue(supplier.get());

        // repeat many times
        for (int i = 0; i < 10; i++) {
            supplier.seal(); // should be a no‑op
            assertTrue("Seal should remain true after repeated calls", supplier.get());
        }
    }

    /**
     * Concurrency test: while one thread calls {@code seal()}, another thread
     * repeatedly reads {@code get()}. After the sealing thread finishes,
     * the reading thread must eventually observe {@code true}.
     *
     * This does not guarantee absolute thread‑safety (the class is simple),
     * but it validates that the {@code volatile} flag behaves as expected.
     */
    @Test
    public void testConcurrentSealAndGet() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();

        // Thread that repeatedly reads the flag
        final boolean[] observedTrue = {false};
        Thread reader = new Thread(() -> {
            while (!observedTrue[0]) {
                Boolean val = supplier.get();
                if (Boolean.TRUE.equals(val)) {
                    observedTrue[0] = true;
                }
            }
        });

        // Thread that seals after a short pause
        Thread sealer = new Thread(() -> {
            try {
                Thread.sleep(50); // give reader a chance to start
            } catch (InterruptedException ignored) {
            }
            supplier.seal();
        });

        reader.start();
        sealer.start();

        // Wait for both threads to finish (with timeout to avoid hanging)
        sealer.join(500);
        reader.join(500);

        assertTrue("Reader should have observed true after seal()", observedTrue[0]);
        assertTrue("Final state must be true", supplier.get());
    }

    /**
     * Verify that {@code get()} never returns {@code null} even after sealing.
     */
    @Test
    public void testGetNeverReturnsNull() {
        SealedSupplier supplier = new SealedSupplier();

        // before sealing
        assertNotNull("get() before seal must not be null", supplier.get());

        // after sealing
        supplier.seal();
        assertNotNull("get() after seal must not be null", supplier.get());
    }
}
