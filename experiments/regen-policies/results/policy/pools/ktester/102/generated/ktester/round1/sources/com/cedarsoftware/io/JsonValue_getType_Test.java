package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.WildcardType;

@ExtendWith(MockitoExtension.class)
class JsonValue_getType_Test {

    private JsonValueImpl jsonValue;

    /**
     * Simple concrete subclass of the abstract {@link JsonValue}.
     */
    private static class JsonValueImpl extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Simple {@link WildcardType} implementation used only for testing purposes.
     */
    private static final class SimpleWildcard implements WildcardType {

        private final Type[] upper;

        private final Type[] lower;

        SimpleWildcard(Type... upper) {
            this.upper = upper.clone();
            this.lower = new Type[0];
        }

        @Override
        public Type[] getUpperBounds() {
            return upper.clone();
        }

        @Override
        public Type[] getLowerBounds() {
            return lower.clone();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new JsonValueImpl();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        jsonValue = null;
    }

    private static Stream<Class<?>> primitiveTypesProvider() {
        return Stream.of(int.class, boolean.class, byte.class, short.class, long.class, float.class, double.class, char.class);
    }

    private static Stream<Class<?>> arrayTypesProvider() {
        return Stream.of(String[].class, int[][].class, double[].class, Object[][].class);
    }

    @Test
    @DisplayName("getType() returns null when no type has been set")
    void getTypeReturnsNullByDefault() {
        // GIVEN: a freshly created JsonValueImpl (set up in @BeforeEach)
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertNull(result, "Expected getType() to return null when no type is set");
    }

    @Test
    @DisplayName("getType() returns the exact Type that was set via setType")
    void getTypeReturnsSetType() {
        // GIVEN
        Type expected = String.class;
        jsonValue.setType(expected);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertSame(expected, actual, "getType() should return the same Type instance that was set");
    }

    @Test
    @DisplayName("getType() works with a generic type (e.g., List<String>)")
    void getTypeWorksWithGenericType() {
        // GIVEN
        // Use a concrete generic type via an anonymous subclass of java.util.ArrayList
        Type genericType = new java.util.ArrayList<String>() {
        }.getClass().getGenericSuperclass();
        jsonValue.setType(genericType);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertEquals(genericType, result, "getType() should correctly return a generic Type");
    }

    @Test
    @DisplayName("Explicit null type via setType(null) results in getType() returning null")
    void setNullTypeResultsInNull() {
        // GIVEN
        jsonValue.setType(null);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertNull(result, "Setting a null type should be reflected by getType()");
    }

    @ParameterizedTest(name = "{index} => primitive={0}")
    @MethodSource("primitiveTypesProvider")
    @DisplayName("Primitive type handling")
    void primitiveTypeHandling(Class<?> primitiveClass) {
        // GIVEN
        jsonValue.setType(primitiveClass);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(primitiveClass, result, () -> "Expected primitive type " + primitiveClass + " to be returned unchanged");
    }

    @ParameterizedTest(name = "{index} => arrayType={0}")
    @MethodSource("arrayTypesProvider")
    @DisplayName("Array type handling")
    void arrayTypeHandling(Class<?> arrayClass) {
        // GIVEN
        jsonValue.setType(arrayClass);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(arrayClass, result, () -> "Expected array type " + arrayClass + " to be returned unchanged");
    }

    @Test
    @DisplayName("Idempotent behavior after unrelated mutations (setId, setFinished)")
    void typeUnchangedAfterOtherMutations() {
        // GIVEN
        jsonValue.setType(Boolean.class);
        jsonValue.setId(123L);
        jsonValue.setFinished();
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(Boolean.class, result, "The type should remain Boolean.class after setId and setFinished calls");
    }

    @Test
    @DisplayName("Wildcard generic type is preserved")
    void wildcardGenericTypePreserved() {
        // GIVEN
        // ? extends Number
        Type wildcard = new SimpleWildcard(Number.class);
        jsonValue.setType(wildcard);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(wildcard, result, "Wildcard type should be stored and returned without alteration");
    }

    @Test
    @DisplayName("Nested parameterized type is stored verbatim")
    void nestedParameterizedTypeStored() {
        // GIVEN
        // Build List<Integer> first
        Type listOfInteger = new java.util.ArrayList<Integer>() {
        }.getClass().getGenericSuperclass();
        // Build Map<String, List<Integer>>
        Type mapType = new java.util.HashMap<String, List<Integer>>() {
        }.getClass().getGenericSuperclass();
        jsonValue.setType(mapType);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(mapType, result, "Complex generic type should be stored and returned unchanged");
    }

    @Test
    @DisplayName("Type after clear() returns null")
    void typeAfterClearReturnsNull() {
        // GIVEN
        jsonValue.setType(Double.class);
        // resets internal state
        jsonValue.clear();
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertNull(result, "After clear(), getType() must return null");
    }

    @Test
    @DisplayName("Type after setting reference id remains unchanged")
    void typeAfterSetReferenceIdUnchanged() {
        // GIVEN
        jsonValue.setType(Character.class);
        jsonValue.setReferenceId(99L);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(Character.class, result, "Setting a reference id must not affect the stored type");
    }

    @Test
    @DisplayName("Type after setting target object remains unchanged")
    void typeAfterSetTargetUnchanged() {
        // GIVEN
        jsonValue.setType(Date.class);
        jsonValue.setTarget(new Date());
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(Date.class, result, "Setting a target object must not affect the stored type");
    }

    @Test
    @DisplayName("Type after setFinishedTarget() remains unchanged")
    void typeAfterSetFinishedTargetUnchanged() {
        // GIVEN
        jsonValue.setType(BigDecimal.class);
        jsonValue.setFinishedTarget(new BigDecimal("123.45"), true);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(BigDecimal.class, result, "setFinishedTarget must not modify the stored type");
    }

    @Test
    @DisplayName("Type after assigning a negative id remains unchanged")
    void typeAfterNegativeIdUnchanged() {
        // GIVEN
        jsonValue.setType(Long.class);
        jsonValue.setId(-42L);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(Long.class, result, "Negative id assignment must not affect the stored type");
    }
}
