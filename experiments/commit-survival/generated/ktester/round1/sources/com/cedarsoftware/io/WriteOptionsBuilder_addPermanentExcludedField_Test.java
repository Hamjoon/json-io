package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentExcludedField_Test {

    /* --------------------------------------------------------------------- */
    private static class SampleClass {

        private String secret;

        private String other;
    }

    private static class AnotherClass {

        private int id;
    }

    /* --------------------------------------------------------------------- */
    private static class DummyClass {
    }

    private static class DummyClass2 {
    }

    /**
     * Clear the static map before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The map is a ConcurrentHashMap; we can safely clear it.
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
    }

    /**
     * Data for the first‑insertion scenario.
     */
    static Stream<Arguments> firstInsertionProvider() {
        return Stream.of(Arguments.of(DummyClass.class, "firstField"));
    }

    /**
     * Data for the additional‑insertion scenario (class already has one entry).
     */
    static Stream<Arguments> additionalInsertionProvider() {
        return Stream.of(Arguments.of(DummyClass.class, "firstField", "secondField"));
    }

    /**
     * Data for duplicate‑field scenario.
     */
    static Stream<Arguments> duplicateFieldProvider() {
        return Stream.of(Arguments.of(DummyClass.class, "firstField"));
    }

    /**
     * Data for null‑class scenario (expects NPE).
     */
    static Stream<Arguments> nullClassProvider() {
        return Stream.of(Arguments.of(null, "anyField"));
    }

    /**
     * Data for null‑field‑name scenario (expects NPE).
     */
    static Stream<Arguments> nullFieldProvider() {
        return Stream.of(Arguments.of(DummyClass.class, null));
    }

    /**
     * Data for isolation between distinct classes.
     */
    static Stream<Arguments> isolationProvider() {
        return Stream.of(Arguments.of(DummyClass.class, "alpha", DummyClass2.class, "beta"));
    }

    @Test
    void addPermanentExcludedField_ShouldCreateEntryForClass() {
        // given
        Class<?> targetClass = SampleClass.class;
        String fieldName = "secret";
        // when
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, fieldName);
        // then
        Map<Class<?>, Set<String>> map = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES;
        assertTrue(map.containsKey(targetClass), "Map should contain the target class as a key");
        assertTrue(map.get(targetClass).contains(fieldName), "Set should contain the excluded field name");
    }

    @Test
    void addPermanentExcludedField_ShouldAccumulateMultipleFieldsForSameClass() {
        // given
        Class<?> targetClass = SampleClass.class;
        String field1 = "first";
        String field2 = "second";
        // when
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, field1);
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, field2);
        // then
        Set<String> excluded = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(targetClass);
        assertNotNull(excluded, "Excluded set must not be null");
        assertEquals(2, excluded.size(), "Both fields should be stored");
        assertTrue(excluded.contains(field1));
        assertTrue(excluded.contains(field2));
    }

    @Test
    void addPermanentExcludedField_ShouldHandleMultipleClassesIndependently() {
        // given
        Class<?> classA = SampleClass.class;
        Class<?> classB = AnotherClass.class;
        String fieldA = "alpha";
        String fieldB = "beta";
        // when
        WriteOptionsBuilder.addPermanentExcludedField(classA, fieldA);
        WriteOptionsBuilder.addPermanentExcludedField(classB, fieldB);
        // then
        Map<Class<?>, Set<String>> map = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES;
        assertTrue(map.containsKey(classA));
        assertTrue(map.containsKey(classB));
        assertTrue(map.get(classA).contains(fieldA));
        assertTrue(map.get(classB).contains(fieldB));
        assertFalse(map.get(classA).contains(fieldB));
        assertFalse(map.get(classB).contains(fieldA));
    }

    @ParameterizedTest
    @MethodSource("firstInsertionProvider")
    void addPermanentExcludedField_firstInsertion_createsEntry(Class<?> clazz, String fieldName) {
        // when
        WriteOptionsBuilder.addPermanentExcludedField(clazz, fieldName);
        // then
        Map<Class<?>, Set<String>> map = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES;
        assertTrue(map.containsKey(clazz), "Map should contain the target class as a key");
        Set<String> set = map.get(clazz);
        assertNotNull(set, "Set for the class must not be null");
        assertEquals(1, set.size(), "Exactly one field should be stored");
        assertTrue(set.contains(fieldName), "Stored set should contain the inserted field name");
    }

    @ParameterizedTest
    @MethodSource("additionalInsertionProvider")
    void addPermanentExcludedField_additionalInsertion_accumulatesFields(Class<?> clazz, String firstField, String secondField) {
        // pre‑populate with the first field
        WriteOptionsBuilder.addPermanentExcludedField(clazz, firstField);
        // when: add a second distinct field
        WriteOptionsBuilder.addPermanentExcludedField(clazz, secondField);
        // then
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(clazz);
        assertNotNull(set, "Set must exist after second insertion");
        assertEquals(2, set.size(), "Both fields should be present");
        assertTrue(set.contains(firstField));
        assertTrue(set.contains(secondField));
    }

    @ParameterizedTest
    @MethodSource("duplicateFieldProvider")
    void addPermanentExcludedField_duplicateField_noDuplicateInSet(Class<?> clazz, String fieldName) {
        // first insertion
        WriteOptionsBuilder.addPermanentExcludedField(clazz, fieldName);
        // duplicate insertion
        WriteOptionsBuilder.addPermanentExcludedField(clazz, fieldName);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(clazz);
        assertNotNull(set);
        assertEquals(1, set.size(), "Set size should remain 1 after duplicate insertion");
        assertTrue(set.contains(fieldName));
    }

    @ParameterizedTest
    @MethodSource("nullClassProvider")
    void addPermanentExcludedField_nullClass_throwsNullPointerException(Class<?> clazz, String fieldName) {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(clazz, fieldName), "Passing a null class should result in NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("nullFieldProvider")
    void addPermanentExcludedField_nullFieldName_throwsNullPointerException(Class<?> clazz, String fieldName) {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(clazz, fieldName), "Passing a null field name should result in NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("isolationProvider")
    void addPermanentExcludedField_multipleDistinctClasses_isolated(Class<?> classA, String fieldA, Class<?> classB, String fieldB) {
        // add entry for first class
        WriteOptionsBuilder.addPermanentExcludedField(classA, fieldA);
        // verify only classA is present
        Map<Class<?>, Set<String>> mapAfterFirst = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES;
        assertTrue(mapAfterFirst.containsKey(classA));
        assertFalse(mapAfterFirst.containsKey(classB));
        assertTrue(mapAfterFirst.get(classA).contains(fieldA));
        // add entry for second class
        WriteOptionsBuilder.addPermanentExcludedField(classB, fieldB);
        // verify both keys exist with correct values
        Map<Class<?>, Set<String>> finalMap = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES;
        assertTrue(finalMap.containsKey(classA));
        assertTrue(finalMap.containsKey(classB));
        assertTrue(finalMap.get(classA).contains(fieldA));
        assertTrue(finalMap.get(classB).contains(fieldB));
        // ensure no cross‑contamination
        assertFalse(finalMap.get(classA).contains(fieldB));
        assertFalse(finalMap.get(classB).contains(fieldA));
    }
}