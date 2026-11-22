package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonSet_isEmpty_Test extends AbstractSet<T> implements Set<T>, Serializable {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> nonEmptySet;

    private SingletonSet<String> nullElementSet;

    /**
     * Sentinel value indicating that the set has not been initialised with an
     * element.  It is deliberately a distinct object – {@code null} is a
     * legitimate element value.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds either the single element or the sentinel {@code UNINITIALIZED}.
     */
    private Object element = UNINITIALIZED;

    private static final long serialVersionUID = 1L;

//     @BeforeEach
    void setupBeforeEach() {
        // Default constructor – should be empty
        emptySet = new SingletonSet<>();
        // Constructor with a non‑null element – should not be empty
        nonEmptySet = new SingletonSet<>("value");
        // Constructor with a null element – treated as empty
        nullElementSet = new SingletonSet<>(null);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        emptySet = null;
        nonEmptySet = null;
        nullElementSet = null;
    }

//     @Test
//     void isEmpty_returnsTrue_forDefaultConstructedSet() {
//         assertTrue(emptySet.isEmpty(), "A set created with the default constructor should be empty");
//     }

//     @Test
//     void isEmpty_returnsFalse_whenElementIsProvided() {
//         assertFalse(nonEmptySet.isEmpty(), "A set constructed with a non‑null element should not be empty");
//     }

//     @Test
//     void isEmpty_returnsTrue_whenConstructedWithNull() {
//         assertTrue(nullElementSet.isEmpty(), "A set constructed with a null element should be considered empty");
//     }

    /**
     * After adding a regular (non‑null) element the set must report non‑empty.
     */
//     @Test
//     void isEmpty_returnsFalse_afterAddingElement() {
//         // Arrange
//         SingletonSet<String> set = new SingletonSet<>();
//         // Act
//         boolean added = set.add("first");
//         // Assert
//         assertTrue(added, "add() should return true for the first element");
//         assertFalse(set.isEmpty(), "Set should be non‑empty after adding an element");
//     }

    /**
     * After clearing a previously populated set the internal element is reset
     * to the sentinel, therefore {@code isEmpty()} returns {@code true}.
     */
//     @Test
//     void isEmpty_returnsTrue_afterClear() {
//         // Arrange
//         SingletonSet<String> set = new SingletonSet<>();
//         set.add("toBeCleared");
//         // Act
//         set.clear();
//         // Assert
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//     }

    /**
     * Removing the sole element should reset the internal state to UNINITIALIZED.
     */
//     @Test
//     void isEmpty_returnsTrue_afterRemove() {
//         // Arrange
//         SingletonSet<String> set = new SingletonSet<>();
//         set.add("only");
//         // Act
//         boolean removed = set.remove("only");
//         // Assert
//         assertTrue(removed, "remove() should succeed for the present element");
//         assertTrue(set.isEmpty(), "Set should be empty after removing its only element");
//     }

    /**
     * Adding a {@code null} value is allowed; the internal element becomes {@code null},
     * which is *different* from the sentinel, so {@code isEmpty()} must return {@code false}.
     */
//     @Test
//     void isEmpty_returnsFalse_whenAddingNullElement() {
//         // Arrange
//         SingletonSet<String> set = new SingletonSet<>();
//         // Act
//         boolean added = set.add(null);
//         // Assert
//         assertTrue(added, "add(null) should return true for the first (null) element");
//         assertFalse(set.isEmpty(), "Set should be non‑empty after adding a null element");
//     }

    /**
     * Adding a second distinct element must be ignored (the set can hold only one element).
     * The original element stays, and the set remains non‑empty.
     */
//     @Test
//     void isEmpty_returnsFalse_afterAttemptingSecondDistinctAdd() {
//         // Arrange
//         SingletonSet<String> set = new SingletonSet<>();
//         set.add("first");
//         // Act
//         boolean secondAddResult = set.add("second");
//         // Assert
//         assertFalse(secondAddResult, "add() should return false when attempting to add a different element to a SingletonSet");
//         assertFalse(set.isEmpty(), "Set should remain non‑empty after a failed second add");
//         assertEquals(1, set.size(), "Size must stay at 1 after attempting to add a second distinct element");
//         assertTrue(set.contains("first"), "Original element must still be present");
//         assertFalse(set.contains("second"), "Second element must not be present");
//     }

//     @Override
//     public boolean add(T e) {
//         // First element – store it (even if it is null)
//         if (element == UNINITIALIZED) {
//             // null is a valid stored value
//             element = e;
//             return true;
//         }
//         // Already have an element – if it is equal to the supplied one we do
//         // nothing and report that the set was not modified.
//         if (Objects.equals(element, e)) {
//             return false;
//         }
//         // Different element – a SingletonSet cannot hold more than one, so the
//         // add operation fails without changing the existing element.
//         return false;
//     }

    @Override
    public boolean remove(Object o) {
        if (element == UNINITIALIZED) {
            return false;
        }
        if (Objects.equals(element, o)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

    @Override
    public boolean isEmpty() {
        return element == UNINITIALIZED;
    }

    @Override
    public int size() {
        return (element == UNINITIALIZED) ? 0 : 1;
    }

    @Override
    public boolean contains(Object o) {
        if (element == UNINITIALIZED) {
            return false;
        }
        return Objects.equals(element, o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean hasNext = element != UNINITIALIZED;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasNext;
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public T next() {
//                 if (!hasNext) {
//                     throw new NoSuchElementException();
//                 }
//                 hasNext = false;
//                 return (T) element;
//             }
// 
//             @Override
//             public void remove() {
//                 // Delegates to the outer set's clear operation.
//                 SingletonSet.this.clear();
//             }
//         };
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Object[] toArray() {
        if (element == UNINITIALIZED) {
            return new Object[0];
        }
        return new Object[] { element };
    }

    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        if (element == UNINITIALIZED) {
            if (a.length > 0) {
                a[0] = null;
            }
            return a;
        }
        if (a.length == 0) {
            // Create a new array of the required runtime type.
            E[] r = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
            r[0] = (E) element;
            return r;
        }
        a[0] = (E) element;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> other = (Set<?>) o;
//         if (size() != other.size())
//             return false;
//         return isEmpty() || other.contains(element);
//     }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : Objects.hashCode(element);
    }

    @Override
    public String toString() {
        return isEmpty() ? "[]" : "[" + String.valueOf(element) + "]";
    }
}