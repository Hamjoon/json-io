package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class SingletonList_clear_Test {

    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element
        listWithElement = new SingletonList<>("test");
        // Initialise a SingletonList using the no‑arg constructor (represents an empty/UNINITIALIZED state)
        emptyList = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent
        listWithElement = null;
        emptyList = null;
    }

    @Test
    void clear_onListWithElement_throwsUnsupportedOperationException() {
        // GIVEN a SingletonList that already contains an element (setup in @BeforeEach)
        // WHEN / THEN the clear operation should throw the expected exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() should throw UnsupportedOperationException for a populated SingletonList");
        assertEquals("Cannot clear SingletonList", ex.getMessage(), "Exception message must match the specification");
    }

    @Test
    void clear_onEmptySingletonList_throwsUnsupportedOperationException() {
        // GIVEN a SingletonList created via the no‑arg constructor
        // WHEN / THEN the clear operation should still throw the expected exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyList.clear(), "clear() should throw UnsupportedOperationException for an empty SingletonList");
        assertEquals("Cannot clear SingletonList", ex.getMessage(), "Exception message must match the specification");
    }

    @Test
    void clear_afterGet_throwsUnsupportedOperationException() {
        // GIVEN a list with an element, retrieve it via get(0)
        String value = listWithElement.get(0);
        assertEquals("test", value, "Pre‑condition: element should be retrievable");
        // WHEN / THEN clear must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after get() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterSet_throwsUnsupportedOperationException() {
        // GIVEN a list with an element, replace it using set(0, "new")
        String previous = listWithElement.set(0, "new");
        assertEquals("test", previous, "set() should return the old value");
        // WHEN / THEN clear must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after set() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterRemove_throwsUnsupportedOperationException() {
        // GIVEN a list with an element, remove it using remove(0)
        String removed = listWithElement.remove(0);
        assertEquals("test", removed, "remove(0) should return the removed element");
        // WHEN / THEN clear must still throw (even though the list is now empty)
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after remove() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterSubList_throwsUnsupportedOperationException() {
        // GIVEN a subList view of the singleton list
        java.util.List<String> sub = listWithElement.subList(0, 1);
        assertEquals(1, sub.size(), "SubList should contain exactly one element");
        assertEquals("test", sub.get(0));
        // WHEN / THEN clear on the original list must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after obtaining a subList view should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterIterator_throwsUnsupportedOperationException() {
        // GIVEN an iterator over the list (no modification performed)
        Iterator<String> it = listWithElement.iterator();
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertEquals("test", it.next());
        // WHEN / THEN clear must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after iterating should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterAddAll_throwsUnsupportedOperationException() {
        // GIVEN an attempt to add a collection (which itself should fail)
        try {
            listWithElement.addAll(Arrays.asList("a", "b"));
            fail("addAll should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the list is immutable
        }
        // WHEN / THEN clear must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after a failed addAll() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }
}
