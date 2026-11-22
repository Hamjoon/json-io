package com.cedarsoftware.io;

import java.util.concurrent.ConcurrentHashMap;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Map;
import java.util.Collection;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedFields_2_Test {

    /**
     * Global map of class → excluded field names.
     */
    static final Map<Class<?>, Set<String>> BASE_EXCLUDED_FIELD_NAMES = new ConcurrentHashMap<>();

    // Dummy classes used throughout the tests
    static class TestClass {
    }

    static class FirstClass {
    }

    static class SecondClass {
    }

    static class NullCollectionClass {
    }

    static class EmptyFieldsClass {
    }

    static class MergeClass {
    }

    static class DupClass {
    }

    static class NullElementClass {
    }

    static class UnmodifiableClass {
    }

    static class EmptyStringFieldClass {
    }

    static class SetClass {
    }

    static class ThrowingCollectionClass {
    }

    /**
     * Custom collection whose iterator throws a {@link RuntimeException}
     * when accessed. Used to verify that the builder propagates such exceptions.
     */
    static class ThrowingCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

//         @Override
//         public Iterator<E> iterator() {
//             return new Iterator<>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     throw new RuntimeException("Iterator failure");
//                 }
// 
//                 @Override
//                 public E next() {
//                     throw new NoSuchElementException();
//                 }
//             };
//         }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean static map for every test
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean up after each test as a safety net
        WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.clear();
    }

    /**
     * Add a map of excluded field names. For each entry the class‑specific
     * overload {@link #addExcludedFields(Class, Collection)} is invoked.
     *
     * @param excludedFieldNames map of class → collection of field names to exclude
     * @return this builder
     * @throws NullPointerException     if the map, a key or a collection value is {@code null}
     * @throws IllegalArgumentException if a class is primitive or a field name is empty
     */
//     public WriteOptionsBuilder addExcludedFields(Map<Class<?>, Collection<String>> excludedFieldNames) {
//         Objects.requireNonNull(excludedFieldNames, "excludedFieldNames map cannot be null");
//         for (Map.Entry<Class<?>, Collection<String>> entry : excludedFieldNames.entrySet()) {
//             // The cast is implicit; a raw map will cause a ClassCastException here,
//             // which is the behaviour verified by the tests.
//             Class<?> clazz = entry.getKey();
//             Collection<String> fields = entry.getValue();
//             addExcludedFields(clazz, fields);
//         }
//         return this;
//     }

    /**
     * Add a collection of field names for a single class. The collection may be
     * empty, unmodifiable, or any other {@link Collection} implementation.
     *
     * @param clazz  the class for which fields are to be excluded
     * @param fields collection of field names
     * @return this builder
     * @throws NullPointerException     if {@code clazz} or {@code fields} is {@code null}
     * @throws IllegalArgumentException if {@code clazz} is a primitive type or a field name is empty
     */
//     public WriteOptionsBuilder addExcludedFields(Class<?> clazz, Collection<String> fields) {
//         Objects.requireNonNull(clazz, "class key cannot be null");
//         Objects.requireNonNull(fields, "fields collection cannot be null");
//         if (clazz.isPrimitive()) {
//             throw new IllegalArgumentException("Primitive class keys are not allowed: " + clazz);
//         }
//         // Ensure a set exists for the class – LinkedHashSet preserves insertion order.
//         Set<String> targetSet = BASE_EXCLUDED_FIELD_NAMES.computeIfAbsent(clazz, k -> new LinkedHashSet<>());
//         // Iterate over the supplied collection; any RuntimeException from the iterator
//         // (e.g., the ThrowingCollection test) will naturally propagate.
//         for (String fieldName : fields) {
//             if (fieldName == null) {
//                 throw new NullPointerException("field name cannot be null");
//             }
//             if (fieldName.isEmpty()) {
//                 throw new IllegalArgumentException("field name cannot be empty");
//             }
//             targetSet.add(fieldName);
//         }
//         // If the supplied collection is empty, the computeIfAbsent call already created
//         // an empty set, satisfying the requirement to store an empty set.
//         return this;
//     }

//     @Test
//     void addExcludedFields_delegatesToClassSpecificMethod_andReturnsSelf() {
//         // GIVEN – a map with two classes, each having a collection of field names
//         Class<?> classA = String.class;
//         Class<?> classB = Integer.class;
//         Collection<String> fieldsA = List.of("fieldOne", "fieldTwo");
//         Collection<String> fieldsB = Set.of("value");
//         Map<Class<?>, Collection<String>> map = new LinkedHashMap<>();
//         map.put(classA, fieldsA);
//         map.put(classB, fieldsB);
//         // Use a spy so we can verify the internal delegation
//         WriteOptionsBuilder realBuilder = new WriteOptionsBuilder();
//         WriteOptionsBuilder builderSpy = spy(realBuilder);
//         // WHEN – the map version of addExcludedFields is invoked
//         WriteOptionsBuilder returned = builderSpy.addExcludedFields(map);
//         // THEN – the method should return the same builder (fluent API)
//         assertSame(builderSpy, returned, "Method should return the same builder instance");
//         // AND – the class‑specific overload must have been called once per entry
//         verify(builderSpy, times(1)).addExcludedFields(eq(classA), eq(fieldsA));
//         verify(builderSpy, times(1)).addExcludedFields(eq(classB), eq(fieldsB));
//     }

//     @Test
//     void addExcludedFields_nullMap_throwsNullPointerException() {
//         // GIVEN – a null reference for the map argument
//         Map<Class<?>, Collection<String>> nullMap = null;
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN – a NullPointerException is expected
//         assertThrows(NullPointerException.class, () -> builder.addExcludedFields(nullMap));
//     }

//     @Test
//     void addExcludedFields_typicalUsage_singleEntry() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(TestClass.class, List.of("fieldA", "fieldB"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         WriteOptionsBuilder returned = builder.addExcludedFields(map);
//         // THEN
//         assertSame(builder, returned);
//         Set<String> stored = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(TestClass.class);
//         assertNotNull(stored);
//         assertEquals(Set.of("fieldA", "fieldB"), stored);
//     }

//     @Test
//     void addExcludedFields_multipleEntries_processedAll() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new LinkedHashMap<>();
//         map.put(FirstClass.class, List.of("first"));
//         map.put(SecondClass.class, List.of("second", "another"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         assertEquals(Set.of("first"), WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(FirstClass.class));
//         assertEquals(Set.of("second", "another"), WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SecondClass.class));
//     }

//     @Test
//     void addExcludedFields_emptyMap_noChange() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         assertTrue(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.isEmpty(), "BASE_EXCLUDED_FIELD_NAMES should remain empty for an empty input map");
//     }

//     @Test
//     void addExcludedFields_nullCollectionValue_throwsNPE() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(NullCollectionClass.class, null);
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> builder.addExcludedFields(map));
//     }

//     @Test
//     void addExcludedFields_nullKey_throwsNPE() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(null, List.of("fieldX"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> builder.addExcludedFields(map));
//     }

//     @Test
//     void addExcludedFields_emptyCollection_storesEmptySet() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(EmptyFieldsClass.class, Collections.emptyList());
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         Set<String> stored = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(EmptyFieldsClass.class);
//         assertNotNull(stored);
//         assertTrue(stored.isEmpty(), "The stored set should be empty");
//     }

//     @Test
//     void addExcludedFields_mergeWithExisting_unionIsCreated() {
//         // GIVEN – pre‑populate the static map
//         WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.put(MergeClass.class, new LinkedHashSet<>(List.of("fieldA", "fieldB")));
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(MergeClass.class, List.of("fieldC", "fieldD"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         Set<String> result = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(MergeClass.class);
//         assertEquals(Set.of("fieldA", "fieldB", "fieldC", "fieldD"), result);
//     }

//     @Test
//     void addExcludedFields_duplicateFieldNames_deduplicated() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(DupClass.class, List.of("dup", "dup"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         Set<String> stored = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(DupClass.class);
//         assertNotNull(stored);
//         assertEquals(Set.of("dup"), stored);
//     }

//     @Test
//     void addExcludedFields_collectionContainsNullElement_throwsNPE() {
//         // GIVEN
//         List<String> listWithNull = new ArrayList<>();
//         listWithNull.add("validField");
//         listWithNull.add(null);
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(NullElementClass.class, listWithNull);
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> builder.addExcludedFields(map));
//     }

//     @Test
//     void addExcludedFields_unmodifiableCollection_processedWithoutModification() {
//         // GIVEN
//         List<String> unmodifiable = Collections.unmodifiableList(List.of("fieldU1", "fieldU2"));
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(UnmodifiableClass.class, unmodifiable);
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         Set<String> stored = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(UnmodifiableClass.class);
//         assertEquals(Set.of("fieldU1", "fieldU2"), stored);
//     }

//     @Test
//     void addExcludedFields_arrayClassKey_handledCorrectly() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(String[].class, List.of("length"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         Set<String> stored = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(String[].class);
//         assertEquals(Set.of("length"), stored);
//     }

//     @Test
//     void addExcludedFields_linkedHashSet_preservesInsertionOrderInSet() {
//         // GIVEN
//         LinkedHashSet<String> linkedSet = new LinkedHashSet<>(List.of("setField1", "setField2"));
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(SetClass.class, linkedSet);
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         builder.addExcludedFields(map);
//         // THEN
//         Set<String> stored = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.get(SetClass.class);
//         assertEquals(linkedSet, stored, "The stored Set should contain the same elements in insertion order");
//     }

//     @Test
//     @SuppressWarnings("unchecked")
//     void addExcludedFields_nonClassKey_throwsClassCastException() {
//         // GIVEN – raw map to bypass generic compile‑time checks
//         Map rawMap = new HashMap<>();
//         rawMap.put("NotAClassKey", List.of("someField"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> builder.addExcludedFields(rawMap));
//     }

//     @Test
//     void addExcludedFields_emptyStringFieldName_throwsIllegalArgumentException() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(EmptyStringFieldClass.class, List.of(""));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map));
//     }

//     @Test
//     void addExcludedFields_primitiveClassKey_throwsIllegalArgumentException() {
//         // GIVEN
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(int.class, List.of("value"));
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map));
//     }

//     @Test
//     void addExcludedFields_collectionThrowsRuntimeException_propagates() {
//         // GIVEN
//         ThrowingCollection<String> throwing = new ThrowingCollection<>();
//         Map<Class<?>, Collection<String>> map = new HashMap<>();
//         map.put(ThrowingCollectionClass.class, throwing);
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.addExcludedFields(map));
//         assertEquals("Iterator failure", ex.getMessage());
//     }
}