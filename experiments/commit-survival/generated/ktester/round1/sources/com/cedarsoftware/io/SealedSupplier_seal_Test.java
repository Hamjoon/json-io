package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;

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
        // Clear the reference – helps GC in larger test suites.
        sealedSupplier = null;
    }

    @Test
    void seal_ShouldChangeStateFromUnsealedToSealed() {
        // given: a newly created SealedSupplier (unsealed)
        assertNotNull(sealedSupplier, "SealedSupplier instance should be created");
        // The Supplier should initially report an un‑sealed state.
        // Assuming get() returns Boolean reflecting the sealed flag.
        assertFalse(Boolean.TRUE.equals(sealedSupplier.get()), "Initially the supplier should not be sealed");
        // when: seal() is invoked
        sealedSupplier.seal();
        // then: the supplier reports a sealed state.
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "After seal() the supplier should report sealed");
    }

    @Test
    void get_ShouldReturnFalseWhenNeverSealed() {
        // given: a fresh supplier that has never been sealed
        assertNotNull(sealedSupplier);
        // when/then: get() reports false (or null) before sealing
        assertFalse(Boolean.TRUE.equals(sealedSupplier.get()), "Supplier should not be sealed before seal() is called");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("seal() is idempotent – multiple calls leave state sealed")
    void seal_IdempotentBehavior() {
        // first call
        sealedSupplier.seal();
        // second call – should have no adverse effect
        sealedSupplier.seal();
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "After two seal() calls get() must still return true");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("newly constructed supplier reports false before sealing")
    void seal_DefaultUnsealedState() {
        assertFalse(Boolean.TRUE.equals(sealedSupplier.get()), "Supplier should not be sealed before seal() is called");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("multiple get() calls after seal() consistently return true")
    void seal_RepeatedGetAfterSeal() {
        sealedSupplier.seal();
        for (int i = 0; i < 5; i++) {
            assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "get() call #" + (i + 1) + " after seal() must return true");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("interleaved get() and seal() produce expected sequence")
    void seal_InterleavedGetAndSeal() {
        // 1. get() before any seal()
        assertFalse(Boolean.TRUE.equals(sealedSupplier.get()), "First get() before seal() must return false");
        // 2. seal() then immediate get()
        sealedSupplier.seal();
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "Get() immediately after seal() must return true");
        // 3. subsequent get() must stay true
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "Subsequent get() after seal() must still return true");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("seal() must not throw any exception")
    void seal_NoExceptionThrown() {
        Executable callSeal = sealedSupplier::seal;
        assertDoesNotThrow(callSeal, "seal() should not throw an exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("seal() performed in one thread is visible to another thread")
    void seal_ThreadSafetyVolatileVisibility() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(1);
        // Thread 1: perform seal()
        Callable<Void> sealTask = () -> {
            sealedSupplier.seal();
            // signal that sealing is done
            latch.countDown();
            return null;
        };
        // Thread 2: wait for seal to happen, then read the state
        Callable<Boolean> readTask = () -> {
            // ensure seal() has been called
            latch.await();
            return Boolean.TRUE.equals(sealedSupplier.get());
        };
        Future<Void> sealFuture = executor.submit(sealTask);
        Future<Boolean> readFuture = executor.submit(readTask);
        // Ensure both tasks complete without exception
        sealFuture.get(1, TimeUnit.SECONDS);
        assertTrue(readFuture.get(1, TimeUnit.SECONDS), "The get() call in another thread must observe sealed == true");
        executor.shutdownNow();
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("concurrent seal() calls from multiple threads leave state sealed")
    void seal_ConcurrentSealInvocations() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    // each thread attempts to seal
                    sealedSupplier.seal();
                } finally {
                    doneLatch.countDown();
                }
                return null;
            }));
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all threads to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "All seal() threads should finish within timeout");
        // Verify final state
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "After concurrent seal() calls get() must return true");
        executor.shutdownNow();
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("sealed flag remains visible after a pause")
    void seal_VisibilityAfterLongPause() throws Exception {
        Thread sealer = new Thread(sealedSupplier::seal);
        sealer.start();
        // ensure seal() has completed
        sealer.join();
        // Pause to simulate delayed observation
        Thread.sleep(200);
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "After a pause, get() must still return true");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "Repeated get() after seal() – iteration {index}")
    @ValueSource(ints = { 1, 2, 3, 4, 5 })
    @DisplayName("parameterized repeated get() after seal()")
    void seal_ParameterizedRepeatedGetAfterSeal(int iteration) {
        // Ensure we start from a sealed state for each parameter execution
        sealedSupplier.seal();
        assertTrue(Boolean.TRUE.equals(sealedSupplier.get()), "Iteration " + iteration + ": get() must return true after seal()");
    }
}