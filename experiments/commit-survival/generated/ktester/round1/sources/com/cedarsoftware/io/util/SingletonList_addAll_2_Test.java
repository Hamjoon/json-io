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
     * Instance under test – a singleton list containing a single element.
     */
    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh SingletonList before each test.
        singletonList = new SingletonList<>("only");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        singletonList = null;
    }

    /**
     * Supplies a stream of arguments for {@link #addAll_int_Collection_throwsUnsupportedOperationException}.
     * Each entry corresponds to a test case described in the JSON specification.
     */
    static Stream<Arguments> provideAddAllArguments() {
        return Stream.of(// non‑empty collection
        Arguments.of(0, List.of("a", "b", "c")), // empty collection
        Arguments.of(0, Collections.emptyList()), // index out of bounds (positive)
        Arguments.of(1, List.of("x")), // negative index
        Arguments.of(-1, List.of("y")), // extreme positive index
        Arguments.of(Integer.MAX_VALUE, List.of("alpha", "beta")), // extreme negative index with empty collection
        Arguments.of(Integer.MIN_VALUE, Collections.emptyList()), // collection containing a null element
        Arguments.of(0, Collections.singletonList(null)), // unmodifiable collection
        Arguments.of(0, Collections.unmodifiableList(List.of("unmod"))));
    }

    @Test
    void addAll_int_Collection_throwsUnsupportedOperationException() {
        // GIVEN
        Collection<String> additional = new ArrayList<>();
        additional.add("extra1");
        additional.add("extra2");
        // WHEN / THEN
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(0, additional), "addAll(int, Collection) should throw UnsupportedOperationException");
        // OPTIONAL: verify the exception message (helps ensure the correct path was hit)
        assertEquals("Cannot add items to SingletonList", thrown.getMessage());
        // AND: the original singleton list must remain unchanged.
        assertEquals(1, singletonList.size(), "SingletonList size must stay 1 after failed addAll");
        assertEquals("only", singletonList.get(0), "Element in SingletonList must remain unchanged");
    }

    /**
     * Specific test for the {@code null} collection argument.
     * The method should still throw {@link UnsupportedOperationException} before any null‑check.
     */
    @Test
    void addAll_withNullCollection_throwsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(0, null), "addAll(int, null) must throw UnsupportedOperationException");
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        assertEquals(1, singletonList.size());
        assertEquals("only", singletonList.get(0));
    }

    /**
     * Specific test where the collection argument is the same instance as the list under test.
     * Even this self‑reference scenario must result in {@link UnsupportedOperationException}.
     */
    @Test
    void addAll_selfReference_throwsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(0, singletonList), "addAll(self) must throw UnsupportedOperationException");
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        assertEquals(1, singletonList.size());
        assertEquals("only", singletonList.get(0));
    }
}
