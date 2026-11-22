package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_addAll_2_Test {

    /**
     * Instance under test – a SingletonList containing a single element.
     */
    private SingletonList<String> singletonList;

    /**
     * A collection that will be passed to {@code addAll}.
     */
    private Collection<String> otherElements;

    /**
     * A minimal collection whose {@code iterator()} method throws a {@link RuntimeException}.
     * Used to ensure {@code addAll} throws {@link UnsupportedOperationException}
     * before any iteration occurs.
     */
    private static class ExceptionThrowingCollection extends AbstractCollection<Object> {

        @Override
        public Iterator<Object> iterator() {
            throw new RuntimeException("Iterator exception");
        }

        @Override
        public int size() {
            return 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SingletonList for each test.
        singletonList = new SingletonList<>("original");
        // Prepare a collection to use as the argument for addAll.
        otherElements = Arrays.asList("first", "second");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly required.
        singletonList = null;
        otherElements = null;
    }

    /**
     * Supplies all test cases described in the JSON specification.
     */
    private static Stream<Arguments> addAllArguments() {
        // 1. empty collection
        Collection<Integer> emptyInt = Collections.emptyList();
        // 2. non‑empty integer collection
        Collection<Integer> threeInts = Arrays.asList(1, 2, 3);
        // 3. collection with a single integer
        Collection<Integer> singleInt = Collections.singletonList(42);
        // 4. null collection
        Collection<?> nullCollection = null;
        // 5. exception‑throwing collection
        Collection<Object> exceptionThrowing = new ExceptionThrowingCollection();
        // 6. large collection (100 integers)
        List<Integer> hundredInts = new ArrayList<>(100);
        for (int i = 0; i < 100; i++) {
            hundredInts.add(i);
        }
        // 7. collection of a different generic type (String) for an Integer list
        Collection<String> stringCollection = Arrays.asList("a", "b", "c");
        return Stream.of(// group: addAll_throws_UnsupportedOperationException
        Arguments.of(0, emptyInt, "Empty collection at index 0", false), Arguments.of(0, threeInts, "Non‑empty collection at index 0", false), Arguments.of(-1, emptyInt, "Negative index with empty collection", false), Arguments.of(5, singleInt, "Index greater than size with non‑empty collection", false), Arguments.of(0, nullCollection, "Null collection at index 0", false), // group: addAll_throws_UnsupportedOperationException_additional
        Arguments.of(Integer.MAX_VALUE, emptyInt, "MAX_VALUE index with empty collection", false), Arguments.of(Integer.MIN_VALUE, threeInts, "MIN_VALUE index with non‑empty collection", false), Arguments.of(0, exceptionThrowing, "Collection whose iterator throws", false), Arguments.of(0, hundredInts, "Large collection (100 elements) at index 0", false), Arguments.of(0, stringCollection, "Different generic type collection at index 0", false), // verification of exception message
        Arguments.of(0, emptyInt, "Verify exception message is correct", true));
    }

    @Test
    @DisplayName("addAll(int, Collection) always throws UnsupportedOperationException")
    void testAddAllThrowsUnsupportedOperationException() {
        // GIVEN – a SingletonList with one element and a non‑empty collection
        // WHEN / THEN – invoking addAll should throw the expected exception
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(0, otherElements), "Expected addAll to throw UnsupportedOperationException");
        // Verify the exception message matches the implementation (optional)
        assertEquals("Cannot add items to SingletonList", thrown.getMessage());
        // The list must remain unchanged after the failed operation
        assertEquals(1, singletonList.size(), "SingletonList size should remain 1");
        assertEquals("original", singletonList.get(0), "Element should remain unchanged");
    }

    @Test
    @DisplayName("addAll with index out of bounds still throws UnsupportedOperationException")
    void testAddAllWithInvalidIndexThrowsUnsupportedOperationException() {
        // GIVEN – a SingletonList and a collection
        // any index is irrelevant because the method always throws
        int invalidIndex = 5;
        // WHEN / THEN – the same exception is thrown regardless of index
        assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(invalidIndex, otherElements));
        // Ensure the list state is unchanged
        assertEquals(1, singletonList.size());
        assertEquals("original", singletonList.get(0));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("addAllArguments")
    @DisplayName("addAll(int, Collection) always throws UnsupportedOperationException (parameterised)")
    void testAddAllThrowsForAllScenarios(int index, Collection<?> collection, String description, boolean verifyMessage) {
        // Create a fresh list for each iteration – the generic type does not matter
        // because the method never inspects the collection.
        SingletonList<Object> list = new SingletonList<>(new Object());
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(index, collection), description);
        if (verifyMessage) {
            assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message should match the contract");
        }
        // Verify that the list is still a singleton containing the original element.
        assertEquals(1, list.size(), "List size must stay unchanged");
        assertNotNull(list.get(0), "Original element must still be present");
    }
}
