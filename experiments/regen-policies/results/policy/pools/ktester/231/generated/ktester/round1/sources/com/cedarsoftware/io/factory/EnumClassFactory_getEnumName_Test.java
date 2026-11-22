package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_getEnumName_Test {

    private TestableEnumClassFactory factory;

    @Mock
    private JsonObject jsonObjectMock;

    /**
     * Test‑only subclass that makes the protected method public.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {

        public String callGetEnumName(JsonObject obj) {
            return super.getEnumName(obj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestableEnumClassFactory();
    }

    /**
     * Supplies a stream of arguments that model every scenario described in the
     * supplied JSON test cases.
     */
    private static Stream<Arguments> provideEnumNameCases() {
        return Stream.of(// 1. Only Enum.name present
        Arguments.of("When the JsonObject contains only the key \"Enum.name\", the method should return its value.", mockJsonObject(mapOf("Enum.name", "STATUS_ACTIVE")), "STATUS_ACTIVE", null), // 2. Only name present
        Arguments.of("When the JsonObject lacks \"Enum.name\" but contains \"name\", the method should return the \"name\" value.", mockJsonObject(mapOf("name", "STATUS_INACTIVE")), "STATUS_INACTIVE", null), // 3. Both present – Enum.name wins
        Arguments.of("When both \"Enum.name\" and \"name\" are present, the method must prefer \"Enum.name\".", mockJsonObject(mapOf("Enum.name", "STATUS_PENDING", "name", "SHOULD_BE_IGNORED")), "STATUS_PENDING", null), // 4. Neither key present → null
        Arguments.of("When neither key is present, the method should return null.", mockJsonObject(Collections.emptyMap()), null, null), // 5. Enum.name non‑String → ClassCastException
        Arguments.of("If the value associated with \"Enum.name\" is not a String, the cast fails and a ClassCastException is thrown.", mockJsonObject(mapOf("Enum.name", 12345)), null, ClassCastException.class), // 6. name non‑String → ClassCastException
        Arguments.of("When the JsonObject contains only the key \"name\" with a non‑String value, the cast to String fails and a ClassCastException is thrown.", mockJsonObject(mapOf("name", 9876)), null, ClassCastException.class), // 7. Enum.name null, name valid → fallback
        Arguments.of("When \"Enum.name\" is present but its value is null, the method should fall back to the \"name\" key and return its String value.", mockJsonObject(mapOf("Enum.name", null, "name", "STATUS_ARCHIVED")), "STATUS_ARCHIVED", null), // 8. Both null → null
        Arguments.of("Both \"Enum.name\" and \"name\" are present with null values; the method should return null.", mockJsonObject(mapOf("Enum.name", null, "name", null)), null, null), // 9. name empty string → empty string
        Arguments.of("When the JsonObject contains the key \"name\" with an empty string, the method should return the empty string.", mockJsonObject(mapOf("name", "")), "", null), // 10. Enum.name empty string, name present → empty string (Enum.name wins)
        Arguments.of("When both keys are present and \"Enum.name\" holds an empty string, the method prefers it over \"name\" and returns the empty string.", mockJsonObject(mapOf("Enum.name", "", "name", "SHOULD_BE_IGNORED")), "", null), // 11. Enum.name non‑String int, name valid → ClassCastException
        Arguments.of("If \"Enum.name\" is present with a non‑String value (even when \"name\" is a valid String), the cast to String occurs first and throws a ClassCastException.", mockJsonObject(mapOf("Enum.name", 0, "name", "FALLBACK")), null, ClassCastException.class), // 12. Enum.name null, name Boolean → ClassCastException
        Arguments.of("When \"Enum.name\" is null and the fallback key \"name\" holds a Boolean, the second cast to String fails, causing a ClassCastException.", mockJsonObject(mapOf("Enum.name", null, "name", false)), null, ClassCastException.class), // 13. name is a Map (JSON object) → ClassCastException
        Arguments.of("When \"Enum.name\" is absent and \"name\" contains a JSON object (mapped to a Map), casting to String throws a ClassCastException.", mockJsonObject(mapOf("name", Collections.singletonMap("inner", "value"))), null, ClassCastException.class), // 14. Unrelated keys + Enum.name present → Enum.name wins
        Arguments.of("The method should ignore unrelated keys and correctly return the value associated with \"Enum.name\".", mockJsonObject(mapOf("someOtherKey", "value", "Enum.name", "STATUS_OK")), "STATUS_OK", null), // 15. Enum.name Boolean → ClassCastException
        Arguments.of("When \"Enum.name\" is present with a Boolean value, casting to String fails and a ClassCastException is thrown.", mockJsonObject(mapOf("Enum.name", true)), null, ClassCastException.class), // 16. Enum.name Double → ClassCastException
        Arguments.of("When \"Enum.name\" is present with a floating‑point number, the cast to String fails, resulting in a ClassCastException.", mockJsonObject(mapOf("Enum.name", 3.14)), null, ClassCastException.class));
    }

    /**
     * Helper that creates a {@link JsonObject} mock whose {@code get(String)} method
     * returns the supplied values. Any key not present in the map returns {@code null}.
     */
    private static JsonObject mockJsonObject(Map<String, Object> values) {
        JsonObject mock = mock(JsonObject.class);
        // Default answer – return the value from the map (or null)
        when(mock.get(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return values.get(key);
        });
        // Explicit stubs for each key – they override the generic answer
        values.forEach((k, v) -> when(mock.get(k)).thenReturn(v));
        return mock;
    }

    /**
     * Small utility to build a mutable map in a concise way.
     */
    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put(String.valueOf(keyVals[i]), keyVals[i + 1]);
        }
        return map;
    }

    @Test
    void getEnumName_returnsEnumNameWhenPresent() {
        // given
        when(jsonObjectMock.get("Enum.name")).thenReturn("SOME_ENUM");
        when(jsonObjectMock.get("name")).thenReturn("fallback");
        // when
        String result = factory.callGetEnumName(jsonObjectMock);
        // then
        assertEquals("SOME_ENUM", result, "The method should return the value associated with the key \"Enum.name\" when it is present.");
        // Verify that the fallback key is never consulted.
        verify(jsonObjectMock, never()).get("name");
    }

    @Test
    void getEnumName_returnsNameWhenEnumNameIsMissing() {
        // given
        when(jsonObjectMock.get("Enum.name")).thenReturn(null);
        when(jsonObjectMock.get("name")).thenReturn("fallbackName");
        // when
        String result = factory.callGetEnumName(jsonObjectMock);
        // then
        assertEquals("fallbackName", result, "When \"Enum.name\" is null the method should fall back to the value of \"name\".");
        verify(jsonObjectMock).get("Enum.name");
        verify(jsonObjectMock).get("name");
    }

    @Test
    void getEnumName_returnsNullWhenBothKeysAreMissing() {
        // given
        when(jsonObjectMock.get("Enum.name")).thenReturn(null);
        when(jsonObjectMock.get("name")).thenReturn(null);
        // when
        String result = factory.callGetEnumName(jsonObjectMock);
        // then
        assertNull(result, "If both keys are absent (or map to null) the method should return null.");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideEnumNameCases")
    void getEnumName_parameterised(String description, JsonObject jsonObj, String expectedResult, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception – the exact type is asserted.
            assertThrows(expectedException, () -> factory.callGetEnumName(jsonObj), description);
        } else {
            // Normal flow – compare the returned string (may be null).
            String actual = factory.callGetEnumName(jsonObj);
            assertEquals(expectedResult, actual, description);
        }
    }

    @Test
    void getEnumName_nullJsonObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> factory.callGetEnumName(null), "Passing a null JsonObject reference should result in a NullPointerException.");
    }
}
