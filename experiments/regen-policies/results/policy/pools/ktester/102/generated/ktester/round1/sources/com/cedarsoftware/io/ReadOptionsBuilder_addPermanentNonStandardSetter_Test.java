package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNonStandardSetter_Test {

    /**
     * Holds a reference to the private static field {@code BASE_NONSTANDARD_SETTERS}.
     */
    private static Field baseNonStandardSettersField;

    /* -------------------------------------------------------------
     *  Helper class used only for testing – no production logic.
     * ------------------------------------------------------------- */
    private static class Sample {
        // empty – only its Class object is needed.
    }

    /* -------------------------------------------------------------
     *  Helper classes used only for testing – no production logic.
     * ------------------------------------------------------------- */
    private static class TestClassA {
    }

    private static class TestClassB {
    }

    private static class TestClassC {
    }

    private static class TestClassD {
    }

    private static class TestClassE {
    }

    private static class TestClassF {
    }

    private static class TestClassG {
    }

    private static class TestClassH {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
        baseNonStandardSettersField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        baseNonStandardSettersField.setAccessible(true);
        // Ensure a clean state before any test runs.
        clearBaseNonStandardSetters();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        clearBaseNonStandardSetters();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset accessibility – not strictly required but tidy.
        baseNonStandardSettersField.setAccessible(false);
    }

    /**
     * Helper that empties the static map.
     */
    private static void clearBaseNonStandardSetters() {
        Map<Class<?>, Map<String, String>> map = baseNonStandardSettersMap();
        // The map is a ConcurrentHashMap – clear is thread‑safe.
        map.clear();
    }

    /**
     * Cached reference to the map instance used during the test run.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> baseNonStandardSettersMap() {
        try {
            return (Map<Class<?>, Map<String, String>>) baseNonStandardSettersField.get(null);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access BASE_NONSTANDARD_SETTERS", e);
        }
    }

    @Test
    void addsEntryToBaseNonStandardSetters() {
        // GIVEN
        Class<?> targetClass = TestClassA.class;
        String fieldName = "fieldOne";
        String alias = "aliasOne";
        // WHEN
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, alias);
        // THEN
        Map<Class<?>, Map<String, String>> outer = baseNonStandardSettersMap();
        assertTrue(outer.containsKey(targetClass), "Outer map should contain the target class");
        Map<String, String> inner = outer.get(targetClass);
        assertNotNull(inner, "Inner map must not be null");
        assertEquals(alias, inner.get(fieldName), "Alias should be stored for the field");
    }

    @Test
    void addingSameFieldOverridesPreviousAlias() {
        // GIVEN
        Class<?> targetClass = Sample.class;
        String fieldName = "field";
        String firstAlias = "first";
        String secondAlias = "second";
        // WHEN – first insertion
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, firstAlias);
        // AND – second insertion (same class & field, different alias)
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, secondAlias);
        // THEN
        Map<String, String> inner = baseNonStandardSettersMap().get(targetClass);
        assertNotNull(inner, "Inner map must exist");
        assertEquals(1, inner.size(), "Only one entry should exist for the field");
        assertEquals(secondAlias, inner.get(fieldName), "Second alias should have overwritten the first");
    }

    @Test
    void nullClassThrowsNullPointerException() {
        // GIVEN
        Class<?> nullClass = null;
        String fieldName = "field";
        String alias = "alias";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonStandardSetter(nullClass, fieldName, alias), "Passing a null class should result in NPE");
    }

    @Test
    void addingMultipleFieldsToSameClass() {
        // GIVEN
        Class<?> targetClass = TestClassB.class;
        // WHEN – first field
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, "firstField", "firstAlias");
        // AND – second field
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, "secondField", "secondAlias");
        // THEN
        Map<String, String> inner = baseNonStandardSettersMap().get(targetClass);
        assertNotNull(inner, "Inner map must exist");
        assertEquals(2, inner.size(), "Both fields should be present");
        assertEquals("firstAlias", inner.get("firstField"));
        assertEquals("secondAlias", inner.get("secondField"));
    }

    @Test
    void overwritingExistingFieldAlias() {
        // GIVEN
        Class<?> targetClass = TestClassC.class;
        String field = "dupField";
        // WHEN – original alias
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, field, "originalAlias");
        // AND – new alias for the same field
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, field, "newAlias");
        // THEN
        Map<String, String> inner = baseNonStandardSettersMap().get(targetClass);
        assertNotNull(inner);
        assertEquals(1, inner.size(), "Only one entry should exist for the field");
        assertEquals("newAlias", inner.get(field), "New alias should have overwritten the original");
    }

    @Test
    void entriesForDifferentClassesAreIndependent() {
        // GIVEN
        Class<?> classD = TestClassD.class;
        Class<?> classE = TestClassE.class;
        // WHEN – add entry for class D
        ReadOptionsBuilder.addPermanentNonStandardSetter(classD, "fieldX", "aliasX");
        // AND – add entry for class E
        ReadOptionsBuilder.addPermanentNonStandardSetter(classE, "fieldY", "aliasY");
        // THEN – verify both mappings exist and do not interfere
        Map<Class<?>, Map<String, String>> outer = baseNonStandardSettersMap();
        Map<String, String> innerD = outer.get(classD);
        assertNotNull(innerD);
        assertEquals("aliasX", innerD.get("fieldX"));
        Map<String, String> innerE = outer.get(classE);
        assertNotNull(innerE);
        assertEquals("aliasY", innerE.get("fieldY"));
        assertNotSame(innerD, innerE, "Separate inner maps should be created for each class");
    }

    @Test
    void nullFieldNameThrowsNullPointerException() {
        // GIVEN
        Class<?> clazz = TestClassF.class;
        String alias = "aliasF";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, null, alias), "Passing a null fieldName should result in NPE");
    }

    @Test
    void nullAliasThrowsNullPointerException() {
        // GIVEN
        Class<?> clazz = TestClassG.class;
        String fieldName = "fieldG";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, fieldName, null), "Passing a null alias should result in NPE");
    }

    @Test
    void emptyFieldNameAndAliasAreStoredCorrectly() {
        // GIVEN
        Class<?> clazz = TestClassH.class;
        String emptyField = "";
        String emptyAlias = "";
        // WHEN
        ReadOptionsBuilder.addPermanentNonStandardSetter(clazz, emptyField, emptyAlias);
        // THEN
        Map<String, String> inner = baseNonStandardSettersMap().get(clazz);
        assertNotNull(inner, "Inner map must exist");
        assertTrue(inner.containsKey(emptyField), "Empty field name should be a key");
        assertEquals(emptyAlias, inner.get(emptyField), "Empty alias should be stored as value");
    }
}