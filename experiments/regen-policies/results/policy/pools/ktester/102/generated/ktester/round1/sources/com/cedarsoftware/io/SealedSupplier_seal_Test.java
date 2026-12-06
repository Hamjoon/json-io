package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SealedSupplier_seal_Test {

    /**
     * Instance under test.
     */
    private SealedSupplier sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        sealedSupplier = new SealedSupplier();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent.
        sealedSupplier = null;
    }

    @Test
    void seal_ShouldSetFlagToTrue() {
        // GIVEN: a newly created SealedSupplier (sealed flag is false)
        assertFalse(sealedSupplier.get(), "Pre‑condition: sealed flag should be false");
        // WHEN: seal() is invoked
        sealedSupplier.seal();
        // THEN: the flag becomes true and is observable via get()
        assertTrue(sealedSupplier.get(), "seal() should set the sealed flag to true");
    }

    @Test
    void seal_WhenCalledMultipleTimes_ShouldRemainTrue() {
        // GIVEN: a fresh instance
        assertFalse(sealedSupplier.get());
        // WHEN: seal() is called twice
        sealedSupplier.seal();
        sealedSupplier.seal();
        // THEN: the flag stays true
        assertTrue(sealedSupplier.get(), "Repeated calls to seal() should leave the flag true");
    }

    @Test
    @DisplayName("initial state – get() returns false before any seal()")
    void initialState_ShouldBeFalse() {
        assertFalse(sealedSupplier.get(), "A newly created SealedSupplier must report false before sealing");
    }

    @Test
    @DisplayName("seal() after an initial get() still changes the flag")
    void seal_AfterGet_ShouldChangeFlag() {
        // GIVEN: call get() first – should be false
        assertFalse(sealedSupplier.get(), "First get() must return false");
        // WHEN: seal()
        sealedSupplier.seal();
        // THEN: subsequent get() returns true
        assertTrue(sealedSupplier.get(), "After seal(), get() must return true");
    }

    @Test
    @DisplayName("Two instances do not share state – second remains false")
    void instanceIsolation_SecondRemainsFalse() {
        SealedSupplier first = new SealedSupplier();
        SealedSupplier second = new SealedSupplier();
        // Seal only the first instance
        first.seal();
        // Verify isolation
        assertTrue(first.get(), "First instance should be sealed");
        assertFalse(second.get(), "Second instance must stay unsealed");
    }

    @Test
    @DisplayName("Two instances – first sealed, second still false")
    void instanceIsolation_BothStatesVerified() {
        SealedSupplier first = new SealedSupplier();
        SealedSupplier second = new SealedSupplier();
        // Both start false
        assertFalse(first.get());
        assertFalse(second.get());
        // Seal first only
        first.seal();
        // Verify each independently
        assertTrue(first.get(), "First instance should be sealed after seal()");
        assertFalse(second.get(), "Second instance must remain unsealed");
    }

    @ParameterizedTest(name = "seal() called {0} times remains true")
    @ValueSource(ints = { 2, 3, 5, 10 })
    @DisplayName("Repeated seal() calls (various counts) keep flag true")
    void seal_MultipleSequentialCalls_ShouldStayTrue(int repetitions) {
        // GIVEN
        assertFalse(sealedSupplier.get());
        // WHEN: invoke seal() repeatedly
        for (int i = 0; i < repetitions; i++) {
            sealedSupplier.seal();
        }
        // THEN
        assertTrue(sealedSupplier.get(), "After " + repetitions + " seal() calls the flag must be true");
    }

    @Test
    @DisplayName("Concurrent seal() visibility across threads")
    void concurrentSealVisibility_ShouldObserveChange() throws Exception {
        // GIVEN: a fresh instance whose flag is initially false
        assertFalse(sealedSupplier.get());
        // Use a latch to ensure the background thread runs after we start waiting
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        // Background task: wait a tiny moment, then seal the supplier
        executor.submit(() -> {
            try {
                // signal that the thread has started
                startLatch.countDown();
                // small delay to simulate async work
                Thread.sleep(50);
                // change the volatile flag
                sealedSupplier.seal();
            } catch (InterruptedException ignored) {
            } finally {
                // signal completion
                doneLatch.countDown();
            }
        });
        // Ensure the background thread has started before we begin polling
        startLatch.await();
        // WHEN: poll get() until it becomes true or timeout
        boolean observed = false;
        // 2‑second timeout
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline) {
            if (Boolean.TRUE.equals(sealedSupplier.get())) {
                observed = true;
                break;
            }
            // give other thread a chance
            Thread.yield();
        }
        // THEN: we must have observed the change
        assertTrue(observed, "The main thread should eventually see the sealed flag become true");
        // Cleanup
        // ensure background thread finished
        doneLatch.await();
        executor.shutdownNow();
    }
}