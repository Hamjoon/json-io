package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_addExcludedField_Test {

    private WriteOptionsBuilder builder;

    /**
     * Simple class used as a key for excluded‑field registration.
     */
    private static class SampleClass {

        public String kept;

        public String secret;
    }

    private static class SuperClass {

        public String superField;
    }

    private static class SubClass extends SuperClass {

        public String subField;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
        builder = new WriteOptionsBuilder();
    }

    private static Stream<Arguments> basicScenarios() {
        return Stream.of(// group: addExcludedField - basic functionality
        Arguments.of(String.class, "myField", Set.of("myField"), "First call creates a set with the supplied field"), Arguments.of(String.class, "otherField", Set.of("myField", "otherField"), "Second call adds another field to the same set"), // group: addExcludedField - null field name handling
        Arguments.of(Integer.class, null, Set.of((String) null), "Null field name is stored as a null element"), // group: addExcludedField - empty field name
        Arguments.of(Boolean.class, "", Set.of(""), "Empty string is stored as a field name"));
    }

    @Test
    void addExcludedField_registersFieldForClass() {
        // Given
        String fieldName = "secret";
        // When
        builder.addExcludedField(SampleClass.class, fieldName);
        WriteOptions options = builder.build();
        // Then
        Set<String> excluded = options.getExcludedFields(SampleClass.class);
        assertNotNull(excluded, "Excluded set should not be null");
        assertTrue(excluded.contains(fieldName), "Excluded set should contain the field that was added");
    }

    @Test
    void addExcludedField_multipleCalls_accumulateFields() {
        // Given
        String first = "secret";
        String second = "kept";
        // When
        builder.addExcludedField(SampleClass.class, first).addExcludedField(SampleClass.class, second);
        WriteOptions options = builder.build();
        // Then
        Set<String> excluded = options.getExcludedFields(SampleClass.class);
        assertEquals(2, excluded.size(), "Both fields should be present");
        assertTrue(excluded.contains(first));
        assertTrue(excluded.contains(second));
    }

    @Test
    void addExcludedField_nullClass_throwsNullPointerException() {
        // When / Then
        assertThrows(NullPointerException.class, () -> builder.addExcludedField(null, "anyField"));
    }

    @Test
    void addExcludedField_nullFieldName_throwsNullPointerException() {
        // When / Then
        assertThrows(NullPointerException.class, () -> builder.addExcludedField(SampleClass.class, null));
    }

    @Test
    void addExcludedField_firstCall_createsSetAndAddsField() {
        builder.addExcludedField(String.class, "myField");
        WriteOptions options = builder.build();
        Set<String> excluded = options.getExcludedFields(String.class);
        assertNotNull(excluded, "Excluded set must not be null");
        assertEquals(1, excluded.size());
        assertTrue(excluded.contains("myField"));
    }

    @Test
    void addExcludedField_secondCall_sameClass_accumulates() {
        builder.addExcludedField(String.class, "myField").addExcludedField(String.class, "otherField");
        WriteOptions options = builder.build();
        Set<String> excluded = options.getExcludedFields(String.class);
        assertEquals(2, excluded.size());
        assertTrue(excluded.containsAll(Arrays.asList("myField", "otherField")), "Both fields should be present");
    }

    @Test
    void addExcludedField_differentClass_independentSets() {
        builder.addExcludedField(String.class, "myField").addExcludedField(Date.class, "dateField");
        WriteOptions options = builder.build();
        Set<String> stringSet = options.getExcludedFields(String.class);
        Set<String> dateSet = options.getExcludedFields(Date.class);
        assertEquals(Set.of("myField"), stringSet);
        assertEquals(Set.of("dateField"), dateSet);
    }

    @Test
    void addExcludedField_nullFieldName_allowsNullElement() {
        builder.addExcludedField(Integer.class, null);
        WriteOptions options = builder.build();
        Set<String> excluded = options.getExcludedFields(Integer.class);
        assertEquals(1, excluded.size());
        assertTrue(excluded.contains(null), "Set should contain the null field name");
    }

    @Test
    void addExcludedField_emptyFieldName_isStored() {
        builder.addExcludedField(Boolean.class, "");
        WriteOptions options = builder.build();
        Set<String> excluded = options.getExcludedFields(Boolean.class);
        assertEquals(1, excluded.size());
        assertTrue(excluded.contains(""), "Empty string should be stored as a field name");
    }

    @Test
    void addExcludedField_duplicateFieldName_isIgnored() {
        builder.addExcludedField(Long.class, "dupField").addExcludedField(Long.class, // duplicate
        "dupField");
        WriteOptions options = builder.build();
        Set<String> excluded = options.getExcludedFields(Long.class);
        assertEquals(1, excluded.size(), "Duplicate field name must not increase set size");
        assertTrue(excluded.contains("dupField"));
    }

    @Test
    void addExcludedField_preservesInsertionOrder() {
        builder.addExcludedField(String.class, "first").addExcludedField(String.class, "second").addExcludedField(String.class, "third");
        WriteOptions options = builder.build();
        Set<String> excluded = options.getExcludedFields(String.class);
        // LinkedHashSet preserves insertion order – we can verify via iterator
        List<String> iterationOrder = new ArrayList<>(excluded);
        assertEquals(List.of("first", "second", "third"), iterationOrder, "Insertion order must be preserved");
    }

    @Test
    void addExcludedField_superClassAndSubClass_areIndependent() {
        builder.addExcludedField(SuperClass.class, "superField").addExcludedField(SubClass.class, "subField");
        WriteOptions options = builder.build();
        Set<String> superSet = options.getExcludedFields(SuperClass.class);
        Set<String> subSet = options.getExcludedFields(SubClass.class);
        assertEquals(Set.of("superField"), superSet);
        assertEquals(Set.of("subField"), subSet);
        assertFalse(subSet.contains("superField"), "Subclass set must not contain superclass's excluded field");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicScenarios")
    void addExcludedField_parameterized(Class<?> clazz, String fieldName, Set<String> expectedSet, String description) {
        // The builder may already contain entries from previous arguments in this test method,
        // so we create a fresh builder for each invocation.
        WriteOptionsBuilder localBuilder = new WriteOptionsBuilder();
        // Apply the field name (may be null)
        localBuilder.addExcludedField(clazz, fieldName);
        // For the "otherField" case we need the previous "myField" already present.
        if (expectedSet.size() > 1) {
            // add the first element manually to mimic the sequential calls in the JSON spec
            localBuilder.addExcludedField(clazz, "myField");
        }
        WriteOptions options = localBuilder.build();
        Set<String> actual = options.getExcludedFields(clazz);
        assertEquals(expectedSet, actual);
    }
}
