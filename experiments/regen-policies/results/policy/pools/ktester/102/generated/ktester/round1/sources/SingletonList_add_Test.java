package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SingletonList_add_Test {

    private SingletonList<String> emptyList;

    private SingletonList<String> prepopulatedList;

    /* --------------------------------------------------------------
     *  Edge‑case scenarios – clear(), remove(), and generic handling
     * -------------------------------------------------------------- */
    @Nested
    @DisplayName("add(T) edge‑case tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("add after clear on an empty list stores element")
        void testAddAfterClearOnEmpty() {
            // clear on an empty list – no effect but exercised for completeness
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
            // populate, then clear, then add a new element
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
            // The list is declared as SingletonList<String> but Java's type erasure allows any Object.
            // This test verifies that the method accepts the value and stores it.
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
        // Help GC – not strictly required but keeps the pattern consistent
        emptyList = null;
        prepopulatedList = null;
    }

    private static Stream<Arguments> basicAddProvider() {
        return Stream.of(// non‑null element
        Arguments.of("firstElement", true), // null element (valid as first)
        Arguments.of(null, true));
    }

    @Test
    @DisplayName("add(T) on an empty SingletonList stores the element and returns true")
    void testAddWhenEmpty() {
        // given
        String element = "first";
        // when
        boolean result = emptyList.add(element);
        // then
        assertTrue(result, "add should return true for the first element");
        assertEquals(1, emptyList.size(), "size should be 1 after adding the element");
        assertEquals(element, emptyList.get(0), "the stored element should be retrievable via get(0)");
    }

    @Test
    @DisplayName("add(T) on a populated SingletonList throws UnsupportedOperationException")
    void testAddWhenAlreadyHasElement() {
        // given
        String newElement = "secondElement";
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> prepopulatedList.add(newElement), "add should throw UnsupportedOperationException when the list already contains an element");
        assertEquals("Cannot add item to singleton list", ex.getMessage());
        // Ensure original element is unchanged
        assertEquals("already present", prepopulatedList.get(0));
    }

    @Test
    @DisplayName("add(null) on an empty SingletonList stores null and returns true")
    void testAddNullWhenEmpty() {
        // given
        // when
        boolean result = emptyList.add(null);
        // then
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
        // when
        boolean result = emptyList.add(input);
        // then
        assertTrue(result, "add should return true for the first element");
        assertEquals(1, emptyList.size(), "size should be 1 after adding the element");
        assertEquals(input, emptyList.get(0), "stored element must be retrievable via get(0)");
    }

    @Test
    @DisplayName("add(T) after a null element has been stored throws UnsupportedOperationException")
    void testAddAfterNullElement() {
        // first add null (allowed)
        assertTrue(emptyList.add(null), "first add(null) must succeed");
        assertEquals(1, emptyList.size());
        assertNull(emptyList.get(0));
        // second add should fail irrespective of the value
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyList.add("anyElement"), "second add must fail even if the first element was null");
        assertEquals("Cannot add item to singleton list", ex.getMessage());
    }
}
