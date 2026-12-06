package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedField_Test {

    private WriteOptionsBuilder builder;

    private static class AnotherSample {

        public int id;
    }

    // -----------------------------------------------------------------
    private static class SampleClass {

        public String visible;

        private String hidden;
    }

    private static class DupClass {

        public String dupField;
    }

    private static class NullFieldClass {

        public String maybeNull;
    }

    private static class EmptyStringClass {

        public String empty;
    }

    private static class ChainA {

        public String a;
    }

    private static class ChainB {

        public String b;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test so state does not leak between tests
        builder = new WriteOptionsBuilder();
    }

    private static Stream<Arguments> provideAddExcludedFieldScenarios() {
        return Stream.of(Arguments.of(SampleClass.class, "secret", Collections.singleton("secret"), "Single secret field should be stored"), Arguments.of(DupClass.class, "dupField", Collections.singleton("dupField"), "Duplicate addition should still result in a single entry (first call)"), Arguments.of(NullFieldClass.class, null, Collections.singleton(null), "Null field name should be stored as a single null entry"), Arguments.of(EmptyStringClass.class, "", Collections.singleton(""), "Empty string field name should be stored"));
    }

    @Test
    void addExcludedField_singleField_isRecorded() {
        // GIVEN
        Class<?> targetClass = SampleClass.class;
        String fieldName = "hidden";
        // WHEN
        WriteOptionsBuilder returned = builder.addExcludedField(targetClass, fieldName);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        Set<String> excluded = options.getExcludedFields(targetClass);
        assertNotNull(excluded, "Excluded set should not be null");
        assertTrue(excluded.contains(fieldName), "Excluded set should contain the added field");
        assertEquals(1, excluded.size(), "Excluded set should contain exactly one entry");
        assertThrows(UnsupportedOperationException.class, () -> excluded.add("another"), "Returned set should be unmodifiable");
    }

    @Test
    void addExcludedField_multipleCalls_accumulates() {
        // GIVEN
        Class<?> targetClass = SampleClass.class;
        String first = "first";
        String second = "second";
        // WHEN
        builder.addExcludedField(targetClass, first).addExcludedField(targetClass, second);
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(targetClass);
        assertNotNull(excluded);
        assertTrue(excluded.contains(first));
        assertTrue(excluded.contains(second));
        assertEquals(2, excluded.size());
    }

    @Test
    void addExcludedField_differentClasses_isolated() {
        // GIVEN
        Class<?> classA = SampleClass.class;
        Class<?> classB = AnotherSample.class;
        String fieldA = "aField";
        String fieldB = "bField";
        // WHEN
        builder.addExcludedField(classA, fieldA).addExcludedField(classB, fieldB);
        WriteOptions options = builder.build();
        // THEN
        Set<String> excludedA = options.getExcludedFields(classA);
        Set<String> excludedB = options.getExcludedFields(classB);
        assertNotNull(excludedA);
        assertNotNull(excludedB);
        assertTrue(excludedA.contains(fieldA));
        assertFalse(excludedA.contains(fieldB));
        assertTrue(excludedB.contains(fieldB));
        assertFalse(excludedB.contains(fieldA));
    }

    @Test
    void addExcludedField_nullClass_throwsNPE() {
        // GIVEN
        String field = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.addExcludedField(null, field));
    }

    /* --------------------------------------------------------------
     *  Duplicate field name for the same class – Set semantics.
     * -------------------------------------------------------------- */
    @Test
    void addExcludedField_duplicateFieldName_isIgnored() {
        // GIVEN
        Class<?> dupClass = DupClass.class;
        String dupField = "dupField";
        // WHEN
        builder.addExcludedField(dupClass, dupField).addExcludedField(dupClass, // duplicate
        dupField);
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(dupClass);
        assertNotNull(excluded);
        assertTrue(excluded.contains(dupField));
        assertEquals(1, excluded.size(), "Duplicate field names must not create multiple entries");
    }

    /* --------------------------------------------------------------
     *  Null field name – LinkedHashSet permits null values.
     * -------------------------------------------------------------- */
    @Test
    void addExcludedField_nullFieldName_isStored() {
        // GIVEN
        Class<?> clazz = NullFieldClass.class;
        // WHEN
        builder.addExcludedField(clazz, null);
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        assertNotNull(excluded);
        assertTrue(excluded.contains(null), "Set should contain the null field name");
        assertEquals(1, excluded.size());
    }

    /* --------------------------------------------------------------
     *  Empty string field name – valid and should be stored.
     * -------------------------------------------------------------- */
    @Test
    void addExcludedField_emptyStringFieldName_isStored() {
        // GIVEN
        Class<?> clazz = EmptyStringClass.class;
        String empty = "";
        // WHEN
        builder.addExcludedField(clazz, empty);
        WriteOptions options = builder.build();
        // THEN
        Set<String> excluded = options.getExcludedFields(clazz);
        assertNotNull(excluded);
        assertTrue(excluded.contains(empty), "Set should contain the empty string");
        assertEquals(1, excluded.size());
    }

    /* --------------------------------------------------------------
     *  Chaining multiple calls across different classes.
     * -------------------------------------------------------------- */
    @Test
    void addExcludedField_chainingMultipleCalls_preservesAll() {
        // GIVEN
        Class<?> classA = ChainA.class;
        Class<?> classB = ChainB.class;
        String fieldA = "fieldA";
        String fieldB = "fieldB";
        // WHEN
        WriteOptionsBuilder returned = builder.addExcludedField(classA, fieldA).addExcludedField(classB, fieldB);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Chained calls must return the same builder instance");
        Set<String> excludedA = options.getExcludedFields(classA);
        Set<String> excludedB = options.getExcludedFields(classB);
        assertNotNull(excludedA);
        assertNotNull(excludedB);
        assertTrue(excludedA.contains(fieldA));
        assertFalse(excludedA.contains(fieldB));
        assertTrue(excludedB.contains(fieldB));
        assertFalse(excludedB.contains(fieldA));
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering basic addition, duplicate handling,
     *  null field, and empty string in a single data‑driven method.
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideAddExcludedFieldScenarios")
    void addExcludedField_parameterizedScenarios(Class<?> clazz, String fieldName, Set<String> expectedSet, String description) {
        // WHEN
        builder.addExcludedField(clazz, fieldName);
        WriteOptions options = builder.build();
        // THEN
        Set<String> actual = options.getExcludedFields(clazz);
        assertEquals(expectedSet, actual, description);
    }
}