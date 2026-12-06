package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_add_2_Test {

    /**
     * Simple user‑defined type to verify that the method's behaviour is
     * independent of the element's runtime class.
     */
    private static final class CustomType {

        private final String name;

        CustomType(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomType{" + "name='" + name + '\'' + '}';
        }
    }

    private static Stream<Arguments> unsupportedAddProvider() {
        return Stream.of(// from JSON group "add(int, T) throws UnsupportedOperationException"
        Arguments.of(0, "anyValue"), Arguments.of(-1, "negativeIndex"), Arguments.of(5, "outOfRange"), Arguments.of(0, null));
    }

    private static Stream<Arguments> edgeCaseAddProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, "maxIndex"), Arguments.of(Integer.MIN_VALUE, "minIndex"), Arguments.of(1, "endIndex"), Arguments.of(0, new Object()), Arguments.of(0, new CustomType("custom")), Arguments.of(-100, "largeNegative"));
    }

    /**
     * Verify that {@code add(int, T)} always throws {@link UnsupportedOperationException}
     * for a list created with the no‑arg constructor (uninitialized state).
     */
    @Test
    void addIndexUnsupported_UninitializedList() {
        SingletonList<String> list = new SingletonList<>();
        assertThrows(UnsupportedOperationException.class, () -> list.add(0, "any"));
    }

    /**
     * Verify that {@code add(int, T)} always throws {@link UnsupportedOperationException}
     * for a list that already contains an element (initialized state).
     */
    @Test
    void addIndexUnsupported_InitializedList() {
        SingletonList<String> list = new SingletonList<>("initial");
        assertThrows(UnsupportedOperationException.class, () -> list.add(0, "new"));
        assertThrows(UnsupportedOperationException.class, () -> list.add(1, "new"));
    }

    /**
     * Verify that the exception is thrown for out‑of‑range indices as well.
     * The method should not attempt to validate the index before throwing
     * the {@code UnsupportedOperationException}.
     */
    @Test
    void addIndexUnsupported_VariousIndices() {
        SingletonList<Integer> list = new SingletonList<>(42);
        // Negative index
        assertThrows(UnsupportedOperationException.class, () -> list.add(-1, 99));
        // Index greater than size (size is 1)
        assertThrows(UnsupportedOperationException.class, () -> list.add(2, 99));
        // Index exactly at size (which would be a legal add for a mutable list)
        assertThrows(UnsupportedOperationException.class, () -> list.add(1, 99));
    }

    /**
     * Verify that the exception message matches the implementation detail.
     * This is optional but ensures that the contract is explicit.
     */
    @Test
    void addIndexUnsupported_MessageVerification() {
        SingletonList<String> list = new SingletonList<>();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add(0, "x"));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    /**
     * Test the contract that {@code add(int, T)} always throws
     * {@link UnsupportedOperationException} for a variety of
     * index / element combinations (group: "add(int, T) throws UnsupportedOperationException").
     */
    @ParameterizedTest(name = "[{index}] index={0}, element={1}")
    @MethodSource("unsupportedAddProvider")
    void addUnsupportedThrows_VariousInputs(int index, Object element) {
        // Using a raw Object list to allow any element type.
        SingletonList<Object> list = new SingletonList<>();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add(index, element));
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message must be exact");
    }

    /**
     * Edge‑case tests (group: "add(int, T) edge cases").
     * Covers extreme index values, different element types and large negative indices.
     */
    @ParameterizedTest(name = "[{index}] edge case index={0}, element={1}")
    @MethodSource("edgeCaseAddProvider")
    void addUnsupportedThrows_EdgeCases(int index, Object element) {
        SingletonList<Object> list = new SingletonList<>();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add(index, element));
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message must be exact for edge case inputs");
    }
}
