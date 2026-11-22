package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNotImportedField_Test {

    /**
     * Reference to the private static map inside {@link ReadOptionsBuilder}.
     */
    private static Map<Class<?>, Set<String>> baseNotImportedFields;

    /**
     * A dummy class used only for this test.
     */
    static class DummyClass {
    }

    /**
     * Simple classes used only for testing.
     */
    static class SampleClassA {
    }

    static class SampleClassB {
    }

    static class SampleClassC {
    }

    /**
     * Obtain the private static map via reflection once for the whole test class.
     */
    @BeforeAll
    static void initReflection() throws Exception {
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        //noinspection unchecked
        baseNotImportedFields = (Map<Class<?>, Set<String>>) mapField.get(null);
    }

    /**
     * Ensure a clean state before each test.
     */
    @BeforeEach
    void clearMap() {
        baseNotImportedFields.clear();
    }

    /* --------------------------------------------------------------
     *  Parameterized source for simple single‑field insertions.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> singleFieldProvider() {
        return Stream.of(Arguments.of(SampleClassA.class, "alpha"), Arguments.of(SampleClassB.class, "beta"), Arguments.of(SampleClassC.class, "gamma"));
    }

    /**
     * Helper that uses reflection to call the (package‑private) {@code isFieldNotImported}
     * method on {@link ReadOptions}. This avoids compilation errors when the method is not
     * public.
     */
    private static boolean isFieldNotImported(ReadOptions options, Class<?> clazz, String fieldName) {
        try {
            Method m = ReadOptions.class.getDeclaredMethod("isFieldNotImported", Class.class, String.class);
            m.setAccessible(true);
            return (boolean) m.invoke(options, clazz, fieldName);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testAddPermanentNotImportedField() {
        // Verify the field is not present before we add it.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(isFieldNotImported(before, DummyClass.class, "myField"), "Field should not be marked as not‑imported before the call");
        // Add the permanent not‑imported field.
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "myField");
        // Build a new options instance and verify the field is now present.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(isFieldNotImported(after, DummyClass.class, "myField"), "Field should be marked as not‑imported after the call");
    }

    /* --------------------------------------------------------------
     *  Normal behavior – first insertion creates a new Set.
     * -------------------------------------------------------------- */
    @Test
    void normalBehavior_firstInsertionCreatesSet() {
        // pre‑condition: map is empty
        assertTrue(baseNotImportedFields.isEmpty());
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "myField");
        // post‑condition: map contains a single entry with a set that contains the field
        assertEquals(1, baseNotImportedFields.size(), "Map should contain exactly one key");
        Set<String> set = baseNotImportedFields.get(SampleClassA.class);
        assertNotNull(set, "Set for SampleClassA must exist");
        assertTrue(set.contains("myField"), "Set must contain the inserted field name");
    }

    /* --------------------------------------------------------------
     *  Duplicate field insertion – no duplicate element added.
     * -------------------------------------------------------------- */
    @Test
    void duplicateFieldInsertion_isIdempotent() {
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "myField");
        // second insertion of the same field
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "myField");
        Set<String> set = baseNotImportedFields.get(SampleClassA.class);
        assertNotNull(set);
        assertEquals(1, set.size(), "Set should contain only one element after duplicate insertion");
        assertTrue(set.contains("myField"));
    }

    /* --------------------------------------------------------------
     *  Null arguments – expect NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void nullClassArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(null, "anyField"));
    }

    @Test
    void nullFieldNameArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, null));
    }

    /* --------------------------------------------------------------
     *  Empty string field name – should be stored like any other string.
     * -------------------------------------------------------------- */
    @Test
    void emptyStringFieldName_isStored() {
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "");
        Set<String> set = baseNotImportedFields.get(SampleClassA.class);
        assertNotNull(set);
        assertTrue(set.contains(""), "Empty string should be present in the set");
    }

    /* --------------------------------------------------------------
     *  Multiple distinct fields for the same class.
     * -------------------------------------------------------------- */
    @Test
    void multipleDistinctFieldsForSameClass_areAllStored() {
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "fieldOne");
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "fieldTwo");
        Set<String> set = baseNotImportedFields.get(SampleClassA.class);
        assertNotNull(set);
        assertEquals(2, set.size(), "Both distinct fields should be stored");
        assertTrue(set.containsAll(Arrays.asList("fieldOne", "fieldTwo")));
    }

    /* --------------------------------------------------------------
     *  Same field name for different classes – independent sets.
     * -------------------------------------------------------------- */
    @Test
    void sameFieldNameDifferentClasses_createIndependentSets() {
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassA.class, "sharedField");
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassB.class, "sharedField");
        Set<String> setA = baseNotImportedFields.get(SampleClassA.class);
        Set<String> setB = baseNotImportedFields.get(SampleClassB.class);
        assertNotNull(setA);
        assertNotNull(setB);
        assertEquals(1, setA.size());
        assertEquals(1, setB.size());
        assertTrue(setA.contains("sharedField"));
        assertTrue(setB.contains("sharedField"));
        assertNotSame(setA, setB, "Each class must have its own Set instance");
    }

    /* --------------------------------------------------------------
     *  Concurrent additions – verify thread‑safety.
     * -------------------------------------------------------------- */
    @Test
    void concurrentAdditions_areThreadSafe() throws Exception {
        final int threadCount = 20;
        final int iterationsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    for (int j = 0; j < iterationsPerThread; j++) {
                        ReadOptionsBuilder.addPermanentNotImportedField(SampleClassC.class, "concurrentField");
                    }
                } catch (InterruptedException ignored) {
                }
            }));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion and propagate any exception
        for (Future<?> f : futures) {
            // will re‑throw if the task failed
            f.get();
        }
        executor.shutdownNow();
        // Verify only one set entry with a single element exists
        Set<String> set = baseNotImportedFields.get(SampleClassC.class);
        assertNotNull(set, "Set for SampleClassC must exist after concurrent execution");
        assertEquals(1, set.size(), "Duplicate insertions must not create multiple elements");
        assertTrue(set.contains("concurrentField"));
    }

    @ParameterizedTest(name = "addPermanentNotImportedField({0}, \"{1}\") stores the field")
    @MethodSource("singleFieldProvider")
    void parameterizedSingleFieldInsertion(Class<?> clazz, String fieldName) {
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        Set<String> set = baseNotImportedFields.get(clazz);
        assertNotNull(set);
        assertTrue(set.contains(fieldName));
    }
}
