package com.cedarsoftware.io.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonSetSizeTest {

    private SingletonSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // each test creates its own instance
        set = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC
        set = null;
    }

    @Test
    @DisplayName("size() returns 0 for a newly created empty SingletonSet (default constructor)")
    void sizeReturnsZeroForDefaultConstructor() {
        set = new SingletonSet<>();
        int actualSize = set.size();
        assertEquals(0, actualSize, "size() should be 0 when the set is uninitialized");
    }

    @Test
    @DisplayName("size() returns 0 when constructed with a null element")
    void sizeReturnsZeroWhenConstructedWithNull() {
        set = new SingletonSet<>(null);
        int actualSize = set.size();
        assertEquals(0, actualSize, "size() should be 0 when the element is null (treated as uninitialized)");
    }

    @Test
    @DisplayName("size() returns 1 when constructed with a non‑null element")
    void sizeReturnsOneWhenElementIsPresent() {
        String element = "testElement";
        set = new SingletonSet<>(element);
        int actualSize = set.size();
        assertEquals(1, actualSize, "size() should be 1 when the set contains a non‑null element");
    }

    @Test
    @DisplayName("size() returns 1 after adding a non‑null element via add()")
    void sizeReturnsOneAfterAddNonNull() {
        set = new SingletonSet<>();
        boolean added = set.add("hello");
        int actualSize = set.size();
        assertTrue(added, "add() should report true for first insertion");
        assertEquals(1, actualSize, "size() should be 1 after adding a non‑null element");
    }

    @Test
    @DisplayName("size() returns 1 after adding a null element via add()")
    void sizeReturnsOneAfterAddNull() {
        set = new SingletonSet<>();
        boolean added = set.add(null);
        int actualSize = set.size();
        assertTrue(added, "add(null) should report true for first insertion");
        assertEquals(1, actualSize, "size() should be 1 after adding a null element (null != UNINITIALIZED)");
    }

    @Test
    @DisplayName("size() returns 0 after clear() resets the internal element")
    void sizeReturnsZeroAfterClear() {
        set = new SingletonSet<>();
        set.add("temp");
        assertEquals(1, set.size(), "pre‑condition: size must be 1 before clear");
        set.clear();
        assertEquals(0, set.size(), "size() should be 0 after clear()");
    }

    @Test
    @DisplayName("size() returns 1 when the private field 'element' is set via reflection")
    void sizeReturnsOneWhenElementSetByReflection() throws Exception {
        set = new SingletonSet<>();
        Field elementField = SingletonSet.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(set, "reflectedValue");
        int actualSize = set.size();
        assertEquals(1, actualSize, "size() should be 1 when element is set directly via reflection");
    }

    @Test
    @DisplayName("size() becomes 0 after removing the only non‑null element")
    void sizeZeroAfterRemovingExistingElement() {
        set = new SingletonSet<>();
        set.add("foo");
        assertEquals(1, set.size());
        boolean removed = set.remove("foo");
        assertTrue(removed, "remove(existing) should return true");
        assertEquals(0, set.size(), "size() should be 0 after removing the sole element");
    }

    @Test
    @DisplayName("size() becomes 0 after removing the only null element")
    void sizeZeroAfterRemovingNullElement() {
        set = new SingletonSet<>();
        set.add(null);
        assertEquals(1, set.size());
        boolean removed = set.remove(null);
        assertTrue(removed, "remove(null) should return true");
        assertEquals(0, set.size(), "size() should be 0 after removing the null element");
    }

    @Test
    @DisplayName("size() stays 1 when attempting to remove a non‑present element")
    void sizeStaysOneWhenRemoveFails() {
        set = new SingletonSet<>();
        set.add("bar");
        assertEquals(1, set.size());
        boolean removed = set.remove("baz");
        assertFalse(removed, "remove(non‑existent) should return false");
        assertEquals(1, set.size(), "size() should remain 1 after failed removal");
    }

    @Test
    @DisplayName("size() stays 0 after addAll with an empty collection")
    void sizeZeroAfterAddAllEmpty() {
        set = new SingletonSet<>();
        Collection<String> empty = Collections.emptyList();
        boolean changed = set.addAll(empty);
        assertFalse(changed, "addAll(empty) should return false");
        assertEquals(0, set.size(), "size() should remain 0 after adding empty collection");
    }

    @Test
    @DisplayName("size() becomes 1 after addAll with a single element")
    void sizeOneAfterAddAllSingle() {
        set = new SingletonSet<>();
        Collection<String> single = Collections.singleton("x");
        boolean changed = set.addAll(single);
        assertTrue(changed, "addAll(single) should return true");
        assertEquals(1, set.size(), "size() should be 1 after adding a collection with one element");
    }

    @Test
    @DisplayName("size() stays 1 after addAll with multiple elements (singleton behavior)")
    void sizeOneAfterAddAllMultiple() {
        set = new SingletonSet<>();
        Collection<String> many = Arrays.asList("a", "b");
        boolean changed = set.addAll(many);
        assertTrue(changed, "addAll(multiple) should return true (first element stored)");
        assertEquals(1, set.size(), "size() should stay 1 because only a single element is kept");
    }

    @Test
    @DisplayName("size() stays 1 when retainAll collection contains the element")
    void sizeStaysOneAfterRetainAllContaining() {
        set = new SingletonSet<>();
        set.add("c");
        Collection<String> retain = Arrays.asList("c", "d");
        boolean changed = set.retainAll(retain);
        assertFalse(changed, "retainAll should return false because the set remains unchanged");
        assertEquals(1, set.size(), "size() should stay 1 when element is retained");
    }

    @Test
    @DisplayName("size() becomes 0 when retainAll collection does NOT contain the element")
    void sizeZeroAfterRetainAllNotContaining() {
        set = new SingletonSet<>();
        set.add("c");
        Collection<String> retain = Arrays.asList("d", "e");
        boolean changed = set.retainAll(retain);
        assertTrue(changed, "retainAll should return true because the element was removed");
        assertEquals(0, set.size(), "size() should be 0 after element is not retained");
    }

    @Test
    @DisplayName("size() becomes 0 after removeAll that contains the element")
    void sizeZeroAfterRemoveAllContaining() {
        set = new SingletonSet<>();
        set.add("y");
        Collection<String> toRemove = Arrays.asList("y", "z");
        boolean changed = set.removeAll(toRemove);
        assertTrue(changed, "removeAll should return true because the element was removed");
        assertEquals(0, set.size(), "size() should be 0 after successful removeAll");
    }

    @Test
    @DisplayName("size() stays 1 after removeAll that does NOT contain the element")
    void sizeStaysOneAfterRemoveAllNotContaining() {
        set = new SingletonSet<>();
        set.add("y");
        Collection<String> toRemove = Collections.singleton("z");
        boolean changed = set.removeAll(toRemove);
        assertFalse(changed, "removeAll should return false because nothing was removed");
        assertEquals(1, set.size(), "size() should remain 1 when removeAll does not match element");
    }

    @Test
    @DisplayName("size() remains 0 after calling clear() on an empty set")
    void sizeRemainsZeroAfterClearOnEmpty() {
        set = new SingletonSet<>();
        assertEquals(0, set.size());
        set.clear();
        assertEquals(0, set.size(), "size() should stay 0 after clear() on an empty set");
    }

    @Test
    @DisplayName("size() stays 1 after using iterator's hasNext() and next()")
    void sizeStaysOneAfterIteratorTraversal() {
        set = new SingletonSet<>();
        set.add("p");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext()");
        String value = it.next();
        assertEquals("p", value, "Iterator should return the stored element");
        assertEquals(1, set.size(), "size() should remain 1 after iterator traversal");
    }

    @Test
    @DisplayName("iterator.remove() throws UnsupportedOperationException and size stays unchanged")
    void iteratorRemoveUnsupported() {
        set = new SingletonSet<>();
        set.add("p");
        Iterator<String> it = set.iterator();
        assertThrows(UnsupportedOperationException.class, it::remove,
                "Calling iterator.remove() should throw UnsupportedOperationException");
        assertEquals(1, set.size(), "size() should stay 1 after failed iterator.remove()");
    }
}