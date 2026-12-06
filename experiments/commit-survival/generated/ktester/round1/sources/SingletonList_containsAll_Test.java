package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SingletonList_containsAll_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a known element before each test
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        singletonList = null;
    }

    private static Stream<Arguments> provideSingleElementMatching() {
        return Stream.of(// list "A", collection "A" → true
        Arguments.of("A", "A", true));
    }

    private static Stream<Arguments> provideSingleElementNonMatching() {
        return Stream.of(// list "A", collection "B" → false
        Arguments.of("A", "B", false));
    }

    @Test
    void containsAll_singleElementCollection_matchingElement_returnsTrue() {
        // GIVEN
        Collection<String> collection = Collections.singleton("element");
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertTrue(result, "containsAll should return true when the collection has a single element that equals the list's element");
    }

    @Test
    void containsAll_singleElementCollection_nonMatchingElement_returnsFalse() {
        // GIVEN
        Collection<String> collection = Collections.singleton("different");
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll should return false when the collection's single element does not match the list's element");
    }

    @Test
    void containsAll_emptyCollection_returnsFalse() {
        // GIVEN
        Collection<String> collection = Collections.emptyList();
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll should return false for an empty collection (size != 1)");
    }

    @Test
    void containsAll_multiElementCollection_returnsFalseEvenIfContainsElement() {
        // GIVEN
        Collection<String> collection = Arrays.asList("element", "another");
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll should return false when the collection size is greater than one, regardless of its contents");
    }

    @Test
    void containsAll_collectionWithNullElement_andListElementIsNull_returnsTrue() {
        // GIVEN
        // Create a SingletonList that holds a null value (internally it uses a sentinel, but public API treats it as null)
        SingletonList<String> nullSingleton = new SingletonList<>(null);
        Collection<String> collection = Collections.singleton(null);
        // WHEN
        boolean result = nullSingleton.containsAll(collection);
        // THEN
        assertTrue(result, "containsAll should correctly handle null elements when both the list and the collection contain null");
    }

    /**
     * Parameterized test for the "collection size is exactly 1 and element is present"
     * scenario. Uses a freshly created list for each argument to avoid cross‑test
     * contamination.
     */
    @ParameterizedTest(name = "{index} => listElement={0}, collectionElement={1}, expected={2}")
    @MethodSource("provideSingleElementMatching")
    void containsAll_singleElementCollection_matches(String listElement, String collectionElement, boolean expected) {
        SingletonList<String> list = new SingletonList<>(listElement);
        Collection<String> collection = Collections.singleton(collectionElement);
        assertEquals(expected, list.containsAll(collection), "Unexpected result for list element [" + listElement + "] and collection element [" + collectionElement + "]");
    }

    /**
     * Parameterized test for the "collection size is exactly 1 but element is absent"
     * scenario.
     */
    @ParameterizedTest(name = "{index} => listElement={0}, collectionElement={1}, expected={2}")
    @MethodSource("provideSingleElementNonMatching")
    void containsAll_singleElementCollection_notMatches(String listElement, String collectionElement, boolean expected) {
        SingletonList<String> list = new SingletonList<>(listElement);
        Collection<String> collection = Collections.singleton(collectionElement);
        assertEquals(expected, list.containsAll(collection), "Unexpected result for list element [" + listElement + "] and collection element [" + collectionElement + "]");
    }

    /**
     * Test for empty collection (size 0) – should always return false.
     */
    @Test
    void containsAll_emptyCollection_alwaysFalse() {
        SingletonList<String> list = new SingletonList<>("A");
        Collection<String> empty = Collections.emptyList();
        assertFalse(list.containsAll(empty), "containsAll must return false for an empty collection regardless of the list content");
    }

    /**
     * Test for collection size greater than one – method returns false without inspecting elements.
     */
    @Test
    void containsAll_multiElementCollection_alwaysFalse() {
        SingletonList<String> list = new SingletonList<>("A");
        Collection<String> multi = Arrays.asList("A", "B");
        assertFalse(list.containsAll(multi), "containsAll must return false when the collection size is greater than one");
    }

    /**
     * Test for null collection argument – the implementation calls c.size() which
     * throws a NullPointerException.
     */
    @Test
    void containsAll_nullCollection_throwsNullPointerException() {
        SingletonList<String> list = new SingletonList<>("A");
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the collection argument is null");
    }

    /**
     * Test for collection size 1 with null element while the list holds a non‑null value.
     */
    @Test
    void containsAll_singleNullElement_listNonNull_returnsFalse() {
        SingletonList<String> list = new SingletonList<>("A");
        Collection<String> collection = Collections.singleton(null);
        assertFalse(list.containsAll(collection), "containsAll should return false when collection contains null but the list element is non‑null");
    }

    /**
     * Test for collection size 1 where both list and collection contain distinct
     * String instances that are equal according to {@code .equals()}.
     */
    @Test
    void containsAll_singleElementEqualDifferentInstance_returnsTrue() {
        // distinct String objects with same characters
        String listValue = new String("A");
        String collectionValue = new String("A");
        SingletonList<String> list = new SingletonList<>(listValue);
        Collection<String> collection = Collections.singleton(collectionValue);
        assertTrue(list.containsAll(collection), "containsAll should return true when list and collection contain equal (but not identical) objects");
    }
}
