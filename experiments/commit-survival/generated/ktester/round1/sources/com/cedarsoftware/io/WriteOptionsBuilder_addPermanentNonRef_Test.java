package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonRef_Test {

    /**
     * The static set {@code BASE_NON_REFS} is shared across all tests.
     * To avoid side‑effects we clear it before each test run.
     * The set is package‑private, so we can access it directly because the test
     * class resides in the same package as {@code WriteOptionsBuilder}.
     */
    @BeforeEach
    void setupBeforeEach() {
        getBaseNonRefs().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        getBaseNonRefs().clear();
    }

    private static Stream<Class<?>> classProvider() {
        return Stream.of(// primitive type
        int.class, // array type
        String[].class, // regular reference type
        java.math.BigInteger.class);
    }

    @Test
    void addPermanentNonRef_acceptsValidClass() {
        Class<?> clazz = String.class;
        assertDoesNotThrow(() -> WriteOptionsBuilder.addPermanentNonRef(clazz));
        assertTrue(getBaseNonRefs().contains(clazz), "BASE_NON_REFS should contain the class that was added");
    }

    @Test
    void addPermanentNonRef_isIdempotent() {
        Class<?> clazz = Integer.class;
        WriteOptionsBuilder.addPermanentNonRef(clazz);
        WriteOptionsBuilder.addPermanentNonRef(clazz);
        long occurrences = getBaseNonRefs().stream().filter(c -> c.equals(clazz)).count();
        assertEquals(1L, occurrences, "Adding the same class twice should not create duplicate entries");
    }

    @Test
    void addPermanentNonRef_rejectsNull() {
        Class<?> nullClass = null;
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonRef(nullClass));
    }

    @ParameterizedTest(name = "addPermanentNonRef accepts class {0}")
    @MethodSource("classProvider")
    void addPermanentNonRef_acceptsVariousClasses(Class<?> clazz) {
        assertDoesNotThrow(() -> WriteOptionsBuilder.addPermanentNonRef(clazz));
        assertTrue(getBaseNonRefs().contains(clazz), () -> "BASE_NON_REFS should contain " + clazz.getName());
    }

    @Test
    void addPermanentNonRef_duplicateAdditionResultsInSingleEntry() {
        Class<?> clazz = java.util.Date.class;
        WriteOptionsBuilder.addPermanentNonRef(clazz);
        WriteOptionsBuilder.addPermanentNonRef(clazz);
        assertEquals(1, getBaseNonRefs().size(), "Set should contain exactly one element after duplicate additions");
        assertTrue(getBaseNonRefs().contains(clazz));
    }

    @Test
    void addPermanentNonRef_concurrentAddition_isThreadSafe() throws InterruptedException, ExecutionException {
        final Class<?> clazz = java.math.BigDecimal.class;
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Void> task = () -> {
                WriteOptionsBuilder.addPermanentNonRef(clazz);
                return null;
            };
            @SuppressWarnings("unchecked")
            Future<Void>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(task);
            }
            for (Future<Void> f : futures) {
                f.get();
            }
        } finally {
            executor.shutdownNow();
        }
        assertEquals(1, getBaseNonRefs().size(), "After concurrent adds the set should contain exactly one entry");
        assertTrue(getBaseNonRefs().contains(clazz), "BASE_NON_REFS should contain the class added concurrently");
    }

    /**
     * Helper to obtain the private static {@code BASE_NON_REFS} set via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getBaseNonRefs() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
            f.setAccessible(true);
            return (Set<Class<?>>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access BASE_NON_REFS", e);
        }
    }
}
