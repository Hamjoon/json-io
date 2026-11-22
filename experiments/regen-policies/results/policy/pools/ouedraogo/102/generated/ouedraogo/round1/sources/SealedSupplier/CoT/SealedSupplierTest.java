package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.*;

public class SealedSupplierTest {

    /**
     * List of public (and package‑private) methods in {@link SealedSupplier}
     *
     * <pre>
     * public Boolean get()
     * void seal()
     * </pre>
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testGetReturnsFalseBeforeSeal() {
        SealedSupplier supplier = new SealedSupplier();
        // initial state must be false (unsealed)
        assertEquals(Boolean.FALSE, supplier.get());
    }

    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();                     // package‑private, accessible because test is in same package
        assertEquals(Boolean.TRUE, supplier.get());
    }

    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();
        Boolean first = supplier.get();
        supplier.seal(); // second call should not change the state
        Boolean second = supplier.get();
        assertEquals(first, Boolean.TRUE);
        assertEquals(second, Boolean.TRUE);
    }

    // -----------------------------------------------------------------
    // Edge‑case & concurrency tests
    // -----------------------------------------------------------------

    @Test
    public void testMultipleSealCallsDoNotToggleState() {
        SealedSupplier supplier = new SealedSupplier();
        for (int i = 0; i < 5; i++) {
            supplier.seal();
            assertEquals(Boolean.TRUE, supplier.get());
        }
    }

    @Test
    public void testConcurrentSealAndGet() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();

        // A thread that repeatedly calls get()
        Callable<Boolean> getter = () -> {
            // loop until we see true, otherwise keep reading false
            for (int i = 0; i < 1000; i++) {
                if (supplier.get()) {
                    return true;
                }
                Thread.yield();
            }
            return supplier.get(); // final read
        };

        // A thread that calls seal() once
        Runnable sealer = supplier::seal;

        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Boolean> getResult = exec.submit(getter);
        Future<?> sealResult = exec.submit(sealer);

        // Wait for both tasks to finish
        sealResult.get(1, TimeUnit.SECONDS);
        Boolean gotTrue = getResult.get(1, TimeUnit.SECONDS);

        // After sealing, get() must return true
        assertTrue(gotTrue);
        assertEquals(Boolean.TRUE, supplier.get());

        exec.shutdownNow();
    }

    // -----------------------------------------------------------------
    // Defensive tests (no exceptions expected, but verify behaviour)
    // -----------------------------------------------------------------

    @Test
    public void testGetNeverReturnsNull() {
        SealedSupplier supplier = new SealedSupplier();
        assertNotNull("get() should never return null before seal", supplier.get());
        supplier.seal();
        assertNotNull("get() should never return null after seal", supplier.get());
    }

    @Test
    public void testSealDoesNotThrowWhenCalledMultipleTimesConcurrently() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();

        // Submit many seal() calls concurrently
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(supplier::seal));
        }

        // Ensure all complete without exception
        for (Future<?> f : futures) {
            f.get(1, TimeUnit.SECONDS); // will re‑throw any exception that occurred
        }

        // Final state must be true
        assertEquals(Boolean.TRUE, supplier.get());

        exec.shutdownNow();
    }
}
