package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.*;
import java.util.stream.Stream;
import java.lang.reflect.InaccessibleObjectException;

@ExtendWith(MockitoExtension.class)
class SealedSupplier_seal_Test {

    private SealedSupplier sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        sealedSupplier = new SealedSupplier();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up per‑test state if needed (none required here).
        sealedSupplier = null;
    }

    // Helper to provide a fresh SealedSupplier for each parameterized invocation
    private static Stream<SealedSupplier> supplierProvider() {
        return Stream.of(new SealedSupplier());
    }

    @Test
    @DisplayName("seal() should change the supplier state to true")
    void testSealChangesState() {
        // Given: a newly created supplier (not sealed)
        assertFalse(sealedSupplier.get(), "Supplier should initially be unsealed (false)");
        // When: seal() is invoked
        sealedSupplier.seal();
        // Then: the supplier reports a sealed state
        assertTrue(sealedSupplier.get(), "Supplier should be sealed (true) after seal() is called");
    }

    @Test
    @DisplayName("seal() is idempotent – multiple calls keep the state sealed")
    void testSealIdempotent() {
        // Given: supplier not sealed
        assertFalse(sealedSupplier.get());
        // When: seal() is called twice
        sealedSupplier.seal();
        sealedSupplier.seal();
        // Then: supplier remains sealed
        assertTrue(sealedSupplier.get(), "Supplier should remain sealed after multiple seal() calls");
    }

    @Test
    @DisplayName("supplier.get() returns false before any call to seal()")
    void testInitiallyUnsealed() {
        assertFalse(sealedSupplier.get(), "A freshly instantiated SealedSupplier must report false before sealing");
    }

    @Test
    @DisplayName("Repeated get() calls before sealing always return false")
    void testRepeatedGetBeforeSeal() {
        for (int i = 0; i < 5; i++) {
            assertFalse(sealedSupplier.get(), "get() should consistently return false before seal()");
        }
    }

    @Test
    @DisplayName("After a single seal(), subsequent get() always returns true")
    void testGetAfterSealRemainsTrue() {
        sealedSupplier.seal();
        for (int i = 0; i < 5; i++) {
            assertTrue(sealedSupplier.get(), "After sealing, get() must always return true");
        }
    }

    @Test
    @DisplayName("Concurrent invocations of seal() from multiple threads result in true")
    void testConcurrentSeal() throws InterruptedException, ExecutionException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Each thread will wait on startLatch, then invoke seal()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    sealedSupplier.seal();
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all to finish
        doneLatch.await();
        executor.shutdownNow();
        assertTrue(sealedSupplier.get(), "After concurrent seal() calls, the supplier must be sealed (true)");
    }

    @Test
    @DisplayName("Sealing one instance does not affect another independent instance")
    void testInstanceIsolation() {
        SealedSupplier other = new SealedSupplier();
        // Seal the first instance only
        sealedSupplier.seal();
        assertTrue(sealedSupplier.get(), "First instance should be sealed");
        assertFalse(other.get(), "Second instance must remain unsealed");
    }

    @Test
    @DisplayName("Calling seal() via reflection (setAccessible true) works without exception")
    void testReflectiveSealSuccess() throws Exception {
        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        // The method is package‑private; we explicitly make it accessible.
        sealMethod.setAccessible(true);
        sealMethod.invoke(sealedSupplier);
        assertTrue(sealedSupplier.get(), "Reflectively invoking seal() must set the sealed flag to true");
    }

    @Test
    @DisplayName("IllegalAccessException when invoking seal() via reflection without setAccessible(true)")
    @Disabled("In the same package the call succeeds; this test demonstrates the expected exception when called from another package.")
    void testReflectiveSealIllegalAccess() throws Exception {
        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        // Do NOT call setAccessible(true) – expect IllegalAccessException
        assertThrows(IllegalAccessException.class, () -> sealMethod.invoke(sealedSupplier));
    }

    @Test
    @DisplayName("InvocationTargetException wrapping NullPointerException when target is null")
    void testReflectiveSealNullTarget() throws Exception {
        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> sealMethod.invoke(null));
        assertTrue(ite.getCause() instanceof NullPointerException, "Cause should be NullPointerException when invoking an instance method with a null target");
    }

    @Test
    @DisplayName("SecurityException when a SecurityManager denies reflective access")
    @Disabled("SecurityManager is deprecated and typically disabled; enable this test only in environments where a SecurityManager is active.")
    void testReflectiveSealSecurityException() throws Exception {
        // Install a SecurityManager that forbids reflective access to non‑public members.
        System.setSecurityManager(new SecurityManager() {

            // No @Override needed – method signature matches the superclass.
            protected void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == SealedSupplier.class && which == java.lang.reflect.Member.DECLARED) {
                    throw new SecurityException("Reflective access denied");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }
        });
        try {
            Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
            // Even with setAccessible(true) the SecurityManager should block it.
            sealMethod.setAccessible(true);
            assertThrows(SecurityException.class, () -> sealMethod.invoke(sealedSupplier));
        } finally {
            // restore default
            System.setSecurityManager(null);
        }
    }

    @Test
    @DisplayName("InaccessibleObjectException when module system blocks reflective access")
    @Disabled("Requires running on the JPMS with the module containing SealedSupplier not opened; not applicable in the default class‑path execution.")
    void testReflectiveSealInaccessibleObjectException() throws Exception {
        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        // Attempt to make it accessible – should throw InaccessibleObjectException on JPMS
        assertThrows(InaccessibleObjectException.class, () -> sealMethod.setAccessible(true));
    }

    @ParameterizedTest(name = "{index} => repeated get() before seal returns false")
    @MethodSource("supplierProvider")
    @DisplayName("Repeated get() before seal() always returns false (parameterized)")
    void testRepeatedGetBeforeSealParameterized(SealedSupplier supplier) {
        for (int i = 0; i < 3; i++) {
            assertFalse(supplier.get(), "Before sealing, get() must return false");
        }
    }

    @ParameterizedTest(name = "{index} => after seal(), get() always true")
    @MethodSource("supplierProvider")
    @DisplayName("After seal(), get() always returns true (parameterized)")
    void testGetAfterSealParameterized(SealedSupplier supplier) {
        supplier.seal();
        for (int i = 0; i < 3; i++) {
            assertTrue(supplier.get(), "After sealing, get() must return true");
        }
    }
}
