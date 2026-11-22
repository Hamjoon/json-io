package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_getEnumName_Test {

    private TestableEnumClassFactory factory;

    /**
     * A concrete subclass that exposes the protected method for testing.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {

        String callGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestableEnumClassFactory();
    }

    /* -------------------------------------------------------------
     * Data provider for the parameterised test.
     * ------------------------------------------------------------- */
    static Stream<Arguments> enumNameProvider() {
        // Helper to build a JsonObject from a simple Map<String,Object>.
        java.util.function.Function<Map<String, Object>, JsonObject> mapToJson = map -> {
            JsonObject jo = new JsonObject();
            map.forEach(jo::put);
            return jo;
        };
        // 1. Both keys present, Enum.name non‑null → Enum.name wins
        JsonObject case1 = mapToJson.apply(Map.of("Enum.name", "FIRST", "name", "SECOND"));
        // 2. Enum.name present but null → fallback to name
        JsonObject case2 = mapToJson.apply(Map.of("Enum.name", null, "name", "SECOND"));
        // 3. Only name present
        JsonObject case3 = mapToJson.apply(Map.of("name", "ONLY_NAME"));
        // 4. Neither key present → null
        JsonObject case4 = mapToJson.apply(Collections.emptyMap());
        // 5. Both keys null → null
        JsonObject case5 = mapToJson.apply(Map.of("Enum.name", null, "name", null));
        // 6. Enum.name non‑null, name null → Enum.name wins
        JsonObject case6 = mapToJson.apply(Map.of("Enum.name", "FIRST", "name", null));
        // 7. Enum.name empty string → empty string (still non‑null)
        JsonObject case7 = mapToJson.apply(Map.of("Enum.name", "", "name", "SECOND"));
        // 8. Enum.name non‑String (Integer) → ClassCastException
        JsonObject case8 = mapToJson.apply(Map.of("Enum.name", 123, "name", "SECOND"));
        // 9. Enum.name valid, name non‑String (Integer) → Enum.name wins, no exception
        JsonObject case9 = mapToJson.apply(Map.of("Enum.name", "FIRST", "name", 456));
        // 10. JsonObject argument itself is null → NullPointerException
        JsonObject case10 = null;
        // 11. Both keys null, extra unrelated key → null
        JsonObject case11 = mapToJson.apply(Map.of("Enum.name", null, "name", null, "extra", "value"));
        // 12. Enum.name nested JsonObject → ClassCastException
        JsonObject nested = mapToJson.apply(Map.of("inner", "value"));
        JsonObject case12 = mapToJson.apply(Map.of("Enum.name", nested, "name", "SECOND"));
        // 13. Enum.name null, name non‑String (Integer) → ClassCastException on fallback
        JsonObject case13 = mapToJson.apply(Map.of("Enum.name", null, "name", 123));
        // 14. Enum.name missing, name non‑String (Integer) → ClassCastException
        JsonObject case14 = mapToJson.apply(Map.of("name", 456));
        // 15. Enum.name List → ClassCastException
        JsonObject case15 = mapToJson.apply(Map.of("Enum.name", List.of("A", "B"), "name", "SECOND"));
        // 16. Mocked JsonObject that throws JsonIoException on get("Enum.name")
        JsonObject case16 = Mockito.mock(JsonObject.class);
        Mockito.when(case16.get("Enum.name")).thenThrow(new JsonIoException("mocked JsonIoException"));
        // The fallback get("name") should never be called, but we can stub it to avoid NPE.
        Mockito.when(case16.get("name")).thenReturn("SHOULD_NOT_BE_USED");
        return Stream.of(Arguments.of(case1, "FIRST", null, "Both keys are present and Enum.name is non‑null; returns Enum.name."), Arguments.of(case2, "SECOND", null, "Enum.name exists but is null; falls back to name."), Arguments.of(case3, "ONLY_NAME", null, "Enum.name missing; uses name."), Arguments.of(case4, null, null, "Neither Enum.name nor name present; returns null."), Arguments.of(case5, null, null, "Both keys exist but are null; returns null."), Arguments.of(case6, "FIRST", null, "Enum.name non‑null while name is null; returns Enum.name."), Arguments.of(case7, "", null, "Enum.name empty string (still non‑null); returns empty string."), Arguments.of(case8, null, ClassCastException.class, "Enum.name holds an Integer; casting to String triggers ClassCastException."), Arguments.of(case9, "FIRST", null, "Enum.name valid String; name non‑String ignored."), Arguments.of(case10, null, NullPointerException.class, "JsonObject argument is null; should throw NullPointerException."), Arguments.of(case11, null, null, "Both Enum.name and name null with extra key; returns null."), Arguments.of(case12, null, ClassCastException.class, "Enum.name contains nested JsonObject; casting fails."), Arguments.of(case13, null, ClassCastException.class, "Enum.name null, fallback name is Integer; ClassCastException."), Arguments.of(case14, null, ClassCastException.class, "Enum.name missing, name is Integer; ClassCastException."), Arguments.of(case15, null, ClassCastException.class, "Enum.name holds a List; casting fails."), Arguments.of(case16, null, JsonIoException.class, "Mocked JsonObject throws JsonIoException when Enum.name accessed."));
    }

    @Test
    void getEnumName_usesEnumNameKeyWhenPresent() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "FIRST_ENUM");
        // should be ignored
        json.put("name", "SECOND_ENUM");
        String result = factory.callGetEnumName(json);
        assertEquals("FIRST_ENUM", result, "Should return the value of \"Enum.name\" when it exists");
    }

    @Test
    void getEnumName_fallsBackToNameWhenEnumNameMissing() {
        JsonObject json = new JsonObject();
        json.put("name", "ONLY_NAME");
        String result = factory.callGetEnumName(json);
        assertEquals("ONLY_NAME", result, "Should return the value of \"name\" when \"Enum.name\" is absent");
    }

    @Test
    void getEnumName_fallsBackToNameWhenEnumNameIsNull() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", null);
        json.put("name", "FALLBACK_NAME");
        String result = factory.callGetEnumName(json);
        assertEquals("FALLBACK_NAME", result, "Should fall back to \"name\" when \"Enum.name\" is null");
    }

    @Test
    void getEnumName_returnsNullWhenBothKeysMissing() {
        // empty object
        JsonObject json = new JsonObject();
        String result = factory.callGetEnumName(json);
        assertNull(result, "Should return null when neither \"Enum.name\" nor \"name\" are present");
    }

    /* -------------------------------------------------------------
     * Parameterised test covering the whole JSON matrix.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("enumNameProvider")
    void getEnumName_various(JsonObject json, Object expectedResult, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expect an exception – the exact type matters.
            Throwable thrown = assertThrows(expectedException, () -> factory.callGetEnumName(json), description);
            // For JsonIoException we also verify the message is propagated.
            if (thrown instanceof JsonIoException) {
                assertTrue(thrown.getMessage().contains("mocked"), "Exception message should contain the mock hint");
            }
        } else {
            // Normal execution – we expect a String (or null) result.
            String actual = factory.callGetEnumName(json);
            assertEquals(expectedResult, actual, description);
        }
    }
}
