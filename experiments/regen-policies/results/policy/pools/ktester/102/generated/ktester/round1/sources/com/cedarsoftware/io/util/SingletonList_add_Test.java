package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

// class SingletonList_add_Test implements List<T> {

    private SingletonList<String> emptyList;

    private SingletonList<String> prepopulatedList;

    /**
     * Sentinel value used to indicate that the list is empty.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the single element or the sentinel when the list is empty.
     */
    private Object element;

    /* --------------------------------------------------------------
     *  Edge‑case scenarios – clear(), remove(), and generic handling
     * -------------------------------------------------------------- */
    @Nested
    @DisplayName("add(T) edge‑case tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("add after clear on an empty list stores element")
        void testAddAfterClearOnEmpty() {
            emptyList.clear();
            boolean result = emptyList.add("firstAfterClear");
            assertTrue(result);
            assertEquals(1, emptyList.size());
            assertEquals("firstAfterClear", emptyList.get(0));
        }

        @Test
        @DisplayName("add null after clear on an empty list stores null")
        void testAddNullAfterClearOnEmpty() {
            emptyList.clear();
            boolean result = emptyList.add(null);
            assertTrue(result);
            assertEquals(1, emptyList.size());
            assertNull(emptyList.get(0));
        }

        @Test
        @DisplayName("add after clear when list already held an element")
        void testAddAfterClearWhenPreviouslyPopulated() {
            emptyList.add("first");
            emptyList.clear();
            boolean result = emptyList.add("secondAfterClear");
            assertTrue(result);
            assertEquals(1, emptyList.size());
            assertEquals("secondAfterClear", emptyList.get(0));
        }

        @Test
        @DisplayName("add after remove(0) resets the list and allows another add")
        void testAddAfterRemove() {
            emptyList.add("firstElement");
            assertEquals("firstElement", emptyList.remove(0));
            assertEquals(0, emptyList.size());
            boolean result = emptyList.add("firstElement");
            assertTrue(result);
            assertEquals(1, emptyList.size());
            assertEquals("firstElement", emptyList.get(0));
        }

        @Test
        @DisplayName("add null after remove(0) works as expected")
        void testAddNullAfterRemove() {
            emptyList.add("nonNull");
            emptyList.remove(0);
            assertEquals(0, emptyList.size());
            boolean result = emptyList.add(null);
            assertTrue(result);
            assertEquals(1, emptyList.size());
            assertNull(emptyList.get(0));
        }

        @Test
        @DisplayName("second add (null) after a non‑null element throws")
        void testSecondAddNullAfterNonNull() {
            emptyList.add("firstNonNull");
            UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyList.add(null), "Adding a second element (null) must fail");
            assertEquals("Cannot add item to singleton list", ex.getMessage());
        }

        @Test
        @DisplayName("add(Integer) to a SingletonList<String> – generic type safety is not enforced at runtime")
        void testAddIntegerToStringList() {
            @SuppressWarnings("unchecked")
            SingletonList // raw access to bypass compile‑time generics
            rawList = emptyList;
            boolean result = rawList.add(new Integer(42));
            assertTrue(result);
            assertEquals(1, rawList.size());
            assertEquals(42, rawList.get(0));
        }

        @Test
        @DisplayName("add after removing then adding the same value again")
        void testAddDuplicateAfterRemove() {
            emptyList.add("duplicateAfterRemove");
            assertEquals("duplicateAfterRemove", emptyList.remove(0));
            assertEquals(0, emptyList.size());
            boolean result = emptyList.add("duplicateAfterRemove");
            assertTrue(result);
            assertEquals(1, emptyList.size());
            assertEquals("duplicateAfterRemove", emptyList.get(0));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // List created via the no‑arg constructor is in the UNINITIALIZED state
        emptyList = new SingletonList<>();
        // List created with a non‑null element is already populated
        prepopulatedList = new SingletonList<>("already present");
    }

    @AfterEach
    void teardownAfterEach() {
        emptyList = null;
        prepopulatedList = null;
    }

    private static Stream<Arguments> basicAddProvider() {
        return Stream.of(Arguments.of("firstElement", true), Arguments.of(null, true));
    }

    @Test
    @DisplayName("add(T) on an empty SingletonList stores the element and returns true")
    void testAddWhenEmpty() {
        String element = "first";
        boolean result = emptyList.add(element);
        assertTrue(result, "add should return true for the first element");
        assertEquals(1, emptyList.size(), "size should be 1 after adding the element");
        assertEquals(element, emptyList.get(0), "the stored element should be retrievable via get(0)");
    }

    @Test
    @DisplayName("add(T) on a populated SingletonList throws UnsupportedOperationException")
    void testAddWhenAlreadyHasElement() {
        String newElement = "secondElement";
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> prepopulatedList.add(newElement), "add should throw UnsupportedOperationException when the list already contains an element");
        assertEquals("Cannot add item to singleton list", ex.getMessage());
        assertEquals("already present", prepopulatedList.get(0));
    }

    @Test
    @DisplayName("add(null) on an empty SingletonList stores null and returns true")
    void testAddNullWhenEmpty() {
        boolean result = emptyList.add(null);
        assertTrue(result, "add should return true when adding null as the first element");
        assertEquals(1, emptyList.size(), "size should be 1 after adding null");
        assertNull(emptyList.get(0), "the stored element should be null");
    }

    /* --------------------------------------------------------------
     *  Basic “add(T)” scenarios – the first group from the JSON file
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: add({0}) on empty list → {1}")
    @MethodSource("basicAddProvider")
    @DisplayName("Basic add(T) behaviour on an empty SingletonList")
    void testBasicAdd(String input, boolean expectSuccess) {
        boolean result = emptyList.add(input);
        assertTrue(result, "add should return true for the first element");
        assertEquals(1, emptyList.size(), "size should be 1 after adding the element");
        assertEquals(input, emptyList.get(0), "stored element must be retrievable via get(0)");
    }

    @Test
    @DisplayName("add(T) after a null element has been stored throws UnsupportedOperationException")
    void testAddAfterNullElement() {
        assertTrue(emptyList.add(null), "first add(null) must succeed");
        assertEquals(1, emptyList.size());
        assertNull(emptyList.get(0));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyList.add("anyElement"), "second add must fail even if the first element was null");
        assertEquals("Cannot add item to singleton list", ex.getMessage());
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(T e) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("Index: " + index);
//         add(element);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T get(int index) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("Index: " + index);
//         if (element == UNINITIALIZED)
//             throw new IndexOutOfBoundsException("List is empty");
//         @SuppressWarnings("unchecked")
//         T value = (T) element;
//         return value;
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
    public void clear() {
        element = UNINITIALIZED;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T remove(int index) {
//         if (element != UNINITIALIZED && Objects.equals(element, o)) {
//             element = UNINITIALIZED;
//             return true;
//         }
//         return false;
//     }

    @Override
    public boolean isEmpty() {
        return element == UNINITIALIZED;
    }

    @Override
    public boolean contains(Object o) {
        return element != UNINITIALIZED && Objects.equals(element, o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean consumed = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return !consumed && element != UNINITIALIZED;
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext())
//                     throw new IllegalStateException();
//                 consumed = true;
//                 @SuppressWarnings("unchecked")
//                 T v = (T) element;
//                 return v;
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         if (element == UNINITIALIZED) {
//             if (a.length > 0)
//                 a[0] = null;
//             return a;
//         }
//         if (a.length == 0) {
//             a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
//         }
//         a[0] = (E) element;
//         if (a.length > 1)
//             a[1] = null;
//         return a;
//     }

    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        if (element == UNINITIALIZED) {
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

    @Override
    public boolean remove(Object o) {
        if (element != UNINITIALIZED && Objects.equals(element, o)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("Index: " + index);
//         return addAll(c);
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("Index: " + index);
//         return addAll(c);
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (isEmpty())
            return false;
        if (c.contains(element))
            return false;
        clear();
        return true;
    }

//     @Override
//     public T set(int index, T element) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("Index: " + index);
//         if (this.element == UNINITIALIZED)
//             throw new IndexOutOfBoundsException("List is empty");
//         @SuppressWarnings("unchecked")
//         T old = (T) this.element;
//         this.element = element;
//         return old;
//     }

//     @Override
//     public void add(int index, T element) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("Index: " + index);
//         add(element);
//     }

    @Override
    public int indexOf(Object o) {
        return contains(o) ? 0 : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return indexOf(o);
    }

//     @Override
//     public ListIterator<T> listIterator() {
//         if (index < 0 || index > size())
//             throw new IndexOutOfBoundsException("Index: " + index);
//         return new ListIterator<T>() {
// 
//             private int cursor = index;
// 
//             private boolean canRemove = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < size();
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext())
//                     throw new IllegalStateException();
//                 canRemove = true;
//                 return get(cursor++);
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return cursor > 0;
//             }
// 
//             @Override
//             public T previous() {
//                 if (!hasPrevious())
//                     throw new IllegalStateException();
//                 canRemove = true;
//                 return get(--cursor);
//             }
// 
//             @Override
//             public int nextIndex() {
//                 return cursor;
//             }
// 
//             @Override
//             public int previousIndex() {
//                 return cursor - 1;
//             }
// 
//             @Override
//             public void remove() {
//                 if (!canRemove)
//                     throw new IllegalStateException();
//                 SingletonList.this.remove(cursor - 1);
//                 cursor--;
//                 canRemove = false;
//             }
// 
//             @Override
//             public void set(T e) {
//                 if (!canRemove)
//                     throw new IllegalStateException();
//                 SingletonList.this.set(cursor - 1, e);
//             }
// 
//             @Override
//             public void add(T e) {
//                 SingletonList.this.add(e);
//                 cursor++;
//                 canRemove = false;
//             }
//         };
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         if (index < 0 || index > size())
//             throw new IndexOutOfBoundsException("Index: " + index);
//         return new ListIterator<T>() {
// 
//             private int cursor = index;
// 
//             private boolean canRemove = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < size();
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext())
//                     throw new IllegalStateException();
//                 canRemove = true;
//                 return get(cursor++);
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return cursor > 0;
//             }
// 
//             @Override
//             public T previous() {
//                 if (!hasPrevious())
//                     throw new IllegalStateException();
//                 canRemove = true;
//                 return get(--cursor);
//             }
// 
//             @Override
//             public int nextIndex() {
//                 return cursor;
//             }
// 
//             @Override
//             public int previousIndex() {
//                 return cursor - 1;
//             }
// 
//             @Override
//             public void remove() {
//                 if (!canRemove)
//                     throw new IllegalStateException();
//                 SingletonList_add_Test.this.remove(cursor - 1);
//                 cursor--;
//                 canRemove = false;
//             }
// 
//             @Override
//             public void set(T e) {
//                 if (!canRemove)
//                     throw new IllegalStateException();
//                 SingletonList_add_Test.this.set(cursor - 1, e);
//             }
// 
//             @Override
//             public void add(T e) {
//                 SingletonList_add_Test.this.add(e);
//                 cursor++;
//                 canRemove = false;
//             }
//         };
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         if (fromIndex < 0 || toIndex > size() || fromIndex > toIndex)
//             throw new IndexOutOfBoundsException();
//         if (fromIndex == toIndex)
//             return new SingletonList<>();
//         @SuppressWarnings("unchecked")
//         T val = (T) element;
//         return new SingletonList<>(val);
//     }

    @Override
    public String toString() {
        if (isEmpty())
            return "[]";
        return "[" + element + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof List))
            return false;
        List<?> other = (List<?>) o;
        if (size() != other.size())
            return false;
        if (isEmpty())
            return true;
        return Objects.equals(get(0), other.get(0));
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 1 : 31 + Objects.hashCode(get(0));
    }
}