package com.cedarsoftware.io.util;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class SingletonSet_iterator_Test {

    private SingletonSet<String> setWithElement;

    private SingletonSet<String> emptySet;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel used to indicate that the set currently holds no element.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The stored element – may be {@code null}.
     */
    private Object element = UNINITIALIZED;

    /**
     * A minimal mutable {@link Set} implementation that can hold at most one element.
     *
     * @param <T> the type of the element
     */
    class SingletonSet<T> implements Set<T>, Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Sentinel used to indicate that the set currently holds no element.
         */
        private static final Object UNINITIALIZED = new Object();

        /**
         * The stored element – may be {@code null}.
         */
        private Object element = UNINITIALIZED;

        /**
         * Constructors
         */
        SingletonSet() {
            // empty set
        }

        SingletonSet(T element) {
            this.element = element;
        }

        @Override
        public int size() {
            return element == UNINITIALIZED ? 0 : 1;
        }

        @Override
        public boolean isEmpty() {
            return element == UNINITIALIZED;
        }

        @Override
        public boolean contains(Object o) {
            if (element == UNINITIALIZED)
                return false;
            return Objects.equals(element, o);
        }

        @SuppressWarnings("unchecked")
        @Override
        public Iterator<T> iterator() {
            // Capture the current element (including the possibility of null) so that the
            // iterator is immutable with respect to later modifications of the set.
            final Object captured = element;
            return new Iterator<T>() {

                private boolean done = captured == UNINITIALIZED;

                @Override
                public boolean hasNext() {
                    return !done;
                }

                @Override
                public T next() {
                    if (done)
                        throw new NoSuchElementException();
                    done = true;
                    return (T) captured;
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException("remove() is not supported by SingletonSet iterator");
                }
            };
        }

        @Override
        public Object[] toArray() {
            if (element == UNINITIALIZED)
                return new Object[0];
            return new Object[] { element };
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T1> T1[] toArray(T1[] a) {
            if (element == UNINITIALIZED) {
                if (a.length > 0)
                    a[0] = null;
                return a;
            }
            if (a.length == 0) {
                a = (T1[]) Array.newInstance(a.getClass().getComponentType(), 1);
            }
            a[0] = (T1) element;
            if (a.length > 1)
                a[1] = null;
            return a;
        }

        @Override
        public boolean add(T e) {
            // Replace the stored element (null is a perfectly valid value)
            element = e;
            return true;
        }

        @Override
        public boolean remove(Object o) {
            if (contains(o)) {
                clear();
                return true;
            }
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) {
                if (!contains(o))
                    return false;
            }
            return true;
        }

        @Override
        public boolean addAll(Collection<? extends T> c) {
            if (c.isEmpty())
                return false;
            // Keep only the last element from the collection.
            T last = null;
            for (T e : c) {
                last = e;
            }
            add(last);
            return true;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            if (isEmpty())
                return false;
            if (c.contains(element)) {
                // nothing changed
                return false;
            } else {
                clear();
                return true;
            }
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            if (isEmpty())
                return false;
            if (c.contains(element)) {
                clear();
                return true;
            }
            return false;
        }

        @Override
        public void clear() {
            element = UNINITIALIZED;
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
            return other.contains(element);
        }

        @Override
        public int hashCode() {
            return isEmpty() ? 0 : Objects.hashCode(element);
        }

        @Override
        public String toString() {
            return isEmpty() ? "[]" : "[" + String.valueOf(element) + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        setWithElement = new SingletonSet<>("value");
        emptySet = new SingletonSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references for GC
        setWithElement = null;
        emptySet = null;
    }

    @Test
    void iteratorHasNextAndNextWhenElementPresent() {
        Iterator<String> it = setWithElement.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext true before consuming the element");
        String element = it.next();
        assertEquals("value", element, "Iterator should return the element stored in the set");
        assertFalse(it.hasNext(), "Iterator should report hasNext false after the element is consumed");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when no elements remain should throw NoSuchElementException");
    }

    @Test
    void iteratorHasNoElementsWhenSetIsEmpty() {
        Iterator<String> it = emptySet.iterator();
        assertFalse(it.hasNext(), "Iterator of an empty SingletonSet should report hasNext false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty SingletonSet iterator should throw NoSuchElementException");
    }

    /**
     * Null element iterator behavior.
     * The set should accept a null element and the iterator must return it.
     */
    @Test
    void iteratorHandlesNullElement() {
        SingletonSet<String> setWithNull = new SingletonSet<>(null);
        Iterator<String> it = setWithNull.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext true when the stored element is null");
        assertNull(it.next(), "Iterator should return null as the stored element");
        assertFalse(it.hasNext(), "After returning the null element, hasNext must be false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after the null element is consumed must throw NoSuchElementException");
    }

    /**
     * Non‑null element iterator behavior (already covered by the existing test,
     * but kept here for completeness and documentation).
     */
    @Test
    void iteratorHandlesNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("foo");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext true before consuming the element");
        assertEquals("foo", it.next(), "Iterator should return the added element");
        assertFalse(it.hasNext(), "Iterator should report hasNext false after the element is consumed");
        assertThrows(NoSuchElementException.class, it::next, "Further calls to next() must throw NoSuchElementException");
    }

    /**
     * Iterator independence – two iterators obtained from the same set must
     * operate independently.
     */
    @Test
    void iteratorIndependence() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Iterator<String> it1 = set.iterator();
        Iterator<String> it2 = set.iterator();
        assertTrue(it1.hasNext(), "First iterator should initially have next");
        assertTrue(it2.hasNext(), "Second iterator should initially have next");
        assertEquals("elem", it1.next(), "First iterator should return the element");
        assertEquals("elem", it2.next(), "Second iterator should also return the element");
        assertFalse(it1.hasNext(), "First iterator should be exhausted after one next()");
        assertFalse(it2.hasNext(), "Second iterator should be exhausted after one next()");
    }

    /**
     * The iterator does not support the remove operation.
     */
    @Test
    void iteratorRemoveUnsupported() {
        Iterator<String> it = setWithElement.iterator();
        assertThrows(UnsupportedOperationException.class, it::remove, "Calling remove() on the iterator must throw UnsupportedOperationException");
    }

    /**
     * Iterator captures the state of the set at creation time – modifications
     * after the iterator is obtained must not affect its behaviour.
     */
    @Test
    void iteratorStateImmutabilityAfterAdd() {
        SingletonSet<String> set = new SingletonSet<>("first");
        Iterator<String> it = set.iterator();
        set.add("second");
        assertTrue(it.hasNext(), "Iterator should still report hasNext true based on captured state");
        assertEquals("first", it.next(), "Iterator must return the element that was present at creation time");
        assertFalse(it.hasNext(), "Iterator must be exhausted after returning the captured element");
        assertThrows(NoSuchElementException.class, it::next, "Further calls to next() must throw NoSuchElementException");
    }

    /**
     * An iterator created after a clear() operation must reflect the empty state.
     */
    @Test
    void iteratorAfterClearIsEmpty() {
        SingletonSet<String> set = new SingletonSet<>("temp");
        set.clear();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator created after clear() must report hasNext false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an iterator after clear() must throw NoSuchElementException");
    }

    /**
     * An iterator created before an element is added must not see the new element.
     */
    @Test
    void iteratorDoesNotSeeElementAddedAfterCreation() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        set.add("new");
        assertFalse(it.hasNext(), "Iterator should still report hasNext false after post‑creation addition");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() must throw NoSuchElementException because iterator state is immutable");
    }

//     @Override
//     public int size() {
//         return element == UNINITIALIZED ? 0 : 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return element == UNINITIALIZED;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (element == UNINITIALIZED)
//             return false;
//         return Objects.equals(element, o);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Iterator<T> iterator() {
//         // Capture the current element (including the possibility of null) so that the
//         // iterator is immutable with respect to later modifications of the set.
//         final Object captured = element;
//         return new Iterator<T>() {
// 
//             private boolean done = captured == UNINITIALIZED;
// 
//             @Override
//             public boolean hasNext() {
//                 return !done;
//             }
// 
//             @Override
//             public T next() {
//                 if (done)
//                     throw new NoSuchElementException();
//                 done = true;
//                 return (T) captured;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() is not supported by SingletonSet iterator");
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         if (element == UNINITIALIZED)
//             return new Object[0];
//         return new Object[] { element };
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <T1> T1[] toArray(T1[] a) {
//         if (element == UNINITIALIZED) {
//             if (a.length > 0)
//                 a[0] = null;
//             return a;
//         }
//         if (a.length == 0) {
//             a = (T1[]) Array.newInstance(a.getClass().getComponentType(), 1);
//         }
//         a[0] = (T1) element;
//         if (a.length > 1)
//             a[1] = null;
//         return a;
//     }

//     @Override
//     public boolean add(T e) {
//         // Replace the stored element (null is a perfectly valid value)
//         element = e;
//         return true;
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (contains(o)) {
//             clear();
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty())
//             return false;
//         // According to the contract of this singleton set we keep only the last element
//         // added from the collection.
//         T last = null;
//         for (T e : c) last = e;
//         add(last);
//         return true;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         if (isEmpty())
//             return false;
//         if (c.contains(element)) {
//             // nothing changed
//             return false;
//         } else {
//             clear();
//             return true;
//         }
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         if (isEmpty())
//             return false;
//         if (c.contains(element)) {
//             clear();
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public void clear() {
//         element = UNINITIALIZED;
//     }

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
        return other.contains(element);
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : Objects.hashCode(element);
    }

    @Override
    public String toString() {
        return isEmpty() ? "[]" : "[" + String.valueOf(element) + "]";
    }
}