package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class JsonValue_getJavaTypeName_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract members of JsonValue are already implemented in the
        // parent class (e.g., clear(), getCol(), etc.), so no further overrides are needed.
    }

    class CustomClass {
    }

    /**
     * Static inner class used for the “static inner class” test case.
     */
    private static class InnerTestClass extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Subclass that deliberately throws {@link IllegalStateException} from {@code getJavaType()}.
     */
    private static class IllegalStateThrowingJsonValue extends TestJsonValue {

        @Override
        public Class<?> getJavaType() {
            throw new IllegalStateException("forced");
        }
    }

    /**
     * Subclass that deliberately throws {@link NullPointerException} from {@code getJavaType()}.
     */
    private static class NullPointerThrowingJsonValue extends TestJsonValue {

        @Override
        public Class<?> getJavaType() {
            throw new NullPointerException("forced");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        jsonValue = null;
    }

    /**
     * Provides a stream of {@code (Class<?>, expectedName)} pairs covering
     * primitive, wrapper, array, static inner class and anonymous subclass cases.
     */
    private static Stream<Arguments> nonNullJavaTypeProvider() {
        // Anonymous subclass of JsonValue – the class name contains a "$1" suffix.
        Class<?> anonymousClass = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }
        }.getClass();
        return Stream.of(arguments(String.class, String.class.getName()), arguments(int.class, "int"), arguments(Integer.class, Integer.class.getName()), arguments(int[].class, "[I"), arguments(String[].class, "[Ljava.lang.String;"), arguments(InnerTestClass.class, InnerTestClass.class.getName()), arguments(anonymousClass, anonymousClass.getName()));
    }

    @Test
    @DisplayName("getJavaTypeName() returns null when javaType is not set")
    void returnsNullWhenJavaTypeIsNull() {
        // Given: a JsonValue whose javaType field is still null (default state)
        // When
        String result = jsonValue.getJavaTypeName();
        // Then
        assertNull(result, "Expected null when javaType has not been defined");
    }

    @Test
    @DisplayName("getJavaTypeName() returns the fully‑qualified class name when javaType is set")
    void returnsClassNameWhenJavaTypeIsSet() {
        // Given
        // javaType = java.lang.String
        jsonValue.setJavaType(String.class);
        // When
        String result = jsonValue.getJavaTypeName();
        // Then
        assertEquals(String.class.getName(), result, "Expected the fully‑qualified name of the class set via setJavaType");
    }

    @Test
    @DisplayName("getJavaTypeName() works with primitive wrapper types")
    void worksWithPrimitiveWrapper() {
        // Given
        jsonValue.setJavaType(Integer.class);
        // When
        String result = jsonValue.getJavaTypeName();
        // Then
        assertEquals(Integer.class.getName(), result);
    }

    @Test
    @DisplayName("getJavaTypeName() works with custom user‑defined class")
    void worksWithCustomClass() {
        // Given
        class CustomClass {
        }
        jsonValue.setJavaType(CustomClass.class);
        // When
        String result = jsonValue.getJavaTypeName();
        // Then
        assertEquals(CustomClass.class.getName(), result);
    }

    @ParameterizedTest(name = "[{index}] javaType={0} → expected={1}")
    @MethodSource("nonNullJavaTypeProvider")
    @DisplayName("getJavaTypeName() returns the correct name for various non‑null javaType values")
    void getJavaTypeNameReturnsCorrectName(Class<?> javaType, String expectedName) {
        // Given
        jsonValue.setJavaType(javaType);
        // When
        String actual = jsonValue.getJavaTypeName();
        // Then
        assertEquals(expectedName, actual, () -> "Unexpected name for javaType " + javaType);
    }

    @Test
    @DisplayName("getJavaTypeName() propagates IllegalStateException thrown by getJavaType()")
    void getJavaTypeNamePropagatesIllegalStateException() {
        // Given a subclass that throws IllegalStateException from getJavaType()
        JsonValue throwing = new IllegalStateThrowingJsonValue();
        // When / Then
        assertThrows(IllegalStateException.class, throwing::getJavaTypeName, "IllegalStateException should propagate unchanged");
    }

    @Test
    @DisplayName("getJavaTypeName() propagates NullPointerException thrown by getJavaType()")
    void getJavaTypeNamePropagatesNullPointerException() {
        // Given a subclass that throws NullPointerException from getJavaType()
        JsonValue throwing = new NullPointerThrowingJsonValue();
        // When / Then
        assertThrows(NullPointerException.class, throwing::getJavaTypeName, "NullPointerException should propagate unchanged");
    }
}
