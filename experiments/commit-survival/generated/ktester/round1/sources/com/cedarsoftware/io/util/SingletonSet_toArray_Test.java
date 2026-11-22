package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

// class SingletonSet_toArray_Test implements Set<T> {

    private static SingletonSet<String> emptySet;

    private static SingletonSet<String> populatedSet;

    /**
     * Sentinel value used to indicate that the set has no element.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single element stored in the set, or {@link #UNINITIALIZED} if empty.
     */
//     private T element = (T) UNINITIALIZED;

//     @BeforeAll
    static void setupBeforeAll() {
        // A set created with the no‑arg constructor has an uninitialized element.
        emptySet = new SingletonSet<>();
        // A set created with a non‑null element should return that element in the array.
        populatedSet = new SingletonSet<>("test-value");
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Help the GC – not strictly necessary but keeps the pattern consistent.
        emptySet = null;
        populatedSet = null;
    }

    /**
     * Supplies the arguments for {@link #toArray_VariousScenarios(String, Supplier, Object[])}.
     */
//     private static Stream<Arguments> toArrayProvider() {
//         return Stream.of(Arguments.of("Empty set (no element ever added) should return an empty array", (Supplier<SingletonSet<String>>) SingletonSet::new, null), Arguments.of("Set with a non‑null element added should return a single‑element array containing that element", (Supplier<SingletonSet<String>>) () -> {
//             SingletonSet<String> s = new SingletonSet<>();
//             s.add("foo");
//             return s;
//         }, new Object[] { "foo" }), Arguments.of("Set with a null element added should return a single‑element array whose entry is null", (Supplier<SingletonSet<String>>) () -> {
//             SingletonSet<String> s = new SingletonSet<>();
//             s.add(null);
//             return s;
//         }, new Object[] { null }));
//     }

//     @Test
    void toArray_ShouldReturnEmptyArray_WhenSetIsUninitialized() {
        // given: emptySet created in @BeforeAll (no element added)
        // when
        Object[] result = emptySet.toArray();
        // then
//         assertNotNull(result, "Resulting array must not be null");
//         assertEquals(0, result.length, "Array should be empty when the set has no element");
    }

//     @Test
    void toArray_ShouldReturnSingleElementArray_WhenSetContainsAnElement() {
        // given: populatedSet created in @BeforeAll
        // when
        Object[] result = populatedSet.toArray();
        // then
//         assertNotNull(result, "Resulting array must not be null");
//         assertEquals(1, result.length, "Array should contain exactly one element");
//         assertEquals("test-value", result[0], "Array element must be the one stored in the set");
    }

    /**
     * Parameterized test for the three cases under the group {@code SingletonSet.toArray}.
     *
     * @param description human‑readable description of the scenario
     * @param setFactory  a supplier that creates a fresh {@link SingletonSet} configured for the case
     * @param expected    the expected array content (null means the array should be empty)
     */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("toArrayProvider")
//     void toArray_VariousScenarios(String description, Supplier<SingletonSet<String>> setFactory, Object[] expected) {
//         // given
//         SingletonSet<String> set = setFactory.get();
//         // when
//         Object[] result = set.toArray();
//         // then
//         assertNotNull(result, "Resulting array must not be null");
//         if (expected == null) {
//             assertEquals(0, result.length, description);
//         } else {
//             assertEquals(expected.length, result.length, description);
//             for (int i = 0; i < expected.length; i++) {
//                 assertEquals(expected[i], result[i], String.format("%s – element at index %d differs", description, i));
//             }
//         }
//     }

//     @Test
//     void toArray_ShouldReturnEmptyArray_AfterClearOnEmptySet() {
//         // given: a fresh empty set
//         SingletonSet<String> set = new SingletonSet<>();
//         assertEquals(0, set.size(), "Pre‑condition: set should be empty before clear");
//         // when: clear is invoked (no‑op for an already empty set)
//         set.clear();
//         // then
//         Object[] result = set.toArray();
//         assertNotNull(result, "Resulting array must not be null after clear");
//         assertEquals(0, result.length, "Array should be empty after clearing an empty set");
//     }

//     @Test
//     void toArray_ShouldReturnEmptyArray_AfterClearOnPopulatedSet() {
//         // given
//         SingletonSet<String> set = new SingletonSet<>("will-be-cleared");
//         assertEquals(1, set.size(), "Pre‑condition: set should contain one element before clear");
//         // when
//         set.clear();
//         // then
//         Object[] result = set.toArray();
//         assertNotNull(result, "Resulting array must not be null after clear");
//         assertEquals(0, result.length, "Array should be empty after clearing a populated set");
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(Object o) {
        return size() == 1 && Objects.equals(element, o);
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean hasNext = size() == 1;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasNext;
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext) {
//                     throw new NoSuchElementException();
//                 }
//                 hasNext = false;
//                 return element;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object[] toArray() {
        return size() == 0 ? new Object[0] : new Object[] { element };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        int sz = size();
        if (a.length < sz) {
            a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        }
        if (sz == 1) {
            a[0] = (E) element;
        }
        if (a.length > sz) {
            a[sz] = null;
        }
        return a;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(T e) {
//         if (size() == 0) {
//             element = e;
//             return true;
//         }
//         if (Objects.equals(element, e)) {
//             return false;
//         }
//         throw new IllegalStateException("SingletonSet can contain only one element");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean remove(Object o) {
//         if (size() == 1 && Objects.equals(element, o)) {
//             element = (T) UNINITIALIZED;
//             return true;
//         }
//         return false;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         boolean changed = false;
//         for (T e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        if (size() == 0) {
            return false;
        }
        if (c.contains(element)) {
            return false;
        }
        clear();
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

    /**
     * Clears the set, making it empty again.
     *
     * <p>The original implementation threw {@link UnsupportedOperationException},
     * which prevented callers from resetting a {@code SingletonSet}.  The method
     * now simply resets the internal element to the sentinel value.</p>
     */
//     @Override
//     public void clear() {
//         element = (T) UNINITIALIZED;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        if (size() != other.size())
            return false;
        return size() == 0 || other.contains(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return size() == 0 ? 0 : (element == null ? 0 : element.hashCode());
    }
}