package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonSet_clear_Test implements Set<T> {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> nonEmptySet;

    /**
     * The sole element, or {@code null} if the set is empty.
     */
//     private final T element;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a set without an element and a set with a single element.
        emptySet = new SingletonSet<>();
        nonEmptySet = new SingletonSet<>("value");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        emptySet = null;
        nonEmptySet = null;
    }

    /**
     * Provides a description and a lambda that performs a supported operation
     * on the supplied {@link SingletonSet}.  After the operation we expect
     * {@code clear()} to still throw {@link UnsupportedOperationException}.
     */
//     private static Stream<Arguments> preOperations() {
//         return Stream.of(Arguments.of("after contains()", (Consumer<SingletonSet<String>>) set -> set.contains("any")), Arguments.of("after containsAll()", (Consumer<SingletonSet<String>>) set -> set.containsAll(Collections.emptyList())), Arguments.of("after isEmpty()", (Consumer<SingletonSet<String>>) SingletonSet::isEmpty), Arguments.of("after size()", (Consumer<SingletonSet<String>>) set -> set.size()), Arguments.of("after iterator().hasNext()", (Consumer<SingletonSet<String>>) set -> set.iterator().hasNext()), Arguments.of("after iterator().next()", (Consumer<SingletonSet<String>>) set -> {
//             Iterator<String> it = set.iterator();
//             if (it.hasNext()) {
//                 it.next();
//             }
//         }), Arguments.of("after iterator().remove()", (Consumer<SingletonSet<String>>) set -> {
//             Iterator<String> it = set.iterator();
//             if (it.hasNext()) {
//                 it.next();
//                 assertThrows(UnsupportedOperationException.class, it::remove, "iterator.remove() is expected to throw UnsupportedOperationException");
//             }
//         }), Arguments.of("after toArray()", (Consumer<SingletonSet<String>>) set -> set.toArray()), Arguments.of("after toArray(T[])", (Consumer<SingletonSet<String>>) set -> {
//             String[] arr = new String[1];
//             set.toArray(arr);
//         }), Arguments.of("after add()", (Consumer<SingletonSet<String>>) set -> {
//             assertThrows(UnsupportedOperationException.class, () -> set.add("new"), "add() itself must throw UnsupportedOperationException");
//         }), Arguments.of("after addAll()", (Consumer<SingletonSet<String>>) set -> {
//             assertThrows(UnsupportedOperationException.class, () -> set.addAll(Collections.singleton("new")), "addAll() itself must throw UnsupportedOperationException");
//         }), Arguments.of("after remove()", (Consumer<SingletonSet<String>>) set -> {
//             assertFalse(set.remove("non‑existent"));
//         }), Arguments.of("after removeAll()", (Consumer<SingletonSet<String>>) set -> {
//             assertFalse(set.removeAll(Collections.singleton("non‑existent")));
//         }), Arguments.of("after retainAll()", (Consumer<SingletonSet<String>>) set -> {
//             assertFalse(set.retainAll(Collections.singleton("non‑existent")));
//         }));
//     }

    /**
     * Convenience factory for tests – not part of the Set contract.
     */
//     public static <T> SingletonSet<T> of() {
//         return new SingletonSet<>(element);
//     }

    public static <T> SingletonSet<T> of(T element) {
        return new SingletonSet<>(element);
    }

//     @Test
//     void clearOnEmptySetThrowsUnsupportedOperationException() {
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, emptySet::clear, "clear() should throw UnsupportedOperationException for an empty SingletonSet");
//         assertEquals("Cannot clear singleton set", ex.getMessage());
//     }

//     @Test
//     void clearOnNonEmptySetThrowsUnsupportedOperationException() {
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, nonEmptySet::clear, "clear() should throw UnsupportedOperationException for a non‑empty SingletonSet");
//         assertEquals("Cannot clear singleton set", ex.getMessage());
//     }

//     @ParameterizedTest(name = "clear() {0}")
//     @MethodSource("preOperations")
//     void clearAfterVariousOperations(String description, Consumer<SingletonSet<String>> operation) {
//         // Perform the pre‑condition operation on a non‑empty set.
//         operation.accept(nonEmptySet);
//         // Verify that clear() still throws the expected exception.
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, nonEmptySet::clear, "clear() should still throw after " + description);
//         assertEquals("Cannot clear singleton set", ex.getMessage());
//     }

//     @Test
//     void clearOnIntegerSingletonSetThrowsUnsupportedOperationException() {
//         SingletonSet<Integer> intSet = new SingletonSet<>(42);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, intSet::clear, "clear() must throw for a SingletonSet<Integer>");
//         assertEquals("Cannot clear singleton set", ex.getMessage());
//     }

    @Override
    public int size() {
        return element == null ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return element == null;
    }

    @Override
    public boolean contains(Object o) {
        return element != null && element.equals(o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean consumed = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return !consumed && element != null;
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext()) {
//                     throw new NoSuchElementException();
//                 }
//                 consumed = true;
//                 return element;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("Cannot remove from singleton set");
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        return element == null ? new Object[0] : new Object[] { element };
    }

    @SuppressWarnings("unchecked")
    @Override
    public <E> E[] toArray(E[] a) {
        if (element == null) {
            if (a.length > 0)
                a[0] = null;
            return a;
        }
        if (a.length == 0) {
            a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
        }
        a[0] = (E) element;
        if (a.length > 1)
            a[1] = null;
        return a;
    }

//     @Override
//     public boolean add(T t) {
//         throw new UnsupportedOperationException("Cannot add to singleton set");
//     }

    @Override
    public boolean remove(Object o) {
        // The contract of Set.remove is to return true if the set changed.
        // Since the set is immutable we never change it, so always return false.
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throw new UnsupportedOperationException("Cannot addAll to singleton set");
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        // The set cannot be modified, so it never changes – return false.
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        // The set cannot be modified, so it never changes – return false.
        return false;
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException("Cannot clear singleton set");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        if (size() != other.size())
            return false;
        if (isEmpty())
            return true;
        // size == 1
        return other.contains(element);
    }

    @Override
    public int hashCode() {
        return element == null ? 0 : element.hashCode();
    }

    @Override
    public String toString() {
        return element == null ? "[]" : "[" + element + "]";
    }
}