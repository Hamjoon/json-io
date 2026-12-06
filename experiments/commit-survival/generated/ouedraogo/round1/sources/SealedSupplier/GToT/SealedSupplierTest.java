package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealedSupplier}.
 *
 * <p>Test coverage includes:
 * <ul>
 *   <li>Verification of the default (unsealed) state.</li>
 *   <li>Behaviour after invoking the package‑private {@code seal()} method.</li>
 *   <li>Idempotence of {@code seal()} (multiple calls do not change the result).</li>
 *   <li>Visibility of the sealed flag across threads (the {@code volatile} field).</li>
 *   <li>Null‑reference handling (expected {@link NullPointerException}).</li>
 * </ul>
 *
 * The {@code seal()} method is package‑private; the tests reach it via reflection
 * because the class under test does not expose it publicly.
 */
public class SealedSupplierTest {

    /**
     * The supplier should report {@code false} before it is sealed.
     */
    @Test
    public void testGetInitiallyReturnsFalse() {
        SealedSupplier supplier = new SealedSupplier();
        Boolean result = supplier.get();
        assertNotNull("Result must never be null", result);
        assertFalse("Initially sealed flag must be false", result);
    }

    /**
     * After invoking {@code seal()}, {@code get()} must return {@code true}.
     */
    @Test
    public void testSealChangesGetToTrue() throws Exception {
        SealedSupplier supplier = new SealedSupplier();

        // Call the package‑private seal() via reflection.
        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(supplier);

        assertTrue("After seal, get() must return true", supplier.get());
    }

    /**
     * Calling {@code seal()} more than once must not change the outcome
     * (the operation is idempotent).
     */
    @Test
    public void testSealIdempotent() throws Exception {
        SealedSupplier supplier = new SealedSupplier();

        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(supplier);   // first seal
        sealMethod.invoke(supplier);   // second seal – should have no side‑effect

        assertTrue("Sealed flag must stay true after repeated seal()", supplier.get());
    }

    /**
     * Ensure that the {@code volatile} field provides the expected visibility
     * guarantees when the supplier is sealed from another thread.
     */
    @Test
    public void testConcurrentSealVisibility() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();

        Thread sealingThread = new Thread(() -> {
            try {
                Method m = SealedSupplier.class.getDeclaredMethod("seal");
                m.setAccessible(true);
                m.invoke(supplier);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        sealingThread.start();
        sealingThread.join(); // wait for sealing to complete

        assertTrue("Sealed flag must be visible to the main thread after sealing in another thread",
                supplier.get());
    }

    /**
     * A direct call on a {@code null} reference must throw {@link NullPointerException}.
     * This test documents the expected failure mode for client code that might
     * inadvertently hold a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testGetOnNullReferenceThrowsNPE() {
        SealedSupplier supplier = null;
        // The following line will throw NPE before any method body is entered.
        supplier.get();
    }
}
