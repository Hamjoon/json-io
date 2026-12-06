package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;

// Retained from the template; no mocks are used here
@ExtendWith(MockitoExtension.class)
class SealedSupplier_get_Test {

    private SealedSupplier sealedSupplier;

    /**
     * Simple holder for the parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Boolean expected;

        final String description;

        ArgumentsHolder(Boolean expected, String description) {
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        sealedSupplier = new SealedSupplier();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        sealedSupplier = null;
    }

    /**
     * Provides a pair of arguments: the expected Boolean value and a description.
     */
    private static Stream<ArgumentsHolder> booleanReturnProvider() {
        return Stream.of(new ArgumentsHolder(Boolean.FALSE, "Before sealing, get() must return Boolean.FALSE"), new ArgumentsHolder(Boolean.TRUE, "After sealing, get() must return Boolean.TRUE"));
    }

    @Test
    @DisplayName("get() should return false before the supplier is sealed")
    void getReturnsFalseWhenNotSealed() {
        // Given: a newly constructed SealedSupplier (handled in @BeforeEach)
        // When
        Boolean result = sealedSupplier.get();
        // Then
        assertFalse(result, "Expected get() to return false when the supplier has not been sealed");
    }

    @Test
    @DisplayName("get() should return true after the supplier is sealed")
    void getReturnsTrueWhenSealed() {
        // Given: a newly constructed SealedSupplier (handled in @BeforeEach)
        // When: seal the supplier and then query its state
        // package‑private method accessible because test is in the same package
        sealedSupplier.seal();
        Boolean result = sealedSupplier.get();
        // Then
        assertTrue(result, "Expected get() to return true after the supplier has been sealed");
    }

    @RepeatedTest(value = 2, name = "Repeated get() before sealing – iteration {currentRepetition}")
    @DisplayName("Repeated get() calls on a fresh instance must always return false")
    void repeatedGetBeforeSealing(RepetitionInfo repetitionInfo) {
        // Given a freshly created supplier (handled by @BeforeEach)
        // When
        Boolean result = sealedSupplier.get();
        // Then
        assertFalse(result, "Iteration " + repetitionInfo.getCurrentRepetition() + ": Expected get() to return false before sealing");
    }

    @Test
    @DisplayName("Multiple get() calls after a single seal must always return true")
    void repeatedGetAfterSealing() {
        // Seal once
        sealedSupplier.seal();
        // Call get() three times and assert true each time
        for (int i = 1; i <= 3; i++) {
            Boolean result = sealedSupplier.get();
            assertTrue(result, "Call #" + i + ": Expected get() to return true after sealing");
        }
    }

    @Test
    @DisplayName("Calling seal() multiple times does not revert the sealed flag")
    void idempotentSeal() {
        // First seal
        sealedSupplier.seal();
        // Second (redundant) seal
        sealedSupplier.seal();
        // Verify state is still true
        assertTrue(sealedSupplier.get(), "Expected get() to remain true after multiple seal() invocations");
    }

    @Test
    @DisplayName("volatile semantics – a thread sealing must be visible to another thread calling get()")
    void visibilityAcrossThreads() throws InterruptedException, ExecutionException {
        // Latch to start both threads at the same time
        CountDownLatch startLatch = new CountDownLatch(1);
        // Latch to ensure the sealing thread finishes before we assert
        CountDownLatch sealDoneLatch = new CountDownLatch(1);
        // Thread that repeatedly reads get()
        Callable<Boolean> reader = () -> {
            // wait for the signal to start
            startLatch.await();
            // Keep reading until we see true or timeout (2 seconds)
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (System.nanoTime() < deadline) {
                if (Boolean.TRUE.equals(sealedSupplier.get())) {
                    return true;
                }
                // small pause to avoid busy spin
                Thread.yield();
            }
            // timeout without seeing true
            return false;
        };
        // Thread that performs seal()
        Runnable sealer = () -> {
            try {
                // wait for the signal to start
                startLatch.await();
                // Small delay to increase chance of race
                Thread.sleep(50);
                sealedSupplier.seal();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                sealDoneLatch.countDown();
            }
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Future<Boolean> readResult = executor.submit(reader);
        executor.submit(sealer);
        // Release both threads
        startLatch.countDown();
        // Wait for sealing to finish (not strictly required but makes the test deterministic)
        sealDoneLatch.await();
        // Verify that the reader observed the sealed state
        assertTrue(readResult.get(), "Reader thread should observe true after seal() due to volatile visibility");
        executor.shutdownNow();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("booleanReturnProvider")
    @DisplayName("get() must return a java.lang.Boolean instance with the correct value")
    void booleanObjectTypeVerification(ArgumentsHolder holder) {
        // Arrange: seal only if we expect TRUE
        if (Boolean.TRUE.equals(holder.expected)) {
            sealedSupplier.seal();
        }
        // Act
        Boolean result = sealedSupplier.get();
        // Assert type
        assertNotNull(result, "Result should never be null");
        assertEquals(Boolean.class, result.getClass(), "Result must be an instance of java.lang.Boolean");
        // Assert value equality
        assertEquals(holder.expected, result, "Returned Boolean value does not match the expected state");
    }
}
