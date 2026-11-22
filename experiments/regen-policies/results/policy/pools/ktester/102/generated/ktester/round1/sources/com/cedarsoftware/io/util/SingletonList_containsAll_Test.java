package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_containsAll_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList that holds a single element "alpha".
        singletonList = new SingletonList<>("alpha");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        singletonList = null;
    }

    private static Stream<Arguments> provideSizeOneElementPresent() {
        return Stream.of(// Integer match
        Arguments.of(42, 42), // String match
        Arguments.of("alpha", "alpha"), // Null element match
        Arguments.of(null, null));
    }

    private static Stream<Arguments> provideSizeOneElementAbsent() {
        return Stream.of(// Different integers
        Arguments.of(10, 20), // Different strings
        Arguments.of("beta", "gamma"), // Mismatched types
        Arguments.of(100, "100"));
    }

    private static Stream<Arguments> provideEmptyCollection() {
        return Stream.of(Arguments.of("alpha"), Arguments.of(42), Arguments.of(null));
    }

    private static Stream<Arguments> provideMultiElementCollections() {
        return Stream.of(// size 2, first matches
        Arguments.of("beta", Arrays.asList("beta", "gamma")), // size 5, contains matching element
        Arguments.of(5, List.of(1, 2, 3, 4, 5)), // size 3, contains null
        Arguments.of(null, Arrays.asList(null, "x", "y")));
    }

    @Test
    void containsAll_singleElement_collectionContainsSameElement_returnsTrue() {
        // GIVEN
        Collection<String> collection = Collections.singleton("alpha");
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertTrue(result, "containsAll should return true when the collection has size 1 and the element is present");
    }

    @Test
    void containsAll_singleElement_collectionContainsDifferentElement_returnsFalse() {
        // GIVEN
        Collection<String> collection = Collections.singleton("beta");
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll should return false when the collection has size 1 but the element differs");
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
    void containsAll_multipleElementsCollection_returnsFalse() {
        // GIVEN
        List<String> collection = new ArrayList<>();
        collection.add("alpha");
        // size == 2
        collection.add("beta");
        // WHEN
        boolean result = singletonList.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll should return false when the collection size is greater than 1");
    }

    @Test
    void containsAll_nullCollection_throwsNullPointerException() {
        // GIVEN
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> list.containsAll(nullCollection), "containsAll must throw NPE when the collection argument is null");
    }

    /**
     * size == 1 and element is present → should return true.
     */
    @ParameterizedTest(name = "[{index}] list={0}, collection={1} ⇒ true")
    @MethodSource("provideSizeOneElementPresent")
    void containsAll_sizeOneElementPresent(Object listElement, Object collectionElement) {
        // GIVEN
        @SuppressWarnings("unchecked")
        SingletonList<Object> list = new SingletonList<>(listElement);
        Collection<Object> collection = Collections.singletonList(collectionElement);
        // WHEN
        boolean result = list.containsAll(collection);
        // THEN
        assertTrue(result, "containsAll must return true when the single element matches");
    }

    /**
     * size == 1 and element is absent → should return false.
     */
    @ParameterizedTest(name = "[{index}] list={0}, collection={1} ⇒ false")
    @MethodSource("provideSizeOneElementAbsent")
    void containsAll_sizeOneElementAbsent(Object listElement, Object collectionElement) {
        // GIVEN
        @SuppressWarnings("unchecked")
        SingletonList<Object> list = new SingletonList<>(listElement);
        Collection<Object> collection = Collections.singletonList(collectionElement);
        // WHEN
        boolean result = list.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll must return false when the single element does not match");
    }

    /**
     * Empty collection → should return false regardless of list content.
     */
    @ParameterizedTest(name = "[{index}] collection is empty ⇒ false")
    @MethodSource("provideEmptyCollection")
    void containsAll_emptyCollection(Object listElement) {
        // GIVEN
        @SuppressWarnings("unchecked")
        SingletonList<Object> list = new SingletonList<>(listElement);
        Collection<Object> empty = Collections.emptyList();
        // WHEN
        boolean result = list.containsAll(empty);
        // THEN
        assertFalse(result, "containsAll must return false for an empty collection");
    }

    /**
     * Collection size > 1 → should always return false (method short‑circuits).
     */
    @ParameterizedTest(name = "[{index}] collection size={1} ⇒ false")
    @MethodSource("provideMultiElementCollections")
    void containsAll_multiElementCollection(Object listElement, Collection<?> collection) {
        // GIVEN
        @SuppressWarnings("unchecked")
        SingletonList<Object> list = new SingletonList<>(listElement);
        // WHEN
        boolean result = list.containsAll(collection);
        // THEN
        assertFalse(result, "containsAll must return false when collection size > 1");
    }
}