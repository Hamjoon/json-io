package com.cedarsoftware.io.util;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonSet_toArray_Test {

    private SingletonSet<String> emptySet;
    private SingletonSet<Integer> setWithElement;

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor leaves the internal element UNINITIALIZED
        emptySet = new SingletonSet<>();
        // Constructor with a non‑null element (used by the original tests)
        setWithElement = new SingletonSet<>(42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        emptySet = null;
        setWithElement = null;
    }

    /**
     * Supplies the arguments for {@link #toArray_variousScenarios}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>A human‑readable description (used as the test name).</li>
     *   <li>A {@link Consumer} that mutates a freshly created {@link SingletonSet}
     *       to represent the test pre‑condition.</li>
     *   <li>The expected array returned by {@code toArray()}.</li>
     * </ul>
     */
    private static Stream<Arguments> provideToArrayScenarios() {
        return Stream.of(
                Arguments.of(
                        "Uninitialized set returns empty array",
                        (Consumer<SingletonSet<Object>>) set -> {
                            // no mutation – leave the set empty
                        },
                        new Object[0]),
                Arguments.of(
                        "Set with a non‑null element returns single‑element array",
                        (Consumer<SingletonSet<Object>>) set -> set.add("testElement"),
                        new Object[]{"testElement"}),
                Arguments.of(
                        "Set with a null element returns array containing null",
                        (Consumer<SingletonSet<Object>>) set -> setElementViaReflection(set, null),
                        new Object[]{null})
        );
    }

    /* --------------------------------------------------------------------- *
     *  Helper method to manipulate the private 'element' field via reflection.
     * --------------------------------------------------------------------- */
    private static void setElementViaReflection(SingletonSet<?> set, Object value) {
        try {
            var elementField = SingletonSet.class.getDeclaredField("element");
            elementField.setAccessible(true);
            elementField.set(set, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set element via reflection", e);
        }
    }

    @Test
    void toArray_returnsEmptyArrayWhenSetIsUninitialized() {
        // given – emptySet created in @BeforeEach
        // when
        Object[] result = emptySet.toArray();
        // then
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array should be empty when the set has no element");
    }

    @Test
    void toArray_returnsSingleElementArrayWhenSetHasElement() {
        // given – setWithElement contains the Integer 42
        // when
        Object[] result = setWithElement.toArray();
        // then
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(1, result.length, "Array should contain exactly one element");
        assertEquals(42, result[0], "Array element should be the value supplied to the constructor");
    }

    @Test
    void toArray_returnsNewArrayInstanceEachCall() {
        // GIVEN – a set that already contains an element
        SingletonSet<Integer> set = new SingletonSet<>(42);
        // WHEN – toArray() is called twice
        Object[] firstCall = set.toArray();
        Object[] secondCall = set.toArray();
        // THEN – each call should yield a distinct array instance
        assertNotSame(firstCall, secondCall, "Each invocation of toArray() must return a new array instance");
        assertEquals(42, firstCall[0]);
        assertEquals(42, secondCall[0]);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideToArrayScenarios")
    void toArray_variousScenarios(String description, Consumer<SingletonSet<?>> setConfigurator, Object[] expected) {
        // GIVEN – a fresh SingletonSet instance
        SingletonSet<Object> set = new SingletonSet<>();
        // Apply the scenario‑specific configuration (add element, set null, etc.)
        setConfigurator.accept(set);
        // WHEN – toArray() is invoked
        Object[] result = set.toArray();
        // THEN – verify the result matches expectations
        assertNotNull(result, "Resulting array must never be null");
        assertArrayEquals(expected, result, () -> "Unexpected array content for scenario: " + description);
    }

    @Test
    void toArray_returnsEmptyArrayAfterClear() {
        // GIVEN – a set with a non‑null element, then cleared
        SingletonSet<String> set = new SingletonSet<>();
        set.add("willBeCleared");
        assertFalse(set.isEmpty(), "Pre‑condition: set should contain an element before clear()");
        set.clear();
        // WHEN – toArray() is invoked after clear()
        Object[] result = set.toArray();
        // THEN – the result must be an empty array
        assertNotNull(result, "Resulting array must never be null");
        assertEquals(0, result.length, "Array should be empty after clear()");
    }
}