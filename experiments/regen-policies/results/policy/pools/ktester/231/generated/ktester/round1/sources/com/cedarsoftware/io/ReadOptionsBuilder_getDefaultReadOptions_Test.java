package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

class ReadOptionsBuilder_getDefaultReadOptions_Test {

    /**
     * The singleton containing the library defaults.
     */
//     private static final ReadOptions DEF_READ_OPTIONS;

    /**
     *  @return Default {@link ReadOptions} – no construction needed, unmodifiable.
     * import java.util.ArrayList;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import java.util.List;
     * import org.junit.jupiter.api.Disabled;
     */
    public static ReadOptions getDefaultReadOptions() {
        return DEF_READ_OPTIONS;
    }

    @Test
    void getDefaultReadOptions_isNotNull() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(defaults, "Default ReadOptions should never be null");
    }

    @Test
    void getDefaultReadOptions_returnsSameInstance() {
        ReadOptions first = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions second = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame(first, second, "getDefaultReadOptions() should return the same singleton instance");
    }

    @Test
    void getDefaultReadOptions_hasExpectedDefaults() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        // Verify a few well‑known defaults – these are based on the library’s documented defaults.
        // LRU cache size defaults to 1000
        assertEquals(1000, defaults.getLruSize(), "Default LRU size should be 1000");
        // By default, the maximum depth is Integer.MAX_VALUE (no limit)
        assertEquals(Integer.MAX_VALUE, defaults.getMaxDepth(), "Default max depth should be Integer.MAX_VALUE");
        // By default, floating‑point handling is not set to double or big‑decimal
        assertFalse(defaults.isFloatingPointDouble(), "Default should not use double for floating point");
        assertFalse(defaults.isFloatingPointBigDecimal(), "Default should not use BigDecimal for floating point");
        assertFalse(defaults.isFloatingPointBoth(), "Default should not use both floating point representations");
    }

    @Test
    void getDefaultReadOptions_isInstanceOfReadOptions() {
        // Verify that the object returned is of the expected concrete type.
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(defaults instanceof ReadOptions, "Returned object should be an instance of ReadOptions");
    }

    @Test
    void getDefaultReadOptions_multipleSequentialCallsReturnSameReference() {
        // Call the method three times and ensure all references are identical.
        ReadOptions first = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions second = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions third = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame(first, second, "First and second calls should return the same instance");
        assertSame(second, third, "Second and third calls should return the same instance");
    }

    @Test
    void getDefaultReadOptions_concurrentAccessReturnsSameInstance() throws Exception {
        // Spawn a pool of threads, each invoking getDefaultReadOptions().
        // All returned references must be the identical singleton.
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<ReadOptions>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> ReadOptionsBuilder.getDefaultReadOptions()));
            }
            // Collect results
            List<ReadOptions> results = new ArrayList<>(threadCount);
            for (Future<ReadOptions> f : futures) {
                results.add(f.get(5, TimeUnit.SECONDS));
            }
            // All results must be the same object (reference equality)
            ReadOptions first = results.get(0);
            for (int i = 1; i < results.size(); i++) {
                assertSame(first, results.get(i), "All threads should receive the same ReadOptions instance");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Disabled("Requires a custom class loader that loads a broken version of ReadOptionsBuilder")
    @Test
    void getDefaultReadOptions_staticInitializerFailure_throwsExceptionInInitializerError() {
        // The idea is to load a synthetic version of ReadOptionsBuilder where the
        // static block throws a RuntimeException. In such a case, the JVM wraps
        // the exception in an ExceptionInInitializerError when the class is first used.
        // Implementing this in a pure unit‑test without byte‑code manipulation is
        // not practical, therefore the test is disabled with an explanatory comment.
        assertThrows(ExceptionInInitializerError.class, () -> {
            // Placeholder for class‑loader logic.
            // Class<?> brokenClass = new BrokenClassLoader().loadClass("com.cedarsoftware.io.ReadOptionsBuilder");
            // brokenClass.getMethod("getDefaultReadOptions").invoke(null);
        });
    }

    @Disabled("Requires a custom class loader that cannot define ReadOptionsBuilder, leading to NoClassDefFoundError")
    @Test
    void getDefaultReadOptions_classNotFound_throwsNoClassDefFoundError() {
        // Similar to the previous test, we would need a class loader that pretends
        // the ReadOptionsBuilder class does not exist. Attempting to invoke the method
        // would then result in a NoClassDefFoundError. This is not feasible in a normal
        // test environment without custom instrumentation.
        assertThrows(NoClassDefFoundError.class, () -> {
            // Placeholder for class‑loader logic.
            // ClassLoader failingLoader = new FailingClassLoader();
            // Class<?> missingClass = failingLoader.loadClass("com.cedarsoftware.io.ReadOptionsBuilder");
            // missingClass.getMethod("getDefaultReadOptions").invoke(null);
        });
    }
}