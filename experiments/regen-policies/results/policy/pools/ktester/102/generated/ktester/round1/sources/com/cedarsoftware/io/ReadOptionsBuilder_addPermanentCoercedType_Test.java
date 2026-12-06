package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentCoercedType_Test {

    /**
     * Holds a reference to the private static {@code BASE_COERCED_TYPES} field.
     */
    private static Field BASE_COERCED_TYPES_FIELD;

    static class DestClass1 {
    }

    static class DestClass2 {
    }

    /**
     * Simple test classes used as source / destination types for non‑standard cases.
     */
    static class SourceClass {
    }

    /**
     * Simple immutable pair holder.
     */
    private static final class Pair<F, S> {

        final F first;

        final S second;

        Pair(F first, S second) {
            this.first = first;
            this.second = second;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Obtain the private static field once for the whole test suite.
        BASE_COERCED_TYPES_FIELD = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        BASE_COERCED_TYPES_FIELD.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() throws IllegalAccessException {
        // Ensure a clean state before each test.
        baseCoercedTypes().clear();
    }

    @AfterEach
    void teardownAfterEach() throws IllegalAccessException {
        // Clean up after each test to avoid side‑effects on other tests.
        baseCoercedTypes().clear();
    }

    @AfterAll
    static void teardownAfterAll() throws IllegalAccessException {
        // Final cleanup – not strictly required but keeps the static map pristine.
        baseCoercedTypes().clear();
    }

    /**
     * Data provider for normal addition scenarios.
     */
    private static Stream<Arguments> normalAdditionProvider() {
        return Stream.of(// Integer -> BigInteger
        Arguments.of(Integer.class, java.math.BigInteger.class, "Integer should map to BigInteger"), // Double -> BigDecimal
        Arguments.of(Double.class, java.math.BigDecimal.class, "Double should map to BigDecimal"), // Primitive int -> Integer
        Arguments.of(int.class, Integer.class, "Primitive int should map to Integer"), // Array String[] -> List
        Arguments.of(String[].class, List.class, "String[] should map to List"), // Interface Collection -> ArrayList
        Arguments.of(Collection.class, ArrayList.class, "Collection should map to ArrayList"), // Same source and destination (String -> String)
        Arguments.of(String.class, String.class, "String should map to itself"));
    }

    /**
     * Data provider for idempotent addition (same mapping twice).
     */
    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(Arguments.of(Double.class, java.math.BigDecimal.class, "Adding Double -> BigDecimal twice should not create duplicates"));
    }

    /**
     * The map instance obtained from the reflective field.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> baseCoercedTypes() throws IllegalAccessException {
        return (Map<Class<?>, Class<?>>) BASE_COERCED_TYPES_FIELD.get(null);
    }

    @Test
    void addPermanentCoercedType_putsMappingIntoBaseMap() throws IllegalAccessException {
        // GIVEN – the static map is empty (ensured by @BeforeEach)
        // WHEN
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestClass1.class);
        // THEN
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertSame(DestClass1.class, map.get(SourceClass.class), "The destination class stored for the source key must match the one supplied");
    }

    @Test
    void addPermanentCoercedType_overwritesExistingMapping() throws IllegalAccessException {
        // GIVEN
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestClass1.class);
        assertSame(DestClass1.class, baseCoercedTypes().get(SourceClass.class), "Pre‑condition: first mapping must be present");
        // WHEN – add a second mapping for the same source class
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestClass2.class);
        // THEN
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(1, map.size(), "Map should still contain a single entry after overwrite");
        assertSame(DestClass2.class, map.get(SourceClass.class), "The second call must replace the previous destination class");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalAdditionProvider")
    void addPermanentCoercedType_normalAddition(Class<?> source, Class<?> dest, String description) throws IllegalAccessException {
        // WHEN
        ReadOptionsBuilder.addPermanentCoercedType(source, dest);
        // THEN
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertSame(dest, map.get(source), "Destination class must be stored correctly");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("idempotentProvider")
    void addPermanentCoercedType_idempotentAddition(Class<?> source, Class<?> dest, String description) throws IllegalAccessException {
        // FIRST addition
        ReadOptionsBuilder.addPermanentCoercedType(source, dest);
        // SECOND identical addition
        ReadOptionsBuilder.addPermanentCoercedType(source, dest);
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(1, map.size(), "Map must still contain a single entry after idempotent addition");
        assertSame(dest, map.get(source), "Stored destination must remain unchanged");
    }

    @Test
    void addPermanentCoercedType_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(null, String.class), "Passing null as sourceClass should throw NullPointerException");
    }

    @Test
    void addPermanentCoercedType_nullDestination_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(String.class, null), "Passing null as destinationClass should throw NullPointerException");
    }

    @Test
    void addPermanentCoercedType_bothNull_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(null, null), "Passing null for both arguments should throw NullPointerException");
    }

    @Test
    void addPermanentCoercedType_overwriteMultipleTimes() throws IllegalAccessException {
        // First mapping Short -> Integer
        ReadOptionsBuilder.addPermanentCoercedType(Short.class, Integer.class);
        assertSame(Integer.class, baseCoercedTypes().get(Short.class), "Initial mapping must be present");
        // Overwrite with Short -> Long
        ReadOptionsBuilder.addPermanentCoercedType(Short.class, Long.class);
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(1, map.size(), "Map should still contain a single entry after second overwrite");
        assertSame(Long.class, map.get(Short.class), "Final mapping must reflect the last destination");
    }

    @Test
    void addPermanentCoercedType_concurrentDistinctMappings() throws Exception {
        // Define distinct source/destination pairs
        List<Pair<Class<?>, Class<?>>> pairs = List.of(new Pair<>(Byte.class, Short.class), new Pair<>(Character.class, Integer.class), new Pair<>(Boolean.class, String.class));
        ExecutorService executor = Executors.newFixedThreadPool(pairs.size());
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (Pair<Class<?>, Class<?>> p : pairs) {
            futures.add(executor.submit(() -> {
                try {
                    // ensure all threads start at the same time
                    startLatch.await();
                    ReadOptionsBuilder.addPermanentCoercedType(p.first, p.second);
                } catch (InterruptedException ignored) {
                }
            }));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        for (Future<?> f : futures) {
            // rethrow any exception
            f.get();
        }
        executor.shutdownNow();
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(pairs.size(), map.size(), "All distinct mappings should be present after concurrent execution");
        for (Pair<Class<?>, Class<?>> p : pairs) {
            assertSame(p.second, map.get(p.first), "Mapping for " + p.first.getName() + " must be correct");
        }
    }

    @Test
    void addPermanentCoercedType_isolationAfterUnrelatedAddition() throws IllegalAccessException {
        // Existing mapping from a prior logical step
        ReadOptionsBuilder.addPermanentCoercedType(Integer.class, java.math.BigInteger.class);
        assertSame(java.math.BigInteger.class, baseCoercedTypes().get(Integer.class), "Pre‑condition: Integer mapping must exist");
        // New unrelated mapping
        ReadOptionsBuilder.addPermanentCoercedType(Float.class, java.math.BigDecimal.class);
        Map<Class<?>, Class<?>> map = baseCoercedTypes();
        assertEquals(2, map.size(), "Map should contain both the original and the new mapping");
        assertSame(java.math.BigInteger.class, map.get(Integer.class), "Original mapping must remain unchanged");
        assertSame(java.math.BigDecimal.class, map.get(Float.class), "New mapping must be added correctly");
    }
}