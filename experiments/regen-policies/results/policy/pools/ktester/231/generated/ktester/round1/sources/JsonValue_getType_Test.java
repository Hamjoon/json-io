package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonValue_getType_Test {

    private TestJsonValue jsonValue;

    /**
     * Concrete implementation used in the tests.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract members of JsonValue are already implemented
        // (only isArray() is abstract).  All other behaviours are inherited.
    }

    /**
     * Simple custom class used for one of the test cases.
     */
    private static class MyCustomClass {
    }

    /**
     * Helper holder class to obtain generic reflective Types.
     */
    private static class GenericHolder {

        List<Integer> listOfInteger;

        Map<String, List<Integer>> mapStringToListInteger;

        List<String>[] arrayOfListString;

        List<? extends Number> wildcardExtendsNumber;
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC; not strictly required.
        jsonValue = null;
    }

    private static Stream<Arguments> simpleClassProvider() {
        return Stream.of(Arguments.of(String.class, "String.class"), Arguments.of(Integer.class, "Integer.class"), Arguments.of(Double.class, "Double.class"));
    }

    @Test
    void getType_returnsNullWhenNotSet() {
        // GIVEN: a freshly created JsonValue with no type assigned
        // (setup performed in @BeforeEach)
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertNull(result, "getType() should return null when no type has been set");
    }

    @Test
    void getType_returnsPreviouslySetType() {
        // GIVEN
        // any non‑null Type instance
        Type expected = List.class;
        jsonValue.setType(expected);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertNotNull(actual, "getType() should not return null after a type has been set");
        assertSame(expected, actual, "getType() should return the exact Type instance that was set");
    }

    @Test
    void getType_canBeOverwritten() {
        // GIVEN
        Type first = String.class;
        Type second = Integer.class;
        jsonValue.setType(first);
        assertSame(first, jsonValue.getType(), "Initial type should be stored");
        // WHEN
        jsonValue.setType(second);
        // THEN
        assertSame(second, jsonValue.getType(), "Subsequent call to setType should replace the previously stored type");
    }

    @Test
    void getType_returnsPrimitiveIntClass() {
        // GIVEN
        jsonValue.setType(int.class);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(int.class, result, "getType() must return the primitive int.class");
    }

    @Test
    void getType_returnsCustomClass() {
        // GIVEN
        jsonValue.setType(MyCustomClass.class);
        // WHEN
        Type result = jsonValue.getType();
        // THEN
        assertSame(MyCustomClass.class, result, "getType() must return the custom class type");
    }

    @Test
    void getType_returnsParameterizedListInteger() throws NoSuchFieldException {
        // GIVEN a ParameterizedType representing List<Integer>
        Field field = GenericHolder.class.getDeclaredField("listOfInteger");
        Type expected = field.getGenericType();
        jsonValue.setType(expected);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertTrue(actual instanceof ParameterizedType, "Returned type should be a ParameterizedType");
        assertSame(expected, actual, "Parameterized Type instance must be preserved exactly");
    }

    @Test
    void getType_returnsParameterizedMapStringToListInteger() throws NoSuchFieldException {
        // GIVEN a ParameterizedType representing Map<String, List<Integer>>
        Field field = GenericHolder.class.getDeclaredField("mapStringToListInteger");
        Type expected = field.getGenericType();
        jsonValue.setType(expected);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertTrue(actual instanceof ParameterizedType, "Returned type should be a ParameterizedType");
        assertSame(expected, actual, "Parameterized Type instance must be preserved exactly");
    }

    @Test
    void getType_returnsGenericArrayType() throws NoSuchFieldException {
        // GIVEN a GenericArrayType representing List<String>[]
        Field field = GenericHolder.class.getDeclaredField("arrayOfListString");
        // this is a GenericArrayType
        Type expected = field.getGenericType();
        jsonValue.setType(expected);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertTrue(actual instanceof GenericArrayType, "Returned type should be a GenericArrayType");
        assertSame(expected, actual, "GenericArrayType instance must be preserved exactly");
    }

    @Test
    void getType_returnsWildcardExtendsNumber() throws NoSuchFieldException {
        // GIVEN a WildcardType representing "? extends Number"
        Field field = GenericHolder.class.getDeclaredField("wildcardExtendsNumber");
        // The field type is ParameterizedType List<? extends Number>, we need the actual WildcardType
        ParameterizedType pType = (ParameterizedType) field.getGenericType();
        // ? extends Number
        Type wildcard = pType.getActualTypeArguments()[0];
        jsonValue.setType(wildcard);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertTrue(actual instanceof WildcardType, "Returned type should be a WildcardType");
        assertSame(wildcard, actual, "WildcardType instance must be preserved exactly");
    }

    @Test
    void getType_returnsNullAfterClear() {
        // GIVEN a type that has been set
        jsonValue.setType(String.class);
        assertNotNull(jsonValue.getType(), "Pre‑condition: type should be set");
        // WHEN clear() is invoked
        jsonValue.clear();
        // THEN
        assertNull(jsonValue.getType(), "After clear(), getType() must return null");
    }

    @Test
    void getType_unchangedAfterSetId() {
        // GIVEN a type set to String.class
        jsonValue.setType(String.class);
        Type before = jsonValue.getType();
        // WHEN setId is called
        jsonValue.setId(123L);
        // THEN
        assertSame(before, jsonValue.getType(), "Calling setId must not modify the stored type");
    }

    @Test
    void getType_unchangedAfterSetReferenceId() {
        // GIVEN a type set to String.class
        jsonValue.setType(String.class);
        Type before = jsonValue.getType();
        // WHEN setReferenceId is called
        jsonValue.setReferenceId(456L);
        // THEN
        assertSame(before, jsonValue.getType(), "Calling setReferenceId must not modify the stored type");
    }

    @Test
    void getType_unchangedAfterSetTarget() {
        // GIVEN a type set to String.class
        jsonValue.setType(String.class);
        Type before = jsonValue.getType();
        // WHEN setTarget is called
        jsonValue.setTarget(new Object());
        // THEN
        assertSame(before, jsonValue.getType(), "Calling setTarget must not modify the stored type");
    }

    @ParameterizedTest(name = "getType should return the exact class {1}")
    @MethodSource("simpleClassProvider")
    void getType_returnsExactClass(Type type, String description) {
        // GIVEN
        jsonValue.setType(type);
        // WHEN
        Type actual = jsonValue.getType();
        // THEN
        assertSame(type, actual, "Expected " + description);
    }
}