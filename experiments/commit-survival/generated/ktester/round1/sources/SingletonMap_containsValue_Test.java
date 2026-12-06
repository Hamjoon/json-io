package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.awt.Point;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_containsValue_Test {

    private SingletonMap<String, String> mapWithValue;

    private SingletonMap<String, String> mapWithNullValue;

    private SingletonMap<String, String> mapDefault;

    @BeforeEach
    void setupBeforeEach() {
        // Map where the value is a normal (non‑null) object
        mapWithValue = new SingletonMap<>("key", "value");
        // Map where the value is null – the constructor converts it to UNINITIALIZED
        mapWithNullValue = new SingletonMap<>("key", null);
        // Map created with the no‑arg constructor – both key and value are UNINITIALIZED
        mapDefault = new SingletonMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        mapWithValue = null;
        mapWithNullValue = null;
        mapDefault = null;
    }

    /**
     * Supplies the test data for {@link #containsValue_parameterised(Object, Object, boolean, String)}.
     *
     * @return a stream of arguments representing each test scenario.
     */
    private static Stream<Arguments> provideContainsValueCases() {
        return Stream.of(// 1. Positive match – stored value equals argument.
        Arguments.of("test", "test", true, "Map initialised with \"test\"; containsValue(\"test\") → true"), // 2. Negative match – stored value differs from argument.
        Arguments.of("test", "different", false, "Map initialised with \"test\"; containsValue(\"different\") → false"), // 3. Uninitialised map (no‑arg constructor) – any argument yields false.
        Arguments.of("UNINITIALIZED", "any", false, "Map created with no‑arg constructor; containsValue(\"any\") → false"), // 4. Uninitialised map – null argument yields false.
        Arguments.of("UNINITIALIZED", null, false, "Map created with no‑arg constructor; containsValue(null) → false"), // 5. Map initialised with non‑null value, query is null – should be false.
        Arguments.of("test", null, false, "Map initialised with \"test\"; containsValue(null) → false"), // 6. Custom immutable object (java.awt.Point) – equality based on coordinates.
        Arguments.of(new Point(5, 10), new Point(5, 10), true, "Map initialised with Point(5,10); containsValue(Point(5,10)) → true"), // 7. Wrapper type Boolean.TRUE – should be recognised as equal.
        Arguments.of(Boolean.TRUE, Boolean.TRUE, true, "Map initialised with Boolean.TRUE; containsValue(Boolean.TRUE) → true"));
    }

    @Test
    void containsValue_returnsTrueWhenStoredValueEqualsArgument() {
        assertTrue(mapWithValue.containsValue("value"), "containsValue should return true when the stored value equals the argument");
    }

    @Test
    void containsValue_returnsFalseWhenStoredValueDoesNotEqualArgument() {
        assertFalse(mapWithValue.containsValue("different"), "containsValue should return false when the stored value does not equal the argument");
    }

    @Test
    void containsValue_returnsFalseWhenValueIsUninitialized_andArgumentIsNull() {
        // The map was constructed with a null value, which is stored as UNINITIALIZED
        assertFalse(mapWithNullValue.containsValue(null), "containsValue should return false when the internal value is UNINITIALIZED even if argument is null");
    }

    @Test
    void containsValue_returnsFalseWhenValueIsUninitialized_andArgumentIsNonNull() {
        // The map was constructed with a null value (UNINITIALIZED)
        assertFalse(mapWithNullValue.containsValue("any"), "containsValue should return false when the internal value is UNINITIALIZED regardless of argument");
    }

    @Test
    void containsValue_returnsFalseForMapCreatedWithNoArgConstructor() {
        // Both key and value are UNINITIALIZED in a map created with the default constructor
        assertFalse(mapDefault.containsValue("anything"), "containsValue should return false for a map whose value is UNINITIALIZED");
    }

    /**
     * Parameterised test that exercises the {@code containsValue} contract for a variety
     * of initial map states and query arguments.
     *
     * @param initialValue the value used to initialise the map; use the string
     *                     {@code "UNINITIALIZED"} to indicate the no‑arg constructor.
     * @param query        the argument passed to {@code containsValue}.
     * @param expected     the expected boolean result.
     * @param description  a short description of the scenario (used as display name).
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideContainsValueCases")
    void containsValue_parameterised(Object initialValue, Object query, boolean expected, String description) {
        // Build the appropriate SingletonMap instance based on the supplied initial value.
        SingletonMap<Object, Object> map;
        if ("UNINITIALIZED".equals(initialValue)) {
            // No‑arg constructor – both key and value are UNINITIALIZED.
            map = new SingletonMap<>();
        } else {
            // Normal constructor – key is irrelevant for containsValue, we use a dummy key.
            map = new SingletonMap<>("key", initialValue);
        }
        // Execute the method under test.
        boolean actual = map.containsValue(query);
        // Verify the outcome matches the expectation.
        assertEquals(expected, actual, () -> String.format("containsValue(%s) on map initialised with %s should be %s", query, initialValue, expected));
    }
}
