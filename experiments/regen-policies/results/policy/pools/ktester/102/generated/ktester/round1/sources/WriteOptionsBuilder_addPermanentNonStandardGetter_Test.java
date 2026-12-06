package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonStandardGetter_Test {

    /**
     * Holds a reference to the private static map so we can reset it between tests.
     */
    private static Map<Class<?>, Map<String, String>> baseNonStandardGetters;

    /**
     * Simple class used as a key for the non‑standard getter map.
     */
    private static class SampleClass {
    }

    /**
     * Simple classes used as keys for the non‑standard getter map.
     */
    private static class SampleClassA {
    }

    private static class SampleClassB {
    }

    private static class SampleClassC {
    }

    private static class SampleClassD {
    }

    private static class SampleClassE {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field BASE_NONSTANDARD_GETTERS via reflection once.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) f.get(null);
        baseNonStandardGetters = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseNonStandardGetters.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseNonStandardGetters.clear();
    }

    @Test
    void addPermanentNonStandardGetter_AddsEntryToBaseMap() {
        // given
        Class<?> clazz = SampleClass.class;
        String fieldName = "someField";
        String getterName = "customGetter";
        // when
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, fieldName, getterName);
        // then – verify that a new WriteOptionsBuilder sees the entry
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The builder copies BASE_NONSTANDARD_GETTERS into its internal options.
        // We reach the internal map via reflection (still respecting the rule of not
        // invoking private methods directly).
        Map<Class<?>, Map<String, String>> copiedMap = getInternalNonStandardGetters(builder);
        assertTrue(copiedMap.containsKey(clazz), "Class key should be present");
        assertEquals(getterName, copiedMap.get(clazz).get(fieldName), "Getter name should match the one added");
    }

    @Test
    void addPermanentNonStandardGetter_OverridesExistingEntry() {
        // given
        Class<?> clazz = SampleClass.class;
        String fieldName = "someField";
        String firstGetter = "firstGetter";
        String secondGetter = "secondGetter";
        // first addition
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, fieldName, firstGetter);
        // second addition – should replace the previous value
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, fieldName, secondGetter);
        // when
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Map<String, String>> copiedMap = getInternalNonStandardGetters(builder);
        // then
        assertTrue(copiedMap.containsKey(clazz), "Class key should still be present");
        assertEquals(secondGetter, copiedMap.get(clazz).get(fieldName), "The second call should have overridden the first getter name");
    }

    /**
     * Uses reflection to extract the {@code nonStandardGetters} map from the
     * {@code WriteOptionsBuilder} instance. This does not invoke any private
     * methods – it merely reads a private field.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getInternalNonStandardGetters(WriteOptionsBuilder builder) {
        try {
            // The builder holds a private field named 'options' of type DefaultWriteOptions.
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            // DefaultWriteOptions has a field 'nonStandardGetters'.
            Field gettersField = options.getClass().getDeclaredField("nonStandardGetters");
            gettersField.setAccessible(true);
            return (Map<Class<?>, Map<String, String>>) gettersField.get(options);
        } catch (Exception e) {
            throw new AssertionError("Unable to access internal nonStandardGetters map", e);
        }
    }

    @Test
    void addPermanentNonStandardGetter_BasicInsertion_MultipleFieldsSameClass() {
        // first field
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassA.class, "alpha", "getAlpha");
        // second field for the same class
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassA.class, "beta", "fetchBeta");
        Map<String, String> inner = baseNonStandardGetters.get(SampleClassA.class);
        assertNotNull(inner, "Inner map should have been created");
        assertEquals(2, inner.size(), "Both field‑method pairs must be present");
        assertEquals("getAlpha", inner.get("alpha"));
        assertEquals("fetchBeta", inner.get("beta"));
    }

    @Test
    void addPermanentNonStandardGetter_NullClassParameter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(null, "someField", "someMethod"));
    }

    @Test
    void addPermanentNonStandardGetter_NullFieldParameter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassB.class, null, "getSomething"));
    }

    @Test
    void addPermanentNonStandardGetter_NullMethodNameParameter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassB.class, "someField", null));
    }

    @Test
    void addPermanentNonStandardGetter_EmptyFieldName_IsStored() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassC.class, "", "getEmptyField");
        Map<String, String> inner = baseNonStandardGetters.get(SampleClassC.class);
        assertNotNull(inner);
        assertEquals("getEmptyField", inner.get(""), "Empty field name should map to the provided method");
    }

    @Test
    void addPermanentNonStandardGetter_EmptyMethodName_IsStored() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassC.class, "emptyMethod", "");
        Map<String, String> inner = baseNonStandardGetters.get(SampleClassC.class);
        assertNotNull(inner);
        assertEquals("", inner.get("emptyMethod"), "Method name may be empty and should be stored as such");
    }

    @Test
    void addPermanentNonStandardGetter_OverwriteExistingFieldMapping() {
        // first insertion
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassD.class, "gamma", "getGamma");
        // overwrite with a different method name
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassD.class, "gamma", "fetchGamma");
        Map<String, String> inner = baseNonStandardGetters.get(SampleClassD.class);
        assertNotNull(inner);
        assertEquals(1, inner.size());
        assertEquals("fetchGamma", inner.get("gamma"), "Second insertion should have overwritten the previous method name");
    }

    @Test
    void addPermanentNonStandardGetter_MultipleClassesIsolation() {
        // class A entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassA.class, "aField", "aMethod");
        // class B entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClassB.class, "bField", "bMethod");
        Map<String, String> mapA = baseNonStandardGetters.get(SampleClassA.class);
        Map<String, String> mapB = baseNonStandardGetters.get(SampleClassB.class);
        assertNotNull(mapA);
        assertNotNull(mapB);
        assertEquals("aMethod", mapA.get("aField"));
        assertEquals("bMethod", mapB.get("bField"));
        assertTrue(mapA != mapB, "Inner maps for different classes must be distinct instances");
    }

    @Test
    void addPermanentNonStandardGetter_ConcurrentAdditionsToSameClass() throws Exception {
        final Class<?> clazz = SampleClassE.class;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        // Thread 1 adds field1 -> method1
        exec.submit(() -> {
            try {
                startLatch.await();
                WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, "field1", "method1");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Thread 2 adds field2 -> method2
        exec.submit(() -> {
            try {
                startLatch.await();
                WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, "field2", "method2");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Both threads should finish quickly");
        exec.shutdownNow();
        Map<String, String> inner = baseNonStandardGetters.get(clazz);
        assertNotNull(inner, "Inner map must exist after concurrent updates");
        assertEquals(2, inner.size(), "Both entries must be present");
        assertEquals("method1", inner.get("field1"));
        assertEquals("method2", inner.get("field2"));
    }
}
