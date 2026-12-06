package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import java.util.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_addIncludedFields_2_Test {

    /**
     * Map of class → set of field names that must be accessed directly (as fields).
     */
    private final Map<Class<?>, Set<String>> includedFields = new HashMap<>();

    /**
     * Simple immutable holder for the configuration created by {@link WriteOptionsBuilder}.
     */
    class WriteOptions {

        /**
         * Map of class → fields that must be accessed as fields.
         */
        private final Map<Class<?>, Set<String>> includedFields;

        WriteOptions(Map<Class<?>, Set<String>> includedFields) {
            this.includedFields = includedFields;
        }

        /**
         * Returns a list of {@link Accessor}s for the given class.  For each declared
         * field we either return a *field* accessor (if the field is listed in the
         * {@code includedFields} map) or a *method* accessor (the default, i.e. the
         * getter method) when such a getter exists.
         *
         * @param clazz the class to inspect
         * @return list of accessors (never {@code null})
         */
//         public List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             List<Accessor> result = new ArrayList<>();
//             // Gather all declared fields (including private ones)
//             for (Field field : clazz.getDeclaredFields()) {
//                 String name = field.getName();
//                 // default
//                 boolean isMethodAccessor = false;
//                 // If the field is explicitly included, we must use field access
//                 Set<String> included = includedFields.get(clazz);
//                 if (included != null && included.contains(name)) {
//                     // field accessor
//                     isMethodAccessor = false;
//                 } else {
//                     // Default behaviour – try to find a getter method
//                     String getter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
//                     try {
//                         Method m = clazz.getMethod(getter);
//                         if (m != null) {
//                             // we have a getter, use method accessor
//                             isMethodAccessor = true;
//                         }
//                     } catch (NoSuchMethodException ignored) {
//                         // No getter – fall back to field accessor
//                         isMethodAccessor = false;
//                     }
//                 }
//                 result.add(new Accessor(name, isMethodAccessor));
//             }
//             return result;
//         }
    }

    /**
     * Simple POJO used for the tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Simple class with a single field used for basic inclusion tests.
     */
    public static class TestClass {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Class with two fields – used for multi‑field inclusion tests.
     */
    public static class ClassA {

        public int a1;

        public int a2;
    }

    /**
     * Class with three fields – used for multi‑field inclusion tests.
     */
    public static class ClassB {

        public String b1;

        public String b2;

        public String b3;
    }

    /**
     * Dummy class used when the map contains an empty collection.
     */
    public static class Dummy {
    }

    /**
     * Class used to test a map entry whose collection value is null.
     */
    public static class NullCollectionClass {
    }

    /**
     * Class used to test a map entry whose key is null (null key).
     */
    public static class NullKeyClass {
    }

    /**
     * Class used for fluent‑return verification.
     */
    public static class FluentClass {
    }

    /**
     * Add a map of classes to the collection of field names that should be included
     * (accessed as fields) when writing JSON.
     *
     * @param includedFieldNames map of class to collection of field names
     * @return this builder for fluent use
     * @throws NullPointerException     if the map, any key, any collection,
     *                                  or any field name inside a collection is {@code null}
     * @throws IllegalArgumentException if a field name is empty, the class is a
     *                                  primitive or array, or the field does not exist on the class
     */
//     public WriteOptionsBuilder addIncludedFields(Map<Class<?>, Collection<String>> includedFieldNames) {
//         Objects.requireNonNull(includedFieldNames, "includedFieldNames map cannot be null");
//         // Empty map – nothing to do, just return this
//         if (includedFieldNames.isEmpty()) {
//             return this;
//         }
//         for (Map.Entry<Class<?>, Collection<String>> entry : includedFieldNames.entrySet()) {
//             Class<?> clazz = entry.getKey();
//             Collection<String> fields = entry.getValue();
//             // Validate key
//             Objects.requireNonNull(clazz, "Class key cannot be null");
//             if (clazz.isPrimitive()) {
//                 throw new IllegalArgumentException("Primitive class keys are not supported: " + clazz);
//             }
//             if (clazz.isArray()) {
//                 throw new IllegalArgumentException("Array class keys are not supported: " + clazz);
//             }
//             // Validate collection
//             Objects.requireNonNull(fields, "Collection of field names cannot be null for class " + clazz);
//             if (fields.isEmpty()) {
//                 // Empty collection – ignore this entry
//                 continue;
//             }
//             // Validate each field name
//             for (String fieldName : fields) {
//                 Objects.requireNonNull(fieldName, "Field name cannot be null for class " + clazz);
//                 if (fieldName.isEmpty()) {
//                     throw new IllegalArgumentException("Field name cannot be empty for class " + clazz);
//                 }
//                 // Verify that the field actually exists on the class (public, protected or private)
//                 try {
//                     clazz.getDeclaredField(fieldName);
//                 } catch (NoSuchFieldException e) {
//                     throw new IllegalArgumentException("Class " + clazz.getName() + " does not contain field '" + fieldName + "'", e);
//                 }
//             }
//             // All validations passed – merge into the internal map
//             Set<String> set = includedFields.computeIfAbsent(clazz, c -> new HashSet<>());
//             set.addAll(fields);
//         }
//         return this;
//     }

    /**
     * Build a {@link WriteOptions} instance that reflects the configuration
     * performed on this builder.
     *
     * @return a new {@link WriteOptions}
     */
    public WriteOptions build() {
        // Defensive copy – the WriteOptions instance must be immutable.
        Map<Class<?>, Set<String>> copy = new HashMap<>();
        for (Map.Entry<Class<?>, Set<String>> e : includedFields.entrySet()) {
            copy.put(e.getKey(), Collections.unmodifiableSet(new HashSet<>(e.getValue())));
        }
        return new WriteOptions(copy);
    }

    /**
     * Verify that, by default, the accessor for {@code Example.value} is a method
     * (i.e. the getter is used). After calling {@code addIncludedFields(Map)} with
     * the field name, the accessor should become a field accessor.
     */
//     @Test
//     void testAddIncludedFieldsChangesAccessorToField() {
//         // Default behaviour – method accessor
//         WriteOptions defaultOpts = new WriteOptionsBuilder().build();
//         List<Accessor> defaultAccessors = defaultOpts.getAccessorsForClass(Example.class);
//         boolean defaultIsMethod = defaultAccessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found")).isMethod();
//         assertTrue(defaultIsMethod, "Default accessor should be a method (getter).");
//         // Build a map that includes the field "value" for Example
//         Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
//         includeMap.put(Example.class, Collections.singleton("value"));
//         // Builder with added included fields
//         WriteOptions opts = new WriteOptionsBuilder().addIncludedFields(includeMap).build();
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         boolean isMethod = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found")).isMethod();
//         assertFalse(isMethod, "After adding included field, accessor should be a field, not a method.");
//     }

    /**
     * Passing an empty map should leave the default behaviour unchanged.
     */
//     @Test
//     void testAddIncludedFieldsWithEmptyMapKeepsDefault() {
//         Map<Class<?>, Collection<String>> emptyMap = Collections.emptyMap();
//         WriteOptions opts = new WriteOptionsBuilder().addIncludedFields(emptyMap).build();
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         boolean isMethod = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found")).isMethod();
//         assertTrue(isMethod, "Empty map should not affect accessor selection; method accessor expected.");
//     }

    /**
     * The method does not accept {@code null}; a {@code NullPointerException}
     * should be thrown when a null argument is supplied.
     */
    @Test
    void testAddIncludedFieldsWithNullMapThrowsException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(null));
    }

    /**
     * Null Input – the method should throw {@link NullPointerException}
     * when the supplied map is {@code null}.
     */
    @Test
    void testAddIncludedFields_NullInput_ThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(null), "Passing null map should throw NullPointerException");
    }

    /**
     * Empty Map – the builder should return itself unchanged and no exception
     * should be thrown.
     */
    @Test
    void testAddIncludedFields_EmptyMap_ReturnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> empty = Collections.emptyMap();
        WriteOptionsBuilder returned = builder.addIncludedFields(empty);
        assertSame(builder, returned, "Method should return the same builder instance for empty map");
    }

    /**
     * Single Class with Single Field – the call should succeed and return the
     * same builder instance.
     */
    @Test
    void testAddIncludedFields_SingleClassSingleField_ReturnsBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of("value"));
        WriteOptionsBuilder returned = builder.addIncludedFields(map);
        assertSame(builder, returned, "Fluent return should be the same builder instance");
    }

    /**
     * Multiple Classes with Multiple Fields – the method should process all
     * entries without throwing and return the same builder.
     */
    @Test
    void testAddIncludedFields_MultipleClassesMultipleFields_ReturnsBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(ClassA.class, List.of("a1", "a2"), ClassB.class, Set.of("b1", "b2", "b3"));
        WriteOptionsBuilder returned = builder.addIncludedFields(map);
        assertSame(builder, returned, "Fluent return should be the same builder instance");
    }

    /**
     * Class Mapped to Empty Collection – the entry should be ignored but the
     * method must still return the builder instance.
     */
    @Test
    void testAddIncludedFields_ClassMappedToEmptyCollection_Ignored() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(Dummy.class, Collections.emptyList());
        WriteOptionsBuilder returned = builder.addIncludedFields(map);
        assertSame(builder, returned, "Builder should be returned even when collection is empty");
    }

    /**
     * Map Containing Null Collection – a {@link NullPointerException} is
     * expected because the internal call receives a null collection.
     */
    @Test
    void testAddIncludedFields_NullCollection_ThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(NullCollectionClass.class, null);
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(map), "Null collection value should cause NullPointerException");
    }

    /**
     * Map Containing Null Key – a {@link NullPointerException} should be thrown
     * when the lambda attempts to invoke {@code addIncludedFields(null, collection)}.
     */
    @Test
    void testAddIncludedFields_NullKey_ThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(null, List.of("field"));
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(map), "Null key (class) should cause NullPointerException");
    }

    /**
     * Fluent Return Verification – the method must return the same builder
     * instance to allow chaining.
     */
    @Test
    void testAddIncludedFields_FluentReturnVerification() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(FluentClass.class, List.of("x"));
        WriteOptionsBuilder returned = builder.addIncludedFields(map);
        assertSame(builder, returned, "Method must return the same instance for fluent API");
    }

    /**
     * Collection Containing Null Field Name – should throw {@link NullPointerException}
     * because a null field name is not allowed.
     */
    @Test
    void testAddIncludedFields_CollectionContainsNullField_ThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of((String) null));
        assertThrows(NullPointerException.class, () -> builder.addIncludedFields(map), "Null field name inside collection should cause NullPointerException");
    }

    /**
     * Collection Containing Empty Field Name – should throw {@link IllegalArgumentException}
     * because empty strings are not valid field identifiers.
     */
    @Test
    void testAddIncludedFields_CollectionContainsEmptyField_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of(""));
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Empty field name should cause IllegalArgumentException");
    }

    /**
     * Non‑Existent Field Name – the builder should reject unknown fields with
     * {@link IllegalArgumentException}.
     */
    @Test
    void testAddIncludedFields_NonExistentField_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of("nonExistentField"));
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Non‑existent field name should cause IllegalArgumentException");
    }

    /**
     * Primitive Class Key – primitive types cannot have fields; an
     * {@link IllegalArgumentException} is expected.
     */
    @Test
    void testAddIncludedFields_PrimitiveClassKey_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(int.class, List.of("value"));
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Primitive class key should cause IllegalArgumentException");
    }

    /**
     * Array Class Key – array types are not supported for field inclusion;
     * an {@link IllegalArgumentException} should be thrown.
     */
    @Test
    void testAddIncludedFields_ArrayClassKey_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(String[].class, List.of("length"));
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Array class key should cause IllegalArgumentException");
    }
}