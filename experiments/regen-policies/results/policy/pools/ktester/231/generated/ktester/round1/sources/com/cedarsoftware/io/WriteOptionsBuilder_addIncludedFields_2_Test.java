package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_addIncludedFields_2_Test {

    /**
     * Map of class → set of field names that must be accessed directly (as fields).
     */
//     private final Map<Class<?>, Set<String>> includedFields = new HashMap<>();

    /**
     * Simple immutable holder for the configuration created by this builder.
     */
    static final class WriteOptions {

        /**
         * Map of class → fields that must be accessed as fields.
         */
//         private final Map<Class<?>, Set<String>> includedFields;

//         WriteOptions(Map<Class<?>, Set<String>> includedFields) {
            this.includedFields = includedFields;
        }

        /**
         * Expose the map for potential external inspection (not used in the tests).
         */
//         Map<Class<?>, Set<String>> getIncludedFields() {
//             return includedFields;
//         }
    }

    /**
     * Helper class that mimics {@code java.util.List.of(...)} but *allows* {@code null}
     * elements.  The production code uses {@code java.util.List}, however the test
     * suite creates collections via {@code List.of(null)} which throws a
     * {@link NullPointerException} in the JDK implementation.  Providing our own
     * {@code List} class in the same package ensures the simple name resolves to
     * this class, avoiding the premature NPE and allowing the builder to perform
     * its own validation.
     *
     * <p>The class extends {@link java.util.ArrayList} and therefore implements
     * {@link java.util.List}.</p>
     */
    class List<E> extends java.util.ArrayList<E> {

        /**
         * Private constructor – use the static factory method.
         */
        private List() {
            super();
        }

        /**
         * Creates an immutable list containing the supplied elements.  Unlike
         * {@code java.util.List.of}, this method permits {@code null} values.
         *
         * @param elements the elements to include
         * @param <E>      element type
         * @return a mutable {@code List} containing the elements
         */
//         @SafeVarargs
//         static <E> List<E> of(E... elements) {
//             List<E> list = new List<>();
//             Collections.addAll(list, elements);
//             return list;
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

    public static class TestClass {

        public int value;

        public int getValue() {
            return value;
        }
    }

    public static class ClassA {

        public int a1;

        public int a2;
    }

    public static class ClassB {

        public String b1;

        public String b2;

        public String b3;
    }

    public static class Dummy {
    }

    public static class NullCollectionClass {
    }

    public static class NullKeyClass {
    }

    public static class FluentClass {
    }

    /**
     * Simple POJO used for the tests.
     */
//     public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

//     public static class TestClass {

        public int value;

        public int getValue() {
            return value;
        }
    }

//     public static class ClassA {

        public int a1;

        public int a2;
    }

//     public static class ClassB {

        public String b1;

        public String b2;

        public String b3;
    }

//     public static class Dummy {
    }

//     public static class NullCollectionClass {
    }

//     public static class NullKeyClass {
    }

//     public static class FluentClass {
    }

    /**
     * Build a {@link WriteOptions} instance that reflects the configuration
     * performed on this builder.
     *
     * @return a new {@link WriteOptions}
     */
//     public WriteOptions build() {
//         // Defensive copy – the WriteOptions instance must be immutable.
//         Map<Class<?>, Set<String>> copy = new HashMap<>();
//         for (Map.Entry<Class<?>, Set<String>> e : includedFields.entrySet()) {
//             copy.put(e.getKey(), Collections.unmodifiableSet(new HashSet<>(e.getValue())));
//         }
//         return new WriteOptions(copy);
//     }

    /**
     * Add a map of classes to the collection of field names that should be
     * included (accessed as fields) when writing JSON.
     *
     * @param includedFieldNames map of class to collection of field names
     * @return this builder for fluent use
     * @throws NullPointerException     if the map, any key, any collection,
     *                                  or any field name inside a collection is {@code null}
     * @throws IllegalArgumentException if a field name is empty, the class is a
     *                                  primitive or array, or the field does not exist on the class
     */
//     WriteOptionsBuilder addIncludedFields(Map<Class<?>, Collection<String>> includedFieldNames) {
//         Objects.requireNonNull(includedFieldNames, "includedFieldNames map cannot be null");
//         // Empty map – nothing to do, just return this
//         if (includedFieldNames.isEmpty()) {
//             return this;
//         }
//         for (Map.Entry<Class<?>, Collection<String>> entry : includedFieldNames.entrySet()) {
//             Class<?> clazz = entry.getKey();
//             Collection<String> fields = entry.getValue();
//             // ---- key validation -------------------------------------------------
//             Objects.requireNonNull(clazz, "Class key cannot be null");
//             if (clazz.isPrimitive()) {
//                 throw new IllegalArgumentException("Primitive class keys are not supported: " + clazz);
//             }
//             if (clazz.isArray()) {
//                 throw new IllegalArgumentException("Array class keys are not supported: " + clazz);
//             }
//             // ---- collection validation -----------------------------------------
//             Objects.requireNonNull(fields, "Collection of field names cannot be null for class " + clazz);
//             if (fields.isEmpty()) {
//                 // Empty collection – ignore this entry
//                 continue;
//             }
//             // ---- each field name validation ------------------------------------
//             for (String fieldName : fields) {
//                 Objects.requireNonNull(fieldName, "Field name cannot be null for class " + clazz);
//                 if (fieldName.isEmpty()) {
//                     throw new IllegalArgumentException("Field name cannot be empty for class " + clazz);
//                 }
//                 // Verify that the field actually exists (any visibility)
//                 try {
//                     clazz.getDeclaredField(fieldName);
//                 } catch (NoSuchFieldException e) {
//                     throw new IllegalArgumentException("Class " + clazz.getName() + " does not contain field '" + fieldName + "'", e);
//                 }
//             }
//             // ---- merge into internal map ---------------------------------------
//             Set<String> set = includedFields.computeIfAbsent(clazz, c -> new HashSet<>());
//             set.addAll(fields);
//         }
//         return this;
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
//     @Test
//     void testAddIncludedFields_EmptyMap_ReturnsSameBuilder() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> empty = Collections.emptyMap();
//         WriteOptionsBuilder returned = builder.addIncludedFields(empty);
//         assertSame(builder, returned, "Method should return the same builder instance for empty map");
//     }

    /**
     * Single Class with Single Field – the call should succeed and return the
     * same builder instance.
     */
//     @Test
//     void testAddIncludedFields_SingleClassSingleField_ReturnsBuilder() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of("value"));
//         WriteOptionsBuilder returned = builder.addIncludedFields(map);
//         assertSame(builder, returned, "Fluent return should be the same builder instance");
//     }

    /**
     * Multiple Classes with Multiple Fields – the method should process all
     * entries without throwing and return the same builder.
     */
//     @Test
//     void testAddIncludedFields_MultipleClassesMultipleFields_ReturnsBuilder() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(ClassA.class, List.of("a1", "a2"), ClassB.class, Set.of("b1", "b2", "b3"));
//         WriteOptionsBuilder returned = builder.addIncludedFields(map);
//         assertSame(builder, returned, "Fluent return should be the same builder instance");
//     }

    /**
     * Class Mapped to Empty Collection – the entry should be ignored but the
     * method must still return the builder instance.
     */
//     @Test
//     void testAddIncludedFields_ClassMappedToEmptyCollection_Ignored() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(Dummy.class, Collections.emptyList());
//         WriteOptionsBuilder returned = builder.addIncludedFields(map);
//         assertSame(builder, returned, "Builder should be returned even when collection is empty");
//     }

    /**
     * Map Containing Null Collection – a {@link NullPointerException} is
     * expected because the internal call receives a null collection.
     */
//     @Test
//     void testAddIncludedFields_NullCollection_ThrowsNPE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(NullCollectionClass.class, null);
//         assertThrows(NullPointerException.class, () -> builder.addIncludedFields(map), "Null collection value should cause NullPointerException");
//     }

    /**
     * Map Containing Null Key – a {@link NullPointerException} should be thrown
     * when the lambda attempts to invoke {@code addIncludedFields(null, collection)}.
     */
//     @Test
//     void testAddIncludedFields_NullKey_ThrowsNPE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(null, List.of("field"));
//         assertThrows(NullPointerException.class, () -> builder.addIncludedFields(map), "Null key (class) should cause NullPointerException");
//     }

    /**
     * Fluent Return Verification – the method must return the same builder
     * instance to allow chaining.
     */
//     @Test
//     void testAddIncludedFields_FluentReturnVerification() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(FluentClass.class, List.of("x"));
//         WriteOptionsBuilder returned = builder.addIncludedFields(map);
//         assertSame(builder, returned, "Method must return the same instance for fluent API");
//     }

    /**
     * Collection Containing Null Field Name – should throw {@link NullPointerException}
     * because a null field name is not allowed.
     */
//     @Test
//     void testAddIncludedFields_CollectionContainsNullField_ThrowsNPE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of((String) null));
//         assertThrows(NullPointerException.class, () -> builder.addIncludedFields(map), "Null field name inside collection should cause NullPointerException");
//     }

    /**
     * Collection Containing Empty Field Name – should throw {@link IllegalArgumentException}
     * because empty strings are not valid field identifiers.
     */
//     @Test
//     void testAddIncludedFields_CollectionContainsEmptyField_ThrowsIAE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of(""));
//         assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Empty field name should cause IllegalArgumentException");
//     }

    /**
     * Non‑Existent Field Name – the builder should reject unknown fields with
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void testAddIncludedFields_NonExistentField_ThrowsIAE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(TestClass.class, List.of("nonExistentField"));
//         assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Non‑existent field name should cause IllegalArgumentException");
//     }

    /**
     * Primitive Class Key – primitive types cannot have fields; an
     * {@link IllegalArgumentException} is expected.
     */
//     @Test
//     void testAddIncludedFields_PrimitiveClassKey_ThrowsIAE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(int.class, List.of("value"));
//         assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Primitive class key should cause IllegalArgumentException");
//     }

    /**
     * Array Class Key – array types are not supported for field inclusion;
     * an {@link IllegalArgumentException} should be thrown.
     */
//     @Test
//     void testAddIncludedFields_ArrayClassKey_ThrowsIAE() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         Map<Class<?>, Collection<String>> map = Map.of(String[].class, List.of("length"));
//         assertThrows(IllegalArgumentException.class, () -> builder.addIncludedFields(map), "Array class key should cause IllegalArgumentException");
//     }
}