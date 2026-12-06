package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedField_Test {

    /**
     * Simple POJO used in a few tests.
     */
    public static class SampleClass {

        public String fieldA;

        public String fieldB;

        public String sharedField;
    }

    /**
     * Another POJO to verify class‑isolation of the included‑field map.
     */
    public static class OtherClass {

        public String sharedField;
    }

    /* --------------------------------------------------------------------- */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Verify that a field added via {@code addIncludedField} is stored in the
     * resulting {@link WriteOptions} and can be retrieved with {@code getIncludedFields}.
     */
    @Test
    void shouldStoreAddedIncludedField() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value");
        WriteOptions opts = builder.build();
        Set<String> included = opts.getIncludedFields(Example.class);
        assertNotNull(included, "Included fields set must not be null");
        assertTrue(included.contains("value"), "The field 'value' should be present in the included set");
    }

    /**
     * The method validates the field name argument with {@code Convention.throwIfNull},
     * which results in an {@link IllegalArgumentException} when the name is {@code null}.
     */
    @Test
    void shouldThrowWhenFieldNameIsNull() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedField(Example.class, null), "addIncludedField should reject a null field name");
    }

    /**
     * Passing a {@code null} class as the first argument eventually reaches
     * {@link java.util.concurrent.ConcurrentHashMap#computeIfAbsent(Object, java.util.function.Function)},
     * which does not allow {@code null} keys and therefore throws a {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenClassIsNull() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addIncludedField(null, "value"), "addIncludedField should reject a null class argument");
    }

    /**
     * Normal addition – the builder should return itself (fluent API) and
     * the internal map must contain the new entry.
     */
    @Test
    void addIncludedField_normalAddition() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addIncludedField(SampleClass.class, "fieldA");
        assertSame(builder, returned, "Method must return the same builder instance");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(SampleClass.class);
        assertNotNull(set, "Included set must be created");
        assertEquals(Set.of("fieldA"), set, "Map should contain exactly the added field");
    }

    /**
     * Adding the same field name twice must not create duplicate entries
     * because the underlying collection is a {@link Set}.
     */
    @Test
    void addIncludedField_duplicateFieldName() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SampleClass.class, "fieldA").addIncludedField(SampleClass.class, // duplicate
        "fieldA");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(SampleClass.class);
        assertNotNull(set);
        assertEquals(1, set.size(), "Duplicate field names must not increase set size");
        assertTrue(set.contains("fieldA"));
    }

    /**
     * Adding multiple distinct fields for the same class should augment the set.
     */
    @Test
    void addIncludedField_multipleDistinctFieldsSameClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SampleClass.class, "fieldA").addIncludedField(SampleClass.class, "fieldB");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(SampleClass.class);
        assertNotNull(set);
        assertEquals(Set.of("fieldA", "fieldB"), set);
    }

    /**
     * The same field name may be used for different classes; each class gets its own set.
     */
    @Test
    void addIncludedField_sameFieldNameDifferentClasses() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SampleClass.class, "sharedField").addIncludedField(OtherClass.class, "sharedField");
        WriteOptions opts = builder.build();
        Set<String> sampleSet = opts.getIncludedFields(SampleClass.class);
        Set<String> otherSet = opts.getIncludedFields(OtherClass.class);
        assertNotNull(sampleSet);
        assertNotNull(otherSet);
        assertEquals(Set.of("sharedField"), sampleSet);
        assertEquals(Set.of("sharedField"), otherSet);
    }

    /**
     * Empty string is a legal field name (method only checks for null).
     */
    @Test
    void addIncludedField_emptyStringFieldName() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SampleClass.class, "");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(SampleClass.class);
        assertNotNull(set);
        assertTrue(set.contains(""), "Empty string should be stored as a field name");
    }

    /**
     * Whitespace‑only field names are allowed and should be stored unchanged.
     */
    @Test
    void addIncludedField_whitespaceFieldName() {
        String ws = "   ";
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SampleClass.class, ws);
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(SampleClass.class);
        assertNotNull(set);
        assertTrue(set.contains(ws), "Whitespace string should be stored as a field name");
    }

    /**
     * Primitive class objects (e.g., {@code int.class}) can be used as map keys.
     */
    @Test
    void addIncludedField_primitiveClassAsKey() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(int.class, "value");
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(int.class);
        assertNotNull(set);
        assertEquals(Set.of("value"), set);
    }

    /**
     * Field names containing special characters are stored verbatim.
     */
    @Test
    void addIncludedField_specialCharactersInFieldName() {
        String special = "$$_field-1";
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SampleClass.class, special);
        WriteOptions opts = builder.build();
        Set<String> set = opts.getIncludedFields(SampleClass.class);
        assertNotNull(set);
        assertTrue(set.contains(special), "Special‑character field name should be stored unchanged");
    }
}