package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_toArray_Test {

    /**
     * Provides test arguments for the "branch coverage" group.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>A {@link SingletonList} prepared in the required state.</li>
     *   <li>The expected array length.</li>
     *   <li>The expected array contents (as an Object[]; may contain {@code null}).</li>
     *   <li>A description used in the test name.</li>
     * </ul>
     */
    static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1. freshly created list – UNINITIALIZED sentinel
        Arguments.of(// empty list
        new SingletonList<String>(), 0, new Object[] {}, "newly created list (UNINITIALIZED)"), // 2. list with a non‑null element added via add()
        Arguments.of(withAddedElement(new SingletonList<String>(), "foo"), 1, new Object[] { "foo" }, "list after adding non‑null element \"foo\""), // 3. list with a null element added via set()
        Arguments.of(withSetElement(new SingletonList<String>(), null), 1, new Object[] { null }, "list after setting null element"));
    }

    /**
     * Provides test arguments for the "state transitions" group.
     *
     * The list is first populated with a single element ("initial") and then
     * transitioned according to the scenario (clear, remove, set).
     */
    static Stream<Arguments> stateTransitionsProvider() {
        // Helper to create a list that initially contains "initial"
        SingletonList<String> base = new SingletonList<>();
        // now the internal element is "initial"
        base.add("initial");
        return Stream.of(// 1. after clear()
        Arguments.of(afterClear(cloneList(base)), 0, new Object[] {}, "after clear()"), // 2. after remove(0)
        Arguments.of(afterRemove(cloneList(base)), 0, new Object[] {}, "after remove(0)"), // 3. after set(0, \"bar\")
        Arguments.of(afterSet(cloneList(base), "bar"), 1, new Object[] { "bar" }, "after set(0, \"bar\")"));
    }

    /**
     * Adds an element to the list using {@link List#add(Object)}.
     */
    private static SingletonList<String> withAddedElement(SingletonList<String> list, String element) {
        list.add(element);
        return list;
    }

    /**
     * Sets the element at index 0 using {@link List#set(int, Object)}.
     */
    private static SingletonList<String> withSetElement(SingletonList<String> list, String element) {
        // The list must have a placeholder element before set can be called.
        // Adding a dummy value ensures index 0 exists.
        list.add("dummy");
        list.set(0, element);
        return list;
    }

    /**
     * Returns a shallow copy of the supplied list (only the stored element is copied).
     */
    private static SingletonList<String> cloneList(SingletonList<String> original) {
        // SingletonList does not expose a copy‑constructor, so we recreate it via its public API.
        SingletonList<String> copy = new SingletonList<>();
        if (!original.isEmpty()) {
            copy.add(original.get(0));
        }
        return copy;
    }

    /**
     * Performs {@code clear()} on the list and returns it.
     */
    private static SingletonList<String> afterClear(SingletonList<String> list) {
        list.clear();
        return list;
    }

    /**
     * Performs {@code remove(0)} on the list and returns it.
     */
    private static SingletonList<String> afterRemove(SingletonList<String> list) {
        list.remove(0);
        return list;
    }

    /**
     * Performs {@code set(0, newValue)} on the list and returns it.
     */
    private static SingletonList<String> afterSet(SingletonList<String> list, String newValue) {
        list.set(0, newValue);
        return list;
    }

    @Test
    void toArray_Uninitialized_ReturnsEmptyArray() {
        // given: a newly created list with no element set
        SingletonList<String> list = new SingletonList<>();
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the returned array is empty (length 0) and not null
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Uninitialized list should produce an empty array");
    }

    @Test
    void toArray_Initialized_ReturnsSingleElementArray() {
        // given: a list that holds a single non‑null element
        String element = "hello";
        SingletonList<String> list = new SingletonList<>(element);
        // when: toArray() is called
        Object[] result = list.toArray();
        // then: the array contains exactly that element
        assertNotNull(result);
        assertEquals(1, result.length);
        assertSame(element, result[0], "Array element should be the same instance stored in the list");
    }

    @Test
    void toArray_InitializedWithNull_ReturnsArrayContainingNull() {
        // given: a list that was created empty and then set to null
        SingletonList<String> list = new SingletonList<>();
        // now the list holds a null element
        list.set(0, null);
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the array has length 1 and its sole entry is null
        assertNotNull(result);
        assertEquals(1, result.length);
        assertNull(result[0], "Array should contain null when the stored element is null");
    }

    @Test
    void toArray_ReturnedArrayIsIndependent() {
        // given: a list with a concrete element
        SingletonList<String> list = new SingletonList<>("mutable");
        Object[] first = list.toArray();
        // when: we modify the returned array
        first[0] = "changed";
        // and we call toArray() again
        Object[] second = list.toArray();
        // then: the second call reflects the original element, proving the array is a fresh copy
        assertEquals("mutable", second[0]);
        // also ensure the first array change did not affect the list itself
        assertEquals("mutable", list.get(0));
    }

    @ParameterizedTest(name = "toArray() – branch coverage: {3}")
    @MethodSource("branchCoverageProvider")
    void toArray_BranchCoverage(SingletonList<String> list, int expectedLength, Object[] expectedContents, String description) {
        // when
        Object[] result = list.toArray();
        // then
        assertNotNull(result, description + " – result must not be null");
        assertEquals(expectedLength, result.length, description + " – unexpected array length");
        assertArrayEquals(expectedContents, result, description + " – array contents differ");
    }

    @ParameterizedTest(name = "toArray() – state transitions: {3}")
    @MethodSource("stateTransitionsProvider")
    void toArray_StateTransitions(SingletonList<String> list, int expectedLength, Object[] expectedContents, String description) {
        // when
        Object[] result = list.toArray();
        // then
        assertNotNull(result, description + " – result must not be null");
        assertEquals(expectedLength, result.length, description + " – unexpected array length");
        assertArrayEquals(expectedContents, result, description + " – array contents differ");
    }
}