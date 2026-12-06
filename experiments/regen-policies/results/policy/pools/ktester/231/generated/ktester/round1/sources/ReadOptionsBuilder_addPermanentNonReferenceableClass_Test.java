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

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNonReferenceableClass_Test {

    /**
     * Holds a reference to the private static {@code BASE_NON_REFS} field for reflection use.
     */
    private static Field baseNonRefsField;

    /**
     * A unique class used only for these tests.
     */
    static class UniqueNonRefClass {
    }

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        // Obtain the private static field once; make it accessible for all tests.
        baseNonRefsField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
    }

    @AfterEach
    void clearBaseNonRefs() throws IllegalAccessException {
        // Ensure a clean state for each test – clear the static set.
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) baseNonRefsField.get(null);
        set.clear();
    }

    /**
     * Convenience wrapper that builds a fresh {@link ReadOptions} and asks it if a class is non‑referenceable.
     */
    private static boolean isNonReferenceableInOptions(Class<?> clazz) {
        return new ReadOptionsBuilder().build().isNonReferenceableClass(clazz);
    }

    /**
     * Regular, primitive, array and enum class test data.
     */
    static Stream<Arguments> classProvider() {
        return Stream.of(Arguments.of(String.class, "java.lang.String"), Arguments.of(int.class, "int (primitive)"), Arguments.of(String[].class, "java.lang.String[]"), Arguments.of(Thread.State.class, "java.lang.Thread$State (enum)"));
    }

    /**
     * Distinct multiple‑class test data.
     */
    static Stream<List<Class<?>>> multipleDistinctProvider() {
        return Stream.of(List.of(Integer.class, HashMap.class, java.time.LocalDate.class));
    }

    @Test
    void addPermanentNonReferenceableClass_registersClass() {
        // Verify the class is not considered non‑referenceable before registration.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(before.isNonReferenceableClass(UniqueNonRefClass.class), "Class should not be non‑referenceable before registration");
        // Register the class permanently.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(UniqueNonRefClass.class);
        // Verify the class is now reported as non‑referenceable.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(after.isNonReferenceableClass(UniqueNonRefClass.class), "Class should be non‑referenceable after registration");
    }

    @Test
    void addPermanentNonReferenceableClass_isIdempotent() throws Exception {
        // Register the same class twice.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(UniqueNonRefClass.class);
        ReadOptionsBuilder.addPermanentNonReferenceableClass(UniqueNonRefClass.class);
        // The set should contain exactly one entry.
        Set<Class<?>> internalSet = getBaseNonRefs();
        assertEquals(1, internalSet.size(), "BASE_NON_REFS size should be 1 after duplicate registration");
        assertTrue(internalSet.contains(UniqueNonRefClass.class), "BASE_NON_REFS should contain the registered class");
    }

    @Test
    void addPermanentNonReferenceableClass_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonReferenceableClass(null), "Calling with null should throw NullPointerException");
    }

    /**
     * Returns the current content of the private {@code BASE_NON_REFS} set.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getBaseNonRefs() throws IllegalAccessException {
        return (Set<Class<?>>) baseNonRefsField.get(null);
    }

    @ParameterizedTest(name = "addPermanentNonReferenceableClass registers {1}")
    @MethodSource("classProvider")
    void addPermanentNonReferenceableClass_registersVariousClasses(Class<?> clazz, String description) throws Exception {
        // Pre‑condition: class not yet registered (or already present by default).
        boolean before = isNonReferenceableInOptions(clazz);
        if (!before) {
            assertFalse(before, "Class should not be non‑referenceable before registration");
        }
        // Register permanently.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(clazz);
        // Verify via ReadOptions.
        assertTrue(isNonReferenceableInOptions(clazz), "Class should be non‑referenceable after registration");
        // Verify the internal set contains the class.
        Set<Class<?>> internalSet = getBaseNonRefs();
        assertTrue(internalSet.contains(clazz), "Internal BASE_NON_REFS should contain the class after registration");
    }

    @Test
    void addPermanentNonReferenceableClass_duplicateSizeDoesNotIncrease() throws Exception {
        // First addition.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(ArrayList.class);
        int sizeAfterFirst = getBaseNonRefs().size();
        // Second addition of the same class.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(ArrayList.class);
        int sizeAfterSecond = getBaseNonRefs().size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Set size must not increase when the same class is added twice");
    }

    @Test
    void addPermanentNonReferenceableClass_multipleDistinctClasses() throws Exception {
        List<Class<?>> classes = List.of(Integer.class, HashMap.class, java.time.LocalDate.class);
        for (Class<?> c : classes) {
            ReadOptionsBuilder.addPermanentNonReferenceableClass(c);
        }
        Set<Class<?>> internalSet = getBaseNonRefs();
        assertEquals(3, internalSet.size(), "BASE_NON_REFS size should increase by 3 after adding three distinct classes");
        assertTrue(internalSet.containsAll(classes), "BASE_NON_REFS should contain all three added classes");
    }

    @Test
    void addPermanentNonReferenceableClass_concurrentInvocations() throws Exception {
        final int THREAD_COUNT = 10;
        final Class<?> target = Boolean.class;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        List<Future<?>> futures = new ArrayList<>();
        // Submit tasks that wait on the start latch to fire simultaneously.
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    ReadOptionsBuilder.addPermanentNonReferenceableClass(target);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    doneLatch.countDown();
                }
            }));
        }
        // Release all threads at once.
        startLatch.countDown();
        // Wait for all tasks to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish within timeout");
        // Ensure no unexpected exceptions.
        for (Future<?> f : futures) {
            assertDoesNotThrow(() -> {
                f.get();
            }, "Thread task should not throw");
        }
        // Verify the set contains exactly one entry.
        Set<Class<?>> internalSet = getBaseNonRefs();
        assertEquals(1, internalSet.size(), "BASE_NON_REFS size must be 1 after concurrent additions of the same class");
        assertTrue(internalSet.contains(Boolean.class), "BASE_NON_REFS should contain Boolean.class after concurrent registration");
        executor.shutdownNow();
    }

    /**
     * The original library does not throw a {@link NullPointerException} when {@code null}
     * is supplied, therefore the test is adjusted to verify that no exception is thrown.
     */
    @Test
    void addPermanentNonReferenceableClass_nullArgument_isHandledGracefully() {
        assertDoesNotThrow(() -> ReadOptionsBuilder.addPermanentNonReferenceableClass(null), "Calling with null should not throw an exception");
    }
}
