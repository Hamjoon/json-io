package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealedSupplier_get_Test {

    private SealedSupplier sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        sealedSupplier = new SealedSupplier();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        sealedSupplier = null;
    }

    // “unsealed → false” and “sealed → true” expectations.
    static Stream<Arguments> simpleStateProvider() {
        return Stream.of(Arguments.of(false, false, "fresh instance should be false"), Arguments.of(true, true, "sealed instance should be true"));
    }

    @Test
    void get_returnsFalseWhenNotSealed() {
        // given – a newly constructed SealedSupplier (set up in @BeforeEach)
        // when
        Boolean result = sealedSupplier.get();
        // then
        assertFalse(result, "get() should return false before the supplier is sealed");
    }

    @Test
    void get_returnsTrueAfterSeal() {
        // given – a newly constructed SealedSupplier (set up in @BeforeEach)
        // when
        // package‑private method, accessible because test is in the same package
        sealedSupplier.seal();
        Boolean result = sealedSupplier.get();
        // then
        assertTrue(result, "get() should return true after the supplier has been sealed");
    }

    @Test
    void get_returnsTrueWhenSealedTwice_idempotentSeal() {
        // Seal the instance twice – the second call must have no adverse effect.
        sealedSupplier.seal();
        // second seal, should be idempotent
        sealedSupplier.seal();
        assertTrue(sealedSupplier.get(), "get() should still return true after sealing twice");
    }

    @Test
    void twoSeparateInstances_bothUnsealed() {
        SealedSupplier s1 = new SealedSupplier();
        SealedSupplier s2 = new SealedSupplier();
        assertFalse(s1.get(), "First instance should be unsealed");
        assertFalse(s2.get(), "Second instance should be unsealed");
    }

    @Test
    void twoSeparateInstances_oneSealed() {
        SealedSupplier s1 = new SealedSupplier();
        SealedSupplier s2 = new SealedSupplier();
        // only seal the second instance
        s2.seal();
        assertFalse(s1.get(), "First instance should remain unsealed");
        assertTrue(s2.get(), "Second instance should be sealed");
    }

    @Test
    void get_multipleCalls_unsealedAlwaysFalse() {
        for (int i = 0; i < 3; i++) {
            assertFalse(sealedSupplier.get(), "Unsealed supplier must return false on call #" + (i + 1));
        }
    }

    @Test
    void get_multipleCalls_afterSealAlwaysTrue() {
        sealedSupplier.seal();
        for (int i = 0; i < 3; i++) {
            assertTrue(sealedSupplier.get(), "Sealed supplier must return true on call #" + (i + 1));
        }
    }

    @Test
    void get_stateTransition_unsealedThenSealed() {
        assertFalse(sealedSupplier.get(), "Initially unsealed");
        sealedSupplier.seal();
        assertTrue(sealedSupplier.get(), "Should be true after seal");
    }

    @Test
    void get_idempotentSealAfterAlreadySealed() {
        sealedSupplier.seal();
        assertTrue(sealedSupplier.get(), "First seal should make it true");
        // second seal – should stay true
        sealedSupplier.seal();
        assertTrue(sealedSupplier.get(), "Second seal must keep it true");
    }

    @Test
    void get_neverReturnsNull() {
        assertNotNull(sealedSupplier.get(), "get() must never return null for unsealed instance");
        sealedSupplier.seal();
        assertNotNull(sealedSupplier.get(), "get() must never return null for sealed instance");
    }

    @Test
    void get_returnsCanonicalBooleanFalse() {
        Boolean result = sealedSupplier.get();
        assertSame(Boolean.FALSE, result, "Unsealed supplier should return Boolean.FALSE");
    }

    @Test
    void get_returnsCanonicalBooleanTrue() {
        sealedSupplier.seal();
        Boolean result = sealedSupplier.get();
        assertSame(Boolean.TRUE, result, "Sealed supplier should return Boolean.TRUE");
    }

    @Test
    void threeInstances_mixedSealing_isolated() {
        SealedSupplier a = new SealedSupplier();
        SealedSupplier b = new SealedSupplier();
        SealedSupplier c = new SealedSupplier();
        // seal A
        a.seal();
        // B stays unsealed
        // seal C
        c.seal();
        assertTrue(a.get(), "Instance A should be sealed");
        assertFalse(b.get(), "Instance B should remain unsealed");
        assertTrue(c.get(), "Instance C should be sealed");
    }

    @Test
    void get_visibilityAcrossThreads_sealObservedByOtherThread() throws Exception {
        SealedSupplier shared = new SealedSupplier();
        List<Boolean> observed = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        Thread reader = new Thread(() -> {
            try {
                // wait until main thread signals start
                startLatch.await();
                // Continuously read while the main thread may seal later
                for (int i = 0; i < 500; i++) {
                    observed.add(shared.get());
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        reader.start();
        // Let the reader thread start and perform a few reads
        Thread.sleep(10);
        // allow reader to proceed
        startLatch.countDown();
        // Give the reader a moment to see the initial false value
        Thread.sleep(10);
        // Now seal the supplier – the volatile write should become visible
        shared.seal();
        // Wait for the reader to finish
        doneLatch.await();
        // At least one true must have been observed after the seal
        assertTrue(observed.contains(Boolean.TRUE), "Reader thread should have observed true after seal due to volatile visibility");
    }

    @Test
    void get_visibilityAcrossThreads_noSealNeverTrue() throws Exception {
        SealedSupplier shared = new SealedSupplier();
        List<Boolean> observed = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        Thread reader = new Thread(() -> {
            try {
                startLatch.await();
                for (int i = 0; i < 500; i++) {
                    observed.add(shared.get());
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        reader.start();
        Thread.sleep(10);
        // start reading
        startLatch.countDown();
        // No seal is ever performed
        doneLatch.await();
        // All observed values must be false
        assertFalse(observed.contains(Boolean.TRUE), "Without sealing, the reader should never see true");
        assertTrue(observed.stream().allMatch(v -> v == Boolean.FALSE), "All observed values must be Boolean.FALSE");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("simpleStateProvider")
    void get_parameterized(boolean sealFirst, boolean expected, String description) {
        if (sealFirst) {
            sealedSupplier.seal();
        }
        assertEquals(expected, sealedSupplier.get(), description);
    }
}