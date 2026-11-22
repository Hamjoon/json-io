package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealedSupplierTest {

    /**
     * List of public methods in {@link SealedSupplier}
     *
     * 1. {@code public Boolean get()}
     *
     * (Package‑private method {@code void seal()} is also exercised because the test class resides
     *  in the same package.)
     */

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    /** 
     * Verify that a newly created {@code SealedSupplier} reports {@code false}
     * before it is sealed.
     */
    @Test
    public void testGetReturnsFalseBeforeSeal() {
        SealedSupplier supplier = new SealedSupplier();
        Boolean result = supplier.get();
        assertNotNull("get() should never return null", result);
        assertFalse("Initially the supplier must be unsealed (false)", result);
    }

    /**
     * Verify that calling {@code seal()} flips the internal flag and that
     * subsequent calls to {@code get()} return {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();                     // package‑private, accessible from same package
        assertTrue("After seal() the supplier must return true", supplier.get());
    }

    /**
     * Ensure that {@code seal()} is idempotent – calling it more than once
     * does not change the result after the first call.
     */
    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();
        assertTrue(supplier.get());          // first seal
        supplier.seal();                     // second seal – should have no adverse effect
        assertTrue("Repeated seal() must keep the state true", supplier.get());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / concurrency tests
     * ---------------------------------------------------------------------- */

    /**
     * Simulate a simple race condition where multiple threads invoke {@code seal()}
     * concurrently. After all threads have finished, the supplier must still report
     * {@code true}. This also exercises the {@code volatile} field semantics.
     */
    @Test
    public void testConcurrentSeal() throws InterruptedException {
        final SealedSupplier supplier = new SealedSupplier();
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(supplier::seal);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        assertTrue("After concurrent seal() calls the supplier must be true", supplier.get());
    }

    /**
     * Verify that {@code get()} always returns a non‑null {@link Boolean}
     * object, even after many seal operations. This guards against accidental
     * changes that could introduce a {@code null} return.
     */
    @Test
    public void testGetNeverReturnsNull() {
        SealedSupplier supplier = new SealedSupplier();
        // Before sealing
        assertNotNull("get() should never return null (pre‑seal)", supplier.get());

        // Seal many times
        for (int i = 0; i < 5; i++) {
            supplier.seal();
            assertNotNull("get() should never return null (post‑seal)", supplier.get());
        }
    }

    /* ----------------------------------------------------------------------
     * Exception handling – there are no checked/unchecked exceptions thrown
     * by the current implementation, but we assert that no exception is
     * propagated when invoking the methods.
     * ---------------------------------------------------------------------- */

    @Test
    public void testMethodsDoNotThrow() {
        SealedSupplier supplier = new SealedSupplier();
        try {
            supplier.get();    // should not throw
            supplier.seal();   // should not throw
        } catch (Exception e) {
            fail("No method in SealedSupplier should throw an exception, but caught: " + e);
        }
    }
}
