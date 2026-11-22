package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class StackTraceElementFactory_isObjectFinal_Test {

    /**
     * Verifies that {@link StackTraceElementFactory#isObjectFinal()} always returns {@code true}.
     */
    @Test
    void isObjectFinal_returnsTrue() {
        // given – a freshly created factory instance
        StackTraceElementFactory factory = new StackTraceElementFactory();
        // when – the method under test is invoked
        boolean result = factory.isObjectFinal();
        // then – the result must be true
        assertTrue(result, "StackTraceElementFactory.isObjectFinal() should always return true");
    }

    /**
     * Re‑invokes the method to ensure the return value is consistent across calls.
     */
    @Test
    void isObjectFinal_isIdempotent() {
        // given
        StackTraceElementFactory factory = new StackTraceElementFactory();
        // when
        boolean firstCall = factory.isObjectFinal();
        boolean secondCall = factory.isObjectFinal();
        // then
        assertTrue(firstCall, "First call should return true");
        assertTrue(secondCall, "Second call should also return true");
        assertEquals(firstCall, secondCall, "Subsequent calls must return the same value");
    }

    /**
     * Calls {@code isObjectFinal()} on two distinct factory instances to prove that
     * each instance behaves identically.
     */
    @Test
    void isObjectFinal_twoSeparateInstances() {
        StackTraceElementFactory factory1 = new StackTraceElementFactory();
        StackTraceElementFactory factory2 = new StackTraceElementFactory();
        assertTrue(factory1.isObjectFinal(), "First instance must return true");
        assertTrue(factory2.isObjectFinal(), "Second instance must return true");
    }

    /**
     * Invokes {@code isObjectFinal()} concurrently from many threads on the same
     * instance and asserts that every thread receives {@code true}.  This demonstrates
     * that the method is thread‑safe (no mutable state is accessed).
     */
    @Test
    void isObjectFinal_threadSafety() throws InterruptedException, ExecutionException {
        final int threadCount = 10;
        StackTraceElementFactory factory = new StackTraceElementFactory();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        // Submit tasks that wait on the latch, then call the method.
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // synchronize start
                startLatch.await();
                // method under test
                return factory.isObjectFinal();
            }));
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Verify every future returns true.
        for (Future<Boolean> f : futures) {
            assertTrue(f.get(), "Concurrent call to isObjectFinal() must return true");
        }
        executor.shutdownNow();
    }

    /**
     * Accesses {@code isObjectFinal()} via reflection and checks that the reflected
     * invocation still returns {@code true}.  This ensures the method is correctly
     * exposed and behaves the same when called reflectively.
     */
    @Test
    void isObjectFinal_reflection() throws Exception {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Method method = StackTraceElementFactory.class.getDeclaredMethod("isObjectFinal");
        // The method is public; no need to set accessible, but we do it for completeness.
        method.setAccessible(true);
        Object result = method.invoke(factory);
        assertTrue(result instanceof Boolean, "Reflective call should return a Boolean");
        assertTrue((Boolean) result, "Reflective invocation must return true");
    }

    /**
     * Creates an anonymous subclass that does not override {@code isObjectFinal()}
     * and verifies that the inherited implementation still returns {@code true}.
     */
    @Test
    void isObjectFinal_subclass() {
        // Anonymous subclass – no method override.
        StackTraceElementFactory subclassInstance = new StackTraceElementFactory() {
        };
        assertTrue(subclassInstance.isObjectFinal(), "Subclass that does not override should inherit true-returning implementation");
    }
}
