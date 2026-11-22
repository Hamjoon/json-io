package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SingletonList_size_Test {

    private SingletonList<String> emptyList;

    private SingletonList<String> nullElementList;

    private SingletonList<String> populatedList;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – element is UNINITIALIZED → size should be 0
        emptyList = new SingletonList<>();
        // Constructor with null – treated as UNINITIALIZED → size should be 0
        nullElementList = new SingletonList<>(null);
        // Constructor with a non‑null element – size should be 1
        populatedList = new SingletonList<>("test");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references for GC (not strictly required)
        emptyList = null;
        nullElementList = null;
        populatedList = null;
    }

    @Test
    @DisplayName("size() returns 0 for an empty SingletonList (default constructor)")
    void sizeReturnsZeroWhenUninitialized() {
        assertEquals(0, emptyList.size(), "size() should return 0 when the list has not been initialized with an element");
    }

    @Test
    @DisplayName("size() returns 0 when constructed with a null element")
    void sizeReturnsZeroWhenNullElement() {
        assertEquals(0, nullElementList.size(), "size() should treat a null constructor argument as UNINITIALIZED and return 0");
    }

    @Test
    @DisplayName("size() returns 1 for a SingletonList containing a non‑null element")
    void sizeReturnsOneWhenElementPresent() {
        assertEquals(1, populatedList.size(), "size() should return 1 when the list holds a non‑null element");
    }

    @Test
    @DisplayName("size() returns 1 after adding a single element")
    void sizeAfterAddSingleElement() {
        emptyList.add("foo");
        assertEquals(1, emptyList.size(), "After adding an element, size() should return 1");
    }

    @Test
    @DisplayName("size() returns 0 after adding an element and then clearing the list")
    void sizeAfterAddThenClear() {
        emptyList.add("foo");
        emptyList.clear();
        assertEquals(0, emptyList.size(), "After clear(), size() should return 0");
    }

    @Test
    @DisplayName("size() returns 1 after add(int index, element) on an empty list")
    void sizeAfterAddAtSpecificIndex() {
        emptyList.add(0, "bar");
        assertEquals(1, emptyList.size(), "Inserting at index 0 should initialize the element and size() should be 1");
    }

    @Test
    @DisplayName("size() returns 1 after adding a null element")
    void sizeAfterAddNullElement() {
        emptyList.add(null);
        assertEquals(1, emptyList.size(), "Adding a null value is a valid operation; size() should be 1");
    }

    @Test
    @DisplayName("size() remains 1 after adding a second element (replaces the first)")
    void sizeAfterAddingSecondElement() {
        emptyList.add("first");
        // According to contract, replaces the stored element
        emptyList.add("second");
        assertEquals(1, emptyList.size(), "Adding a second element replaces the first; size() stays 1");
    }

    @Test
    @DisplayName("size() returns 1 after addAll(Collection) with a non‑empty collection")
    void sizeAfterAddAllNonEmpty() {
        List<String> source = new ArrayList<>();
        source.add("a");
        source.add("b");
        emptyList.addAll(source);
        assertEquals(1, emptyList.size(), "addAll with at least one element should store the first element, size() = 1");
    }

    @Test
    @DisplayName("size() returns 0 after addAll(Collection) with an empty collection")
    void sizeAfterAddAllEmpty() {
        List<String> empty = Collections.emptyList();
        emptyList.addAll(empty);
        assertEquals(0, emptyList.size(), "addAll with an empty collection leaves the list uninitialized, size() = 0");
    }

    @Test
    @DisplayName("size() remains 1 after set on a populated list")
    void sizeAfterSetOnPopulated() {
        // populatedList already contains "test"
        populatedList.set(0, "newValue");
        assertEquals(1, populatedList.size(), "set replaces the element but does not change size");
    }

    @Test
    @DisplayName("size() throws IndexOutOfBoundsException when set is called on an empty list")
    void sizeAfterSetOnEmptyThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.set(0, "x"), "Calling set on an empty SingletonList should throw IndexOutOfBoundsException");
        // Ensure size remains 0 after the failed operation
        assertEquals(0, emptyList.size(), "Size should remain 0 after a failed set operation");
    }

    @Test
    @DisplayName("size() returns 0 after remove(int) on a populated list")
    void sizeAfterRemoveByIndexPopulated() {
        emptyList.add("elem");
        emptyList.remove(0);
        assertEquals(0, emptyList.size(), "Removing the sole element should reset size to 0");
    }

    @Test
    @DisplayName("size() throws IndexOutOfBoundsException when remove(int) is called on an empty list")
    void sizeAfterRemoveByIndexEmptyThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.remove(0), "remove(0) on an empty SingletonList should throw IndexOutOfBoundsException");
        assertEquals(0, emptyList.size(), "Size should stay 0 after a failed remove operation");
    }

    @Test
    @DisplayName("size() returns 0 after remove(Object) matches the stored element")
    void sizeAfterRemoveObjectMatch() {
        emptyList.add("match");
        boolean removed = emptyList.remove("match");
        assertTrue(removed, "remove(Object) should return true when element matches");
        assertEquals(0, emptyList.size(), "After successful removal, size should be 0");
    }

    @Test
    @DisplayName("size() remains 1 after remove(Object) does not match the stored element")
    void sizeAfterRemoveObjectNoMatch() {
        emptyList.add("present");
        boolean removed = emptyList.remove("different");
        assertFalse(removed, "remove(Object) should return false when element does not match");
        assertEquals(1, emptyList.size(), "Size should stay 1 when removal fails");
    }

    @Test
    @DisplayName("size() remains 0 after clear() on an already empty list")
    void sizeAfterClearOnEmpty() {
        // No‑op on empty list
        emptyList.clear();
        assertEquals(0, emptyList.size(), "clear() on an empty list should leave size at 0");
    }
}
