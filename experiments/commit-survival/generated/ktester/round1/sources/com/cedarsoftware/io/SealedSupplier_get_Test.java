package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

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
        // No per‑test cleanup required.
        sealedSupplier = null;
    }

    @Test
    void get_ShouldReturnFalse_WhenSupplierIsNotSealed() {
        // given – a newly created SealedSupplier (already set up in @BeforeEach)
        // when
        Boolean result = sealedSupplier.get();
        // then
        assertFalse(result, "Expected get() to return false before the supplier is sealed");
    }

    @Test
    void get_ShouldReturnTrue_AfterSealIsInvoked() {
        // given – a newly created SealedSupplier (already set up in @BeforeEach)
        // package‑private method is accessible because test is in the same package
        sealedSupplier.seal();
        // when
        Boolean result = sealedSupplier.get();
        // then
        assertTrue(result, "Expected get() to return true after the supplier has been sealed");
    }

    @Test
    void multiplePreSealCalls_ShouldAlwaysReturnFalse() {
        // Call get() three times before any seal() invocation.
        for (int i = 0; i < 3; i++) {
            assertFalse(sealedSupplier.get(), "Expected get() to return false on pre‑seal call #" + (i + 1));
        }
    }

    @Test
    void multiplePostSealCalls_ShouldAlwaysReturnTrue() {
        // Seal once.
        sealedSupplier.seal();
        // Call get() three times after sealing.
        for (int i = 0; i < 3; i++) {
            assertTrue(sealedSupplier.get(), "Expected get() to return true on post‑seal call #" + (i + 1));
        }
    }

    @Test
    void idempotentSeal_ShouldLeaveSupplierSealed() {
        // Invoke seal() twice.
        sealedSupplier.seal();
        // second invocation should have no adverse effect
        sealedSupplier.seal();
        // Verify get() reports the sealed state.
        assertTrue(sealedSupplier.get(), "Expected get() to return true after multiple seal() invocations");
    }

    @Test
    void visibilityAcrossThreads_ShouldObserveSealedState() throws Exception {
        // Use a latch to ensure the sealing thread runs before the reading thread checks the state.
        CountDownLatch sealLatch = new CountDownLatch(1);
        CountDownLatch readLatch = new CountDownLatch(1);
        Thread sealingThread = new Thread(() -> {
            // mutate the volatile field
            sealedSupplier.seal();
            // signal that sealing is done
            sealLatch.countDown();
        });
        Thread readingThread = new Thread(() -> {
            try {
                // Wait until the seal has been performed.
                if (!sealLatch.await(1, TimeUnit.SECONDS)) {
                    fail("Sealing thread did not finish in time");
                }
                Boolean result = sealedSupplier.get();
                assertTrue(result, "Reading thread should see true after seal() due to volatile visibility");
                // signal success
                readLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("Reading thread interrupted");
            }
        });
        sealingThread.start();
        readingThread.start();
        // Ensure both threads complete within a reasonable time.
        assertTrue(readLatch.await(2, TimeUnit.SECONDS), "Reading thread did not complete as expected");
    }

    @Test
    void booleanObjectIdentity_ShouldReturnCanonicalInstances() {
        // Before sealing – expect the canonical FALSE instance.
        Boolean preSeal = sealedSupplier.get();
        assertSame(Boolean.FALSE, preSeal, "Expected the Boolean instance before sealing to be Boolean.FALSE");
        // After sealing – expect the canonical TRUE instance.
        sealedSupplier.seal();
        Boolean postSeal = sealedSupplier.get();
        assertSame(Boolean.TRUE, postSeal, "Expected the Boolean instance after sealing to be Boolean.TRUE");
    }
}
