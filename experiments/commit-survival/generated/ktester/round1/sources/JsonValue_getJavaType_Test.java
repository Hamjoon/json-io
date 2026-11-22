package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_getJavaType_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract methods are not needed for these tests,
        // but they must be present to satisfy the compiler.
        // They can remain as default (no‑op) implementations.
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required.
        jsonValue = null;
    }

    private static Stream<Arguments> getJavaTypeCases() {
        return Stream.of(// 1. javaType null, hintType String.class → String.class
        Arguments.of((Consumer<TestJsonValue>) v -> v.setHintType(String.class), String.class, "javaType is null, hintType is set to String.class"), // 2. javaType Integer.class, hintType null → Integer.class
        Arguments.of((Consumer<TestJsonValue>) v -> v.setJavaType(Integer.class), Integer.class, "javaType is set to Integer.class, hintType is null"), // 3. javaType List.class, hintType Map.class → List.class
        Arguments.of((Consumer<TestJsonValue>) v -> {
            v.setJavaType(List.class);
            v.setHintType(Map.class);
        }, List.class, "Both javaType (List.class) and hintType (Map.class) are set; javaType takes precedence"), // 4. both null → null
        Arguments.of((Consumer<TestJsonValue>) v -> {
        }, /* no mutation */
        null, "Neither javaType nor hintType is set"), // 5. hintType LocalDate, then javaType LocalDate → LocalDate.class
        Arguments.of((Consumer<TestJsonValue>) v -> {
            v.setHintType(LocalDate.class);
            v.setJavaType(LocalDate.class);
        }, LocalDate.class, "hintType set to LocalDate, then javaType set to same LocalDate"), // 6. javaType BigDecimal, hintType changed to Double → BigDecimal.class
        Arguments.of((Consumer<TestJsonValue>) v -> {
            v.setJavaType(BigDecimal.class);
            v.setHintType(Double.class);
        }, BigDecimal.class, "javaType is BigDecimal, hintType later changed to Double; javaType should win"));
    }

    private static Stream<Arguments> getJavaTypeAdditionalCases() {
        return Stream.of(// 1. javaType primitive int.class → int.class
        Arguments.of((Consumer<TestJsonValue>) v -> v.setJavaType(int.class), int.class, "javaType set to primitive int.class"), // 2. hintType primitive double.class, javaType null → double.class
        Arguments.of((Consumer<TestJsonValue>) v -> v.setHintType(double.class), double.class, "hintType set to primitive double.class while javaType is null"), // 3. javaType array String[].class → String[].class
        Arguments.of((Consumer<TestJsonValue>) v -> v.setJavaType(String[].class), String[].class, "javaType set to an array class String[].class"), // 4. javaType Integer → cleared → hintType Long → Long.class
        Arguments.of((Consumer<TestJsonValue>) v -> {
            v.setJavaType(Integer.class);
            v.setJavaType(null);
            v.setHintType(Long.class);
        }, // clear javaType
        Long.class, "javaType cleared after being set, then hintType set to Long.class"), // 5. both null then hintType Object.class → Object.class
        Arguments.of((Consumer<TestJsonValue>) v -> v.setHintType(Object.class), Object.class, "Initially both null; hintType later set to Object.class"));
    }

    @Test
    @DisplayName("getJavaType returns hintType when javaType is null")
    void returnsHintWhenJavaTypeIsNull() {
        // given
        Class<?> hint = String.class;
        jsonValue.setHintType(hint);
        // javaType remains null
        // when
        Class<?> result = jsonValue.getJavaType();
        // then
        assertSame(hint, result, "When javaType is null, getJavaType() should return the hintType");
    }

    @Test
    @DisplayName("getJavaType returns javaType when it is set, ignoring hintType")
    void returnsJavaTypeWhenSet() {
        // given
        Class<?> javaType = Integer.class;
        Class<?> hint = Double.class;
        jsonValue.setJavaType(javaType);
        jsonValue.setHintType(hint);
        // when
        Class<?> result = jsonValue.getJavaType();
        // then
        assertSame(javaType, result, "When javaType is set, getJavaType() must return it even if hintType is also set");
    }

    @Test
    @DisplayName("getJavaType returns null when both javaType and hintType are null")
    void returnsNullWhenBothUnset() {
        // given
        // Neither javaType nor hintType is set (both are null by default)
        // when
        Class<?> result = jsonValue.getJavaType();
        // then
        assertNull(result, "When both javaType and hintType are null, getJavaType() should return null");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("getJavaTypeCases")
    @DisplayName("getJavaType – original scenarios")
    void testGetJavaTypeOriginal(Consumer<TestJsonValue> setup, Class<?> expected, String description) {
        // Apply the scenario‑specific configuration.
        setup.accept(jsonValue);
        // Exercise the method under test.
        Class<?> result = jsonValue.getJavaType();
        // Verify the outcome.
        assertSame(expected, result, () -> "Scenario failed: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("getJavaTypeAdditionalCases")
    @DisplayName("getJavaType – additional edge cases")
    void testGetJavaTypeAdditional(Consumer<TestJsonValue> setup, Class<?> expected, String description) {
        setup.accept(jsonValue);
        Class<?> result = jsonValue.getJavaType();
        assertSame(expected, result, () -> "Additional scenario failed: " + description);
    }
}
