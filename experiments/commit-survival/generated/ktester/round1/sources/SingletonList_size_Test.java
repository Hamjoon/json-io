package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SingletonList_size_Test {

    // created with no‑arg constructor
    private SingletonList<String> defaultList;

    // created with null argument
    private SingletonList<String> nullElementList;

    // created with a non‑null element
    private SingletonList<String> populatedList;

    @BeforeEach
    void setupBeforeEach() {
        // Instances are created fresh for each test to guarantee isolation
        defaultList = new SingletonList<>();
        nullElementList = new SingletonList<>(null);
        populatedList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern consistent
        defaultList = null;
        nullElementList = null;
        populatedList = null;
    }

    @Test
    void size_ShouldBeZero_WhenCreatedWithDefaultConstructor() {
        // given – defaultList is instantiated in @BeforeEach
        // when
        int size = defaultList.size();
        // then
        assertEquals(0, size, "size() should return 0 for a list with no element");
    }

    @Test
    void size_ShouldBeZero_WhenCreatedWithNullArgument() {
        // given – nullElementList is instantiated with a null element
        // when
        int size = nullElementList.size();
        // then
        assertEquals(0, size, "size() should return 0 when the constructor receives null");
    }

    @Test
    void size_ShouldBeOne_WhenCreatedWithNonNullElement() {
        // given – populatedList contains a non‑null element
        // when
        int size = populatedList.size();
        // then
        assertEquals(1, size, "size() should return 1 for a list containing a single element");
    }

    @Test
    @DisplayName("size() returns 1 after add(T) on an empty SingletonList")
    void size_ShouldBeOne_AfterAdd_T() {
        // given: an empty list (defaultList)
        // when: we add a single element
        defaultList.add("first");
        // then: size must be 1
        assertEquals(1, defaultList.size(), "size() should return 1 after adding a single element via add(T)");
    }

    @Test
    @DisplayName("size() returns 0 after clear() on a non‑empty SingletonList")
    void size_ShouldBeZero_AfterClear() {
        // given: a populated list with one element
        assertEquals(1, populatedList.size(), "pre‑condition: list should start with size 1");
        // when: clear is invoked
        populatedList.clear();
        // then: size must be 0
        assertEquals(0, populatedList.size(), "size() should return 0 after clear() resets the internal element");
    }

    @Test
    @DisplayName("size() returns 0 after remove(0) on a singleton list")
    void size_ShouldBeZero_AfterRemove() {
        // given: a populated list with one element
        assertEquals(1, populatedList.size(), "pre‑condition: list should start with size 1");
        // when: the sole element is removed
        populatedList.remove(0);
        // then: size must be 0
        assertEquals(0, populatedList.size(), "size() should return 0 after removing the sole element");
    }

    @Test
    @DisplayName("size() remains 1 after set(0, newValue) on a non‑empty SingletonList")
    void size_ShouldRemainOne_AfterSet() {
        // given: a populated list with one element
        assertEquals(1, populatedList.size(), "pre‑condition: list should start with size 1");
        // when: we replace the element
        populatedList.set(0, "newValue");
        // then: size must still be 1
        assertEquals(1, populatedList.size(), "size() should remain 1 after set(0, newValue)");
    }

    @Test
    @DisplayName("size() returns 1 after add(0, element) on an empty SingletonList")
    void size_ShouldBeOne_AfterAddAtIndex() {
        // given: an empty list (defaultList)
        assertEquals(0, defaultList.size(), "pre‑condition: list should start empty");
        // when: we add an element at index 0
        defaultList.add(0, "indexed");
        // then: size must be 1
        assertEquals(1, defaultList.size(), "size() should return 1 after add(0, element) on an empty list");
    }
}
