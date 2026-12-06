package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentExcludedField_Test {

    /**
     * Holds a snapshot of the original static map so we can restore it after all tests.
     */
    private static Map<Class<?>, Set<String>> originalMapSnapshot;

    /**
     * Simple helper classes used as keys in the map.
     */
    static class SampleClass {
    }

    static class SampleClass2 {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Keep a shallow copy of the original map (the values are mutable sets,
        // but we will clear the whole map before each test, so a shallow copy is enough).
        originalMapSnapshot = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state for every test.
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original static map (in case other tests in the suite rely on it).
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.putAll(originalMapSnapshot);
    }

    static Stream<Arguments> edgeCaseFieldNames() {
        return Stream.of(Arguments.of("", "empty string"), Arguments.of("   ", "whitespace-only string"), Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?", "special‑character string"));
    }

    @Test
    void addPermanentExcludedFieldAddsNewEntry() {
        // Arrange
        Class<?> targetClass = String.class;
        String fieldName = "value";
        // Act
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, fieldName);
        // Assert
        Set<String> excluded = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(targetClass);
        assertNotNull(excluded, "The map should contain an entry for the target class");
        assertTrue(excluded.contains(fieldName), "The field name should be stored in the set");
    }

    @Test
    void addPermanentExcludedFieldAccumulatesMultipleFieldsForSameClass() {
        // Arrange
        Class<?> targetClass = Integer.class;
        String field1 = "first";
        String field2 = "second";
        // Act
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, field1);
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, field2);
        // Assert
        Set<String> excluded = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(targetClass);
        assertNotNull(excluded);
        assertEquals(2, excluded.size(), "Both field names should be present");
        assertTrue(excluded.contains(field1));
        assertTrue(excluded.contains(field2));
    }

    @Test
    void addPermanentExcludedFieldCreatesSetWhenAbsent() {
        // Arrange
        Class<?> targetClass = Double.class;
        String fieldName = "someField";
        // Pre‑condition: map should not contain the class yet.
        assertFalse(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.containsKey(targetClass));
        // Act
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, fieldName);
        // Assert
        assertTrue(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.containsKey(targetClass), "The class key should be created in the map");
        assertTrue(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(targetClass).contains(fieldName));
    }

    @Test
    void addPermanentExcludedFieldWithNullClassThrowsNPE() {
        String field = "any";
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(null, field), "Passing a null class should result in NullPointerException");
    }

    @Test
    void addPermanentExcludedFieldWithNullFieldNameAddsNullEntry() {
        // Arrange
        Class<?> targetClass = Float.class;
        // Act
        WriteOptionsBuilder.addPermanentExcludedField(targetClass, null);
        // Assert
        Set<String> excluded = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(targetClass);
        assertNotNull(excluded);
        assertTrue(excluded.contains(null), "A null field name should be stored as a set element");
    }

    @Test
    void addPermanentExcludedFieldCreatesEntryWhenAbsent() {
        Class<?> target = SampleClass.class;
        String field = "firstField";
        // Pre‑condition: map does not contain the class.
        assertFalse(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.containsKey(target));
        WriteOptionsBuilder.addPermanentExcludedField(target, field);
        // Verify entry creation and correct content.
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(target);
        assertNotNull(set, "Map should contain a Set for the target class");
        assertTrue(set.contains(field), "Set should contain the added field name");
    }

    @Test
    void addPermanentExcludedFieldIgnoresDuplicateFieldNames() {
        Class<?> target = SampleClass.class;
        String field = "duplicate";
        WriteOptionsBuilder.addPermanentExcludedField(target, field);
        // Adding the same field again should not increase the set size.
        WriteOptionsBuilder.addPermanentExcludedField(target, field);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(target);
        assertNotNull(set);
        assertEquals(1, set.size(), "Duplicate field should not increase Set size");
    }

    @Test
    void addPermanentExcludedFieldWithNullFieldNameThrowsNPE() {
        Class<?> target = SampleClass.class;
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentExcludedField(target, null), "Passing a null field name should result in NullPointerException");
    }

    @Test
    void addPermanentExcludedFieldIsIsolatedPerClass() {
        // First class
        WriteOptionsBuilder.addPermanentExcludedField(SampleClass.class, "alpha");
        // Second class
        WriteOptionsBuilder.addPermanentExcludedField(SampleClass2.class, "beta");
        // Verify both keys exist independently.
        assertTrue(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.containsKey(SampleClass.class));
        assertTrue(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.containsKey(SampleClass2.class));
        Set<String> set1 = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SampleClass.class);
        Set<String> set2 = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SampleClass2.class);
        assertEquals(Set.of("alpha"), set1);
        assertEquals(Set.of("beta"), set2);
    }

    @ParameterizedTest(name = "addPermanentExcludedField stores {1}")
    @MethodSource("edgeCaseFieldNames")
    void addPermanentExcludedFieldStoresEdgeCaseFieldNames(String fieldName, String description) {
        WriteOptionsBuilder.addPermanentExcludedField(SampleClass.class, fieldName);
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SampleClass.class);
        assertNotNull(set);
        assertTrue(set.contains(fieldName), "Set should contain the " + description);
    }

    @Test
    void addPermanentExcludedFieldIsCaseSensitive() {
        WriteOptionsBuilder.addPermanentExcludedField(SampleClass.class, "Field");
        WriteOptionsBuilder.addPermanentExcludedField(SampleClass.class, "field");
        Set<String> set = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SampleClass.class);
        assertNotNull(set);
        assertEquals(2, set.size(), "Case‑different strings should be treated as distinct");
        assertTrue(set.containsAll(Arrays.asList("Field", "field")));
    }

    @Test
    void addPermanentExcludedFieldReusesSetInstanceForSameClass() {
        Class<?> target = SampleClass.class;
        // First insertion – capture the Set instance.
        WriteOptionsBuilder.addPermanentExcludedField(target, "first");
        Set<String> firstSet = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(target);
        assertNotNull(firstSet);
        int firstIdentityHash = System.identityHashCode(firstSet);
        // Second insertion – obtain the Set again and compare identity.
        WriteOptionsBuilder.addPermanentExcludedField(target, "second");
        Set<String> secondSet = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(target);
        assertNotNull(secondSet);
        int secondIdentityHash = System.identityHashCode(secondSet);
        assertSame(firstSet, secondSet, "The Set instance should be reused");
        assertEquals(2, secondSet.size(), "Set size should reflect both added fields");
        assertEquals(firstIdentityHash, secondIdentityHash, "Identity hash should remain unchanged");
    }
}