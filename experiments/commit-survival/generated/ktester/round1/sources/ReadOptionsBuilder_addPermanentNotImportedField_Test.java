package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNotImportedField_Test {

    /**
     * Holds a reference to the private static {@code BASE_NOT_IMPORTED_FIELDS} map of {@link ReadOptionsBuilder}.
     */
    private static Map<Class<?>, Set<String>> baseNotImportedFieldsMap;

    /* -------------------------------------------------------------
     * Helper classes used as distinct keys in the map for the tests.
     * ------------------------------------------------------------- */
    private static class SampleClass {
    }

    private static class EmptyFieldClass {
    }

    private static class WhitespaceFieldClass {
    }

    private static class MultiFieldClass {
    }

    private static class DifferentClass {
    }

    /**
     * Simple class used as a generic fallback key.
     */
    private static class DummyClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static map via reflection once for the whole test suite.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        // The field is static, so the target object is null.
        // The map is a ConcurrentHashMap, but we treat it as a generic Map.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) mapField.get(null);
        baseNotImportedFieldsMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseNotImportedFieldsMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseNotImportedFieldsMap.clear();
    }

    /**
     * Resolve the textual class identifier used in the JSON test data to a real {@link Class} object.
     *
     * @param name the class name from the test case (may be null, a primitive name, an array, or a dummy name)
     * @return the corresponding {@link Class} object, or {@code null} if the input is {@code null}
     */
    private static Class<?> resolveClass(String name) {
        if (name == null) {
            return null;
        }
        switch(name) {
            case "com.example.SampleClass":
                return SampleClass.class;
            case "com.example.EmptyFieldClass":
                return EmptyFieldClass.class;
            case "com.example.WhitespaceFieldClass":
                return WhitespaceFieldClass.class;
            case "com.example.MultiFieldClass":
                return MultiFieldClass.class;
            case "com.example.DifferentClass":
                return DifferentClass.class;
            case "int":
                return int.class;
            case "java.lang.String[]":
                return String[].class;
            default:
                // Fallback – any other name just maps to a generic dummy class.
                return DummyClass.class;
        }
    }

    private static Stream<Arguments> multipleDistinctFieldsProvider() {
        return Stream.of(Arguments.of("firstField"), Arguments.of("secondField"));
    }

    @Test
    void addPermanentNotImportedField_InsertsNewEntry() {
        // given
        Class<?> clazz = DummyClass.class;
        String fieldName = "someField";
        // when
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        // then
        assertTrue(baseNotImportedFieldsMap.containsKey(clazz), "The map should contain the class after insertion.");
        Set<String> fields = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(fields, "The set of fields should not be null.");
        assertEquals(1, fields.size(), "Exactly one field name should be stored.");
        assertTrue(fields.contains(fieldName), "The stored set should contain the inserted field name.");
    }

    @Test
    void addPermanentNotImportedField_AppendsMultipleFieldsForSameClass() {
        // given
        Class<?> clazz = DummyClass.class;
        String fieldA = "fieldA";
        String fieldB = "fieldB";
        // when
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldA);
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldB);
        // then
        Set<String> fields = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(fields, "The set of fields should not be null.");
        assertEquals(2, fields.size(), "Both field names should be stored.");
        assertTrue(fields.contains(fieldA));
        assertTrue(fields.contains(fieldB));
    }

    @Test
    void addPermanentNotImportedField_IsIdempotentForSameField() {
        // given
        Class<?> clazz = DummyClass.class;
        String fieldName = "duplicateField";
        // when
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        // duplicate
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        // then
        Set<String> fields = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(fields, "The set of fields should not be null.");
        assertEquals(1, fields.size(), "Adding the same field twice should not create duplicates.");
        assertTrue(fields.contains(fieldName));
    }

    // -----------------------------------------------------------------
    @Test
    void addFieldForNewClass_InsertsEntry() {
        // given
        Class<?> clazz = resolveClass("com.example.SampleClass");
        String fieldName = "myField";
        // when
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        // then
        assertTrue(baseNotImportedFieldsMap.containsKey(clazz), "Map should contain the newly added class.");
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains(fieldName));
    }

    // -----------------------------------------------------------------
    @Test
    void addFieldForExistingClass_AppendsField() {
        Class<?> clazz = resolveClass("com.example.SampleClass");
        String first = "myField";
        String second = "anotherField";
        // first insertion creates the set
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, first);
        // second insertion should add to the same set
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, second);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(2, set.size());
        assertTrue(set.contains(first));
        assertTrue(set.contains(second));
    }

    // -----------------------------------------------------------------
    @Test
    void nullClassParameter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(null, "someField"));
    }

    // -----------------------------------------------------------------
    @Test
    void nullFieldNameParameter_throwsNullPointerException() {
        Class<?> clazz = resolveClass("com.example.SampleClass");
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotImportedField(clazz, null));
    }

    // -----------------------------------------------------------------
    @Test
    void addDuplicateFieldName_IsIdempotent() {
        Class<?> clazz = resolveClass("com.example.SampleClass");
        String field = "myField";
        // first addition
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, field);
        // duplicate addition
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, field);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size(), "Duplicate field should not create a second entry.");
        assertTrue(set.contains(field));
    }

    // -----------------------------------------------------------------
    @Test
    void addEmptyStringFieldName_accepted() {
        Class<?> clazz = resolveClass("com.example.EmptyFieldClass");
        // empty string
        String field = "";
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, field);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains(field));
    }

    // -----------------------------------------------------------------
    @Test
    void addWhitespaceFieldName_accepted() {
        Class<?> clazz = resolveClass("com.example.WhitespaceFieldClass");
        // three spaces
        String field = "   ";
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, field);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains(field));
    }

    // -----------------------------------------------------------------
    @Test
    void addFieldToPrimitiveClass_accepted() {
        Class<?> clazz = resolveClass("int");
        String field = "primitiveField";
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, field);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains(field));
    }

    // -----------------------------------------------------------------
    @Test
    void addFieldToArrayClass_accepted() {
        Class<?> clazz = resolveClass("java.lang.String[]");
        String field = "arrayField";
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, field);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains(field));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => field=''{0}''")
    @MethodSource("multipleDistinctFieldsProvider")
    void addMultipleDistinctFieldsToSameClass(String fieldName) {
        Class<?> clazz = resolveClass("com.example.MultiFieldClass");
        ReadOptionsBuilder.addPermanentNotImportedField(clazz, fieldName);
        Set<String> set = baseNotImportedFieldsMap.get(clazz);
        assertNotNull(set);
        // The set size grows with each invocation because the test method is executed
        // separately for each argument; we only verify that the current field is present.
        assertTrue(set.contains(fieldName));
    }

    // -----------------------------------------------------------------
    @Test
    void addFieldToDifferentClass_DoesNotOverwriteExistingEntries() {
        // First class
        Class<?> firstClazz = resolveClass("com.example.SampleClass");
        String firstField = "uniqueField";
        // Second class
        Class<?> secondClazz = resolveClass("com.example.DifferentClass");
        String secondField = "otherField";
        // add to first class
        ReadOptionsBuilder.addPermanentNotImportedField(firstClazz, firstField);
        // add to second class
        ReadOptionsBuilder.addPermanentNotImportedField(secondClazz, secondField);
        // verify both entries exist independently
        Set<String> firstSet = baseNotImportedFieldsMap.get(firstClazz);
        Set<String> secondSet = baseNotImportedFieldsMap.get(secondClazz);
        assertNotNull(firstSet);
        assertNotNull(secondSet);
        assertTrue(firstSet.contains(firstField));
        assertTrue(secondSet.contains(secondField));
        assertEquals(1, firstSet.size());
        assertEquals(1, secondSet.size());
    }
}
