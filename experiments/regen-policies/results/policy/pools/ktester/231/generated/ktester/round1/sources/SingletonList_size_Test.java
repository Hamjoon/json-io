package com.cedarsoftware.io.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_size_Test {

    private static Stream<Arguments> provideAddAndExpectedSize() {
        return Stream.of(// non‑null element
        Arguments.of("nonNull", 1), // null element
        Arguments.of(null, 1));
    }

    private static Stream<Arguments> provideAddAtIndexAndExpectedSize() {
        return Stream.of(Arguments.of("nonNullIdx", 1), Arguments.of(null, 1));
    }

    @Test
    void sizeReturnsZeroWhenUninitialized() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size(), "Size should be 0 for a newly created list without an element");
    }

    @Test
    void sizeReturnsOneWhenInitializedViaConstructor() {
        SingletonList<String> list = new SingletonList<>("a");
        assertEquals(1, list.size(), "Size should be 1 when the list is constructed with a non‑null element");
    }

    @Test
    void sizeReturnsZeroWhenConstructorReceivesNull() {
        // The constructor treats a null argument as UNINITIALIZED
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size(), "Size should be 0 when the constructor receives null (treated as uninitialized)");
    }

    @Test
    void sizeBecomesOneAfterSettingElementOnUninitializedList() {
        SingletonList<String> list = new SingletonList<>();
        list.set(0, "value");
        assertEquals(1, list.size(), "Size should become 1 after setting an element on an uninitialized list");
    }

    @Test
    void sizeBecomesOneAfterSettingNullElement() {
        // Setting a null element is allowed and should count as an initialized element
        SingletonList<String> list = new SingletonList<>();
        list.set(0, null);
        assertEquals(1, list.size(), "Size should be 1 after setting a null element");
    }

    @Test
    void sizeRemainsUnchangedAfterUnsupportedAddOperation() {
        SingletonList<String> list = new SingletonList<>("x");
        assertThrows(UnsupportedOperationException.class, () -> list.add(0, "y"));
        assertEquals(1, list.size(), "Size should remain 1 after an unsupported add operation");
    }

    @Test
    void sizeRemainsUnchangedAfterUnsupportedRemoveOperation() {
        SingletonList<String> list = new SingletonList<>("x");
        assertThrows(UnsupportedOperationException.class, () -> list.remove(0));
        assertEquals(1, list.size(), "Size should remain 1 after an unsupported remove operation");
    }

    /**
     * Group: SingletonList.size()
     * Verifies that size() reflects the internal state after using add(T) with
     * both a regular value and a null value.
     */
    @ParameterizedTest(name = "[{index}] add({0}) → expected size {1}")
    @MethodSource("provideAddAndExpectedSize")
    void sizeAfterAdd_T_Element(Object element, int expectedSize) {
        @SuppressWarnings("unchecked")
        SingletonList<Object> list = new SingletonList<>();
        // add(T) returns boolean according to List contract; we ignore the return value.
        list.add(element);
        assertEquals(expectedSize, list.size(), () -> "After add(" + element + ") size should be " + expectedSize);
    }

    /**
     * Group: SingletonList.size()
     * After adding an element, calling clear() must reset the internal sentinel,
     * resulting in size() returning 0.
     */
    @Test
    void sizeAfterAddThenClear() {
        SingletonList<String> list = new SingletonList<>();
        list.add("temp");
        list.clear();
        assertEquals(0, list.size(), "Size should be 0 after clear() following an add");
    }

    /**
     * Group: SingletonList.size() after add(int, T)
     * Verifies that inserting at index 0 works for both non‑null and null values.
     */
    @ParameterizedTest(name = "[{index}] add(0, {0}) → expected size {1}")
    @MethodSource("provideAddAtIndexAndExpectedSize")
    void sizeAfterAddAtIndex_Element(Object element, int expectedSize) {
        @SuppressWarnings("unchecked")
        SingletonList<Object> list = new SingletonList<>();
        list.add(0, element);
        assertEquals(expectedSize, list.size(), () -> "After add(0, " + element + ") size should be " + expectedSize);
    }
}
