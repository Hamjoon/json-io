package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNonStandardSetter_Test {

    /**
     * Holds a reference to the private static map {@code BASE_NONSTANDARD_SETTERS}.
     */
    private static Map<Class<?>, Map<String, String>> baseMap;

    /**
     * Dummy classes used only for test identification.
     */
    static class TestClassA {
    }

    static class TestClassB {
    }

    static class TestClassC {
    }

    static class TestClassD {
    }

    static class TestClassE {
    }

    static class TestClassF {
    }

    static class TestClassG {
    }

    static class TestClassH {
    }

    static class TestClassI {
    }

    /**
     * Use reflection once to obtain the private static field.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        f.setAccessible(true);
        // The field is declared as Map<Class<?>, Map<String, String>>
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) f.get(null);
        baseMap = map;
    }

    /**
     * Ensure each test starts with a clean map.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The map implementation is a ConcurrentHashMap – clear it safely.
        baseMap.clear();
    }

    /**
     * No special teardown required for each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Keep the map clean in case a test forgets to clear it.
        baseMap.clear();
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(// null class
        Arguments.of("clazz", null, "field", "alias"), // null fieldName
        Arguments.of("fieldName", TestClassC.class, null, "alias"), // null alias
        Arguments.of("alias", TestClassC.class, "field", null));
    }

    @Test
    void addPermanentNonStandardSetter_AddsNewEntry() {
        // GIVEN
        Class<?> targetClass = String.class;
        String fieldName = "myField";
        String alias = "myAlias";
        // WHEN
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, alias);
        // THEN
        assertTrue(baseMap.containsKey(targetClass), "BASE_NONSTANDARD_SETTERS should contain the target class after insertion");
        Map<String, String> inner = baseMap.get(targetClass);
        assertNotNull(inner, "Inner map for the target class must not be null");
        assertEquals(alias, inner.get(fieldName), "Alias stored for the field must match the supplied alias");
    }

    @Test
    void addPermanentNonStandardSetter_OverridesExistingAlias() {
        // GIVEN
        Class<?> targetClass = Integer.class;
        String fieldName = "value";
        String firstAlias = "first";
        String secondAlias = "second";
        // First insertion
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, firstAlias);
        assertEquals(firstAlias, baseMap.get(targetClass).get(fieldName), "Initial alias should be stored");
        // WHEN – add the same field with a different alias
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, secondAlias);
        // THEN – the alias should be replaced
        assertEquals(secondAlias, baseMap.get(targetClass).get(fieldName), "Alias should be overridden by the second call");
    }

    @Test
    void addPermanentNonStandardSetter_NullClass_ThrowsNPE() {
        // GIVEN
        Class<?> nullClass = null;
        String fieldName = "any";
        String alias = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonStandardSetter(nullClass, fieldName, alias), "Calling with a null class must throw NullPointerException");
    }

    @Test
    void addPermanentNonStandardSetter_MapCreationForNewClass() {
        // GIVEN
        Class<?> clazz = TestClassA.class;
        String fieldName = "myField";
        String alias = "myAlias";
        // WHEN
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, fieldName, alias);
        // THEN
        assertEquals(1, baseMap.size(), "Map should contain exactly one class entry");
        assertTrue(baseMap.containsKey(clazz), "Map must contain the newly added class");
        assertEquals(alias, baseMap.get(clazz).get(fieldName), "Inner map must contain the correct field‑alias pair");
    }

    @Test
    void addPermanentNonStandardSetter_ReuseExistingMap_AddSecondField() {
        // GIVEN
        Class<?> clazz = TestClassB.class;
        // first insertion
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, "firstField", "firstAlias");
        // second insertion
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, "secondField", "secondAlias");
        // THEN
        Map<String, String> inner = baseMap.get(clazz);
        assertNotNull(inner, "Inner map must exist");
        assertEquals(2, inner.size(), "Inner map should contain two entries");
        assertEquals("firstAlias", inner.get("firstField"));
        assertEquals("secondAlias", inner.get("secondField"));
    }

    @ParameterizedTest(name = "{index}: null {0}")
    @MethodSource("nullArgumentProvider")
    void addPermanentNonStandardSetter_NullArguments_ThrowNPE(String nullParam, Class<?> clazz, String fieldName, String alias) {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, fieldName, alias), "Passing null for " + nullParam + " must result in NullPointerException");
    }

    @Test
    void addPermanentNonStandardSetter_OverwriteExistingFieldMapping() {
        // GIVEN
        Class<?> clazz = TestClassD.class;
        String field = "duplicateField";
        // first insertion
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, field, "firstAlias");
        assertEquals("firstAlias", baseMap.get(clazz).get(field));
        // second insertion with a different alias
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, field, "secondAlias");
        // THEN
        assertEquals(1, baseMap.get(clazz).size(), "Inner map should still contain a single entry");
        assertEquals("secondAlias", baseMap.get(clazz).get(field), "Alias should be replaced by the second insertion");
    }

    @Test
    void addPermanentNonStandardSetter_SameAliasForDifferentFields() {
        // GIVEN
        Class<?> clazz = TestClassE.class;
        String sharedAlias = "sharedAlias";
        // first field
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, "fieldOne", sharedAlias);
        // second field
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, "fieldTwo", sharedAlias);
        // THEN
        Map<String, String> inner = baseMap.get(clazz);
        assertEquals(2, inner.size(), "Both fields should be present");
        assertEquals(sharedAlias, inner.get("fieldOne"));
        assertEquals(sharedAlias, inner.get("fieldTwo"));
    }

    @Test
    void addPermanentNonStandardSetter_EmptyStringArguments() {
        // GIVEN
        Class<?> clazz = TestClassF.class;
        String empty = "";
        // WHEN
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, empty, empty);
        // THEN
        Map<String, String> inner = baseMap.get(clazz);
        assertEquals(1, inner.size());
        assertTrue(inner.containsKey(empty), "Empty string should be a valid key");
        assertEquals(empty, inner.get(empty), "Empty string should be a valid value");
    }

    @Test
    void addPermanentNonStandardSetter_WhitespaceStringArguments() {
        // GIVEN
        Class<?> clazz = TestClassG.class;
        String fieldName = "   ";
        String alias = "\t";
        // WHEN
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, fieldName, alias);
        // THEN
        Map<String, String> inner = baseMap.get(clazz);
        assertEquals(1, inner.size());
        assertEquals(alias, inner.get(fieldName), "Whitespace strings must be stored exactly as provided");
    }

    @Test
    void addPermanentNonStandardSetter_BulkInsertion() {
        // GIVEN
        Class<?> clazz = TestClassH.class;
        // WHEN – insert 100 distinct field/alias pairs
        for (int i = 0; i < 100; i++) {
            String field = "field" + i;
            String alias = "alias" + i;
            ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, field, alias);
        }
        // THEN
        Map<String, String> inner = baseMap.get(clazz);
        assertNotNull(inner, "Inner map must exist after bulk insertion");
        assertEquals(100, inner.size(), "Inner map should contain exactly 100 entries");
        // Spot‑check a few random entries
        assertEquals("alias0", inner.get("field0"));
        assertEquals("alias42", inner.get("field42"));
        assertEquals("alias99", inner.get("field99"));
    }

    @Test
    void addPermanentNonStandardSetter_ConcurrentUpdates() throws Exception {
        // GIVEN
        Class<?> clazz = TestClassI.class;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Void> taskA = () -> {
            // signal ready
            ready.countDown();
            // wait for the start signal
            start.await();
            ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, "concurrentFieldA", "aliasA");
            return null;
        };
        Callable<Void> taskB = () -> {
            ready.countDown();
            start.await();
            ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, "concurrentFieldB", "aliasB");
            return null;
        };
        // Ensure both threads are ready before starting the race
        Future<Void> fA = executor.submit(taskA);
        Future<Void> fB = executor.submit(taskB);
        // both tasks are waiting at the latch
        ready.await();
        // release both at the same time
        start.countDown();
        // Wait for completion
        fA.get(5, TimeUnit.SECONDS);
        fB.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        // THEN – both entries must be present
        Map<String, String> inner = baseMap.get(clazz);
        assertNotNull(inner, "Inner map should be created");
        assertEquals(2, inner.size(), "Both concurrent insertions must be present");
        assertEquals("aliasA", inner.get("concurrentFieldA"));
        assertEquals("aliasB", inner.get("concurrentFieldB"));
    }
}
