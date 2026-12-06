package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonObject_setTypeString_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        jsonObject = null;
    }

    /**
     * Supplies the arguments for {@link #setTypeString_basicFunctionality(String, String)}.
     *
     * The values mirror the JSON test cases:
     * <pre>
     *   "example"   → "example"
     *   ""          → "" (empty string)
     *   null        → null
     * </pre>
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("example", "example"), // empty string case
        Arguments.of("", ""), // null case
        Arguments.of(null, null));
    }

    @Test
    void setTypeString_assignsNonNullValue() {
        // GIVEN
        String expected = "com.example.MyClass";
        // WHEN
        jsonObject.setTypeString(expected);
        // THEN
        assertEquals(expected, jsonObject.getTypeString(), "The typeString should be stored exactly as supplied");
    }

    @Test
    void setTypeString_allowsNullValue() {
        // GIVEN
        String expected = null;
        // WHEN
        jsonObject.setTypeString(expected);
        // THEN
        assertNull(jsonObject.getTypeString(), "A null argument should result in a null typeString");
    }

    @Test
    void setTypeString_overwritesPreviousValue() {
        // GIVEN – first value
        jsonObject.setTypeString("first.Type");
        assertEquals("first.Type", jsonObject.getTypeString(), "Pre‑condition: the first value must be stored correctly");
        // WHEN – second value
        jsonObject.setTypeString("second.Type");
        // THEN – the getter reflects the most recent assignment
        assertEquals("second.Type", jsonObject.getTypeString(), "A subsequent call should replace the previous typeString");
    }

    /**
     * Parameterized test that covers the three basic scenarios defined in the JSON test matrix:
     * <ul>
     *   <li>setting a regular non‑empty string</li>
     *   <li>setting an empty string</li>
     *   <li>setting {@code null}</li>
     * </ul>
     *
     * @param input    the value passed to {@code setTypeString}
     * @param expected the value we expect {@code getTypeString()} to return
     */
    @ParameterizedTest(name = "[{index}] setTypeString({0}) → getTypeString() = {1}")
    @MethodSource("basicFunctionalityProvider")
    void setTypeString_basicFunctionality(String input, String expected) {
        // WHEN
        jsonObject.setTypeString(input);
        // THEN
        assertEquals(expected, jsonObject.getTypeString(), () -> "After setTypeString(\"" + input + "\") the getter should return " + (expected == null ? "null" : ("\"" + expected + "\"")));
    }
}
