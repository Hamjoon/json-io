package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import static com.cedarsoftware.util.CollectionUtilities.listOf;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedFields_Test {

    /**
     * Simple POJO used for the tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    @Test
    void testAddExcludedFieldsSingle() {
        // Arrange – exclude the property "value" for Example.class
        Collection<String> excluded = listOf("value");
        // Act – build the options with the excluded field
        WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(Example.class, excluded).build();
        // Assert – the excluded set contains the entry
        assertTrue(opts.getExcludedFields(Example.class).contains("value"), "Excluded fields should contain 'value'");
        // Assert – there is no accessor for the excluded property
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean hasValueAccessor = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertFalse(hasValueAccessor, "Accessors should not contain an entry for the excluded field 'value'");
    }

    @Test
    void testAddExcludedFieldsMultiple() {
        // Arrange – exclude two fields (one real, one non‑existent)
        Collection<String> excluded = listOf("value", "nonExistent");
        // Act
        WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(Example.class, excluded).build();
        // Assert – both entries are present in the excluded set
        assertTrue(opts.getExcludedFields(Example.class).containsAll(listOf("value", "nonExistent")), "Excluded fields should contain both 'value' and 'nonExistent'");
        // Assert – the legitimate field is still omitted from accessors
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean hasValueAccessor = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertFalse(hasValueAccessor, "Accessors should not contain an entry for the excluded field 'value'");
    }

    @Test
    void testAddExcludedFieldsEmptyCollectionHasNoEffect() {
        // Arrange – empty collection
        Collection<String> excluded = List.of();
        // Act
        WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(Example.class, excluded).build();
        // Assert – the excluded set for the class is empty (or null)
        assertTrue(opts.getExcludedFields(Example.class).isEmpty(), "Excluded fields should be empty when adding an empty collection");
        // Assert – the accessor for 'value' is still present (method accessor by default)
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean hasValueAccessor = accessors.stream().anyMatch(a -> "value".equals(a.getActualFieldName()));
        assertTrue(hasValueAccessor, "Accessors should still contain 'value' when no fields are excluded");
    }

    @Test
    void addExcludedFields_newEntry_createsSetAndAddsElements() {
        // Group: addExcludedFields - normal behavior (new entry)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fields = listOf("fieldA", "fieldB");
        // Verify that the method returns the same builder instance
        WriteOptionsBuilder returned = builder.addExcludedFields(String.class, fields);
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(String.class);
        assertEquals(2, excluded.size(), "Exactly two fields should be stored");
        assertTrue(excluded.containsAll(listOf("fieldA", "fieldB")), "Stored set must contain both 'fieldA' and 'fieldB'");
    }

    @Test
    void addExcludedFields_mergeWithExistingEntry_preservesPreviousValues() {
        // Group: addExcludedFields - merge with existing entry
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // pre‑populate with a single field
        builder.addExcludedFields(Integer.class, listOf("fieldA"));
        // merge additional fields
        builder.addExcludedFields(Integer.class, listOf("fieldX", "fieldY"));
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Integer.class);
        assertEquals(3, excluded.size(), "Set should contain the original plus the newly added fields");
        assertTrue(excluded.containsAll(listOf("fieldA", "fieldX", "fieldY")), "All expected field names must be present");
    }

    @Test
    void addExcludedFields_emptyCollectionCreatesEmptySet() {
        // Group: addExcludedFields - empty collection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Date.class, List.of());
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Date.class);
        assertNotNull(excluded, "The set for the class should be non‑null");
        assertTrue(excluded.isEmpty(), "The set should be empty when an empty collection is added");
    }

    @Test
    void addExcludedFields_nullClass_throwsNullPointerException() {
        // Group: addExcludedFields - null class throws NPE
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null, listOf("anyField")), "Passing a null class should result in NullPointerException");
    }

    @Test
    void addExcludedFields_nullCollection_throwsNullPointerException() {
        // Group: addExcludedFields - null collection throws NPE
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(Boolean.class, null), "Passing a null collection should result in NullPointerException");
    }

    @Test
    void addExcludedFields_duplicateFieldNames_areDeduplicated() {
        // Group: addExcludedFields - duplicate field names are deduplicated
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Long.class, listOf("dup", "dup", "unique"));
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Long.class);
        assertEquals(2, excluded.size(), "Duplicate entries should be collapsed by the Set");
        assertTrue(excluded.containsAll(listOf("dup", "unique")), "Set must contain the unique field names only");
    }

    @Test
    void addExcludedFields_collectionContainsNullElement_allowsNull() {
        // Group: addExcludedFields - collection contains null element
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Short.class, listOf("valid", null));
        WriteOptions opts = builder.build();
        Set<String> excluded = opts.getExcludedFields(Short.class);
        assertEquals(2, excluded.size(), "Set should contain both the valid name and the null entry");
        assertTrue(excluded.contains("valid"), "Valid field name must be present");
        assertTrue(excluded.contains(null), "Null element must be present in the set");
    }

    @Test
    void addExcludedFields_collectionWithNonStringElement_throwsClassCastException() {
        // Group: addExcludedFields - collection with non‑String element throws ClassCastException
        // Build a raw collection that mixes a String and an Integer.
        List raw = new ArrayList();
        raw.add("validField");
        // non‑String element
        raw.add(123);
        @SuppressWarnings("unchecked")
        Collection<String> // unchecked cast to satisfy the method signature
        mixed = raw;
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(ClassCastException.class, () -> builder.addExcludedFields(Object.class, mixed), "A non‑String element in the collection should cause a ClassCastException");
    }
}
