package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_getEnumName_Test {

    private TestableEnumClassFactory factory;

    /**
     * Test‑only subclass that makes the protected method public.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {

        public String callGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestableEnumClassFactory();
    }

    private static Stream<Arguments> provideMixedScenarios() {
        return Stream.of(// Enum.name present, non‑null, should win over "name"
        Arguments.of("When the JsonObject contains the key \"Enum.name\" with a non‑null value, getEnumName should return that value and ignore the \"name\" key.", createJsonObject("Enum.name", "STATUS_ACTIVE", "name", "STATUS_INACTIVE"), "STATUS_ACTIVE"), // Enum.name present but null -> fallback to name
        Arguments.of("When \"Enum.name\" exists but its value is null, the method should fall back to the \"name\" key and return its value.", createJsonObject("Enum.name", null, "name", "STATUS_INACTIVE"), "STATUS_INACTIVE"), // Only name present
        Arguments.of("When the JsonObject does not contain \"Enum.name\" at all, the method should retrieve and return the value of \"name\".", createJsonObject("name", "STATUS_INACTIVE"), "STATUS_INACTIVE"), // Neither key present
        Arguments.of("When neither \"Enum.name\" nor \"name\" are present, getEnumName should return null.", new JsonObject(), null), // Both keys present, Enum.name non‑null
        Arguments.of("When both keys exist but \"Enum.name\" has a non‑null value, the method must return that value regardless of the \"name\" entry.", createJsonObject("Enum.name", "STATUS_ACTIVE", "name", null), "STATUS_ACTIVE"));
    }

    private static Stream<Arguments> provideTypeHandlingScenarios() {
        return Stream.of(Arguments.of("When the value associated with \"Enum.name\" is not a String (e.g., an Integer), the cast to String fails and a ClassCastException is thrown.", createJsonObject("Enum.name", 123)), Arguments.of("When the value associated with \"name\" is not a String (e.g., a Boolean) and \"Enum.name\" is absent, the cast to String fails, causing a ClassCastException.", createJsonObject("name", true)), Arguments.of("Even if \"name\" holds a valid String, a non‑String value for \"Enum.name\" triggers a ClassCastException before any fallback logic is evaluated.", createJsonObject("Enum.name", 456, "name", "STATUS_INACTIVE")));
    }

    private static Stream<Arguments> provideEdgeStringScenarios() {
        return Stream.of(Arguments.of("When \"Enum.name\" is present with an empty string, the method should return that empty string, ignoring the non‑null \"name\" entry.", createJsonObject("Enum.name", "", "name", "STATUS_INACTIVE"), ""), Arguments.of("When \"Enum.name\" contains only whitespace, it is still a non‑null String and must be returned as‑is.", createJsonObject("Enum.name", "   ", "name", "STATUS_INACTIVE"), "   "), Arguments.of("When both keys exist and \"Enum.name\" is non‑null, the method returns it even if \"name\" is an empty string.", createJsonObject("Enum.name", "STATUS_ACTIVE", "name", ""), "STATUS_ACTIVE"), Arguments.of("If the JsonObject contains unrelated keys but neither \"Enum.name\" nor \"name\", the method should return null.", createJsonObject("otherKey", "value"), null));
    }

    /**
     * Utility to create a {@link JsonObject} from an even number of arguments
     * representing key/value pairs. Allows {@code null} values.
     */
    private static JsonObject createJsonObject(Object... keyValues) {
        JsonObject json = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            String key = (String) keyValues[i];
            Object value = keyValues[i + 1];
            json.put(key, value);
        }
        return json;
    }

    @Test
    void getEnumName_returnsEnumNameWhenPresent() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("Enum.name", "MY_ENUM");
        json.put("name", "SHOULD_NOT_BE_USED");
        // WHEN
        String result = factory.callGetEnumName(json);
        // THEN
        assertEquals("MY_ENUM", result, "When the key \"Enum.name\" is present its value should be returned.");
    }

    @Test
    void getEnumName_fallsBackToNameWhenEnumNameMissing() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("name", "FALLBACK_ENUM");
        // WHEN
        String result = factory.callGetEnumName(json);
        // THEN
        assertEquals("FALLBACK_ENUM", result, "When \"Enum.name\" is absent the value of \"name\" should be returned.");
    }

    @Test
    void getEnumName_returnsNullWhenBothKeysMissing() {
        // GIVEN
        // empty object
        JsonObject json = new JsonObject();
        // WHEN
        String result = factory.callGetEnumName(json);
        // THEN
        assertNull(result, "When neither \"Enum.name\" nor \"name\" are present the method should return null.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMixedScenarios")
    void getEnumName_mixedScenarios(String description, JsonObject input, String expected) {
        // WHEN
        String result = factory.callGetEnumName(input);
        // THEN
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTypeHandlingScenarios")
    void getEnumName_typeHandling(String description, JsonObject input) {
        // THEN
        assertThrows(ClassCastException.class, () -> factory.callGetEnumName(input), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeStringScenarios")
    void getEnumName_edgeStringValues(String description, JsonObject input, String expected) {
        // WHEN
        String result = factory.callGetEnumName(input);
        // THEN
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void getEnumName_nullJsonObject_throwsNullPointerException() {
        // THEN
        assertThrows(NullPointerException.class, () -> factory.callGetEnumName(null), "Passing a null JsonObject leads to a NullPointerException when attempting to call get on it.");
    }
}
