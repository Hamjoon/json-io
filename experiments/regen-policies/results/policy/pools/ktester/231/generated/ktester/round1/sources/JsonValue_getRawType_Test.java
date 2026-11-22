package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;

@ExtendWith(MockitoExtension.class)
class JsonValue_getRawType_Test {

    /**
     * Field used only to obtain a {@link java.lang.reflect.ParameterizedType} for List<String>.
     */
    @SuppressWarnings("unused")
    private List<String> dummyListField;

    private TestJsonValue jsonValue;

    @SuppressWarnings("unused")
    private List<String>[] // GenericArrayType List<String>[]
    genericArrayField;

    @SuppressWarnings("unused")
    private List<? extends Number> // WildcardType ? extends Number
    wildcardField;

    /**
     * Simple concrete implementation JsonValue_getRawType_Testthe abstract {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Generic holder used to obtain unresolved TypeVariable, ParameterizedType and GenericArrayType.
     */
    private static class GenericHolder<T> {

        // ParameterizedType with TypeVariable argument
        List<T> unresolvedList;

        // GenericArrayType with component TypeVariable
        List<T>[] unresolvedArray;
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        jsonValue = null;
    }

    @Test
    void getRawType_returnsClassWhenTypeIsClass() {
        // GIVEN
        jsonValue.setType(String.class);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertEquals(String.class, raw, "Raw type should be the class that was set");
    }

    @Test
    void getRawType_returnsRawClassWhenTypeIsParameterized() throws NoSuchFieldException {
        // GIVEN
        // Obtain the generic type JsonValue_getRawType_Testthe field 'dummyListField' which is List<String>
        Field field = JsonValue_getRawType_Test.class.getDeclaredField("dummyListField");
        // this is a ParameterizedType
        Type genericType = field.getGenericType();
        jsonValue.setType(genericType);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertEquals(List.class, raw, "Raw type JsonValue_getRawType_Testa ParameterizedType List<String> should be List.class");
    }

    @Test
    void getRawType_returnsNullWhenTypeIsNull() {
        // GIVEN
        jsonValue.setType(null);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertNull(raw, "Raw type should be null when the internal type is null");
    }

    @Test
    void getRawType_returnsRawClassWhenWildcardType() throws Exception {
        // GIVEN: a field with type List<? extends Number>
        Field field = JsonValue_getRawType_Test.class.getDeclaredField("wildcardField");
        ParameterizedType pt = (ParameterizedType) field.getGenericType();
        WildcardType wildcard = (WildcardType) pt.getActualTypeArguments()[0];
        jsonValue.setType(wildcard);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertEquals(Number.class, raw, "Wildcard upper bound ? extends Number should resolve to Number.class");
    }

    @Test
    void getRawType_returnsArrayClassWhenGenericArrayType() throws Exception {
        // GIVEN: a field of type List<String>[]
        Field field = JsonValue_getRawType_Test.class.getDeclaredField("genericArrayField");
        // GenericArrayType
        Type genericArray = field.getGenericType();
        jsonValue.setType(genericArray);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertTrue(raw.isArray(), "Result should be an array class");
        assertEquals(List.class, raw.getComponentType(), "Component type of the array should be List.class");
    }

    @Test
    void getRawType_returnsObjectClassWhenTypeVariable() {
        // GIVEN: a TypeVariable from a generic class (no explicit bound)
        TypeVariable<Class<GenericHolder>> typeVar = GenericHolder.class.getTypeParameters()[0];
        jsonValue.setType(typeVar);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertEquals(Object.class, raw, "Unbound TypeVariable should fall back to Object.class");
    }

    @Test
    void getRawType_returnsPrimitiveClassWhenPrimitiveType() {
        // GIVEN: primitive int.class
        jsonValue.setType(int.class);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertEquals(int.class, raw, "Primitive type int.class should be returned unchanged");
    }

    @Test
    void getRawType_throwsIllegalArgumentExceptionForUnresolvedParameterizedType() throws Exception {
        // GIVEN: a field List<T> where T is an unresolved TypeVariable
        Field field = GenericHolder.class.getDeclaredField("unresolvedList");
        // ParameterizedType List<T>
        Type generic = field.getGenericType();
        jsonValue.setType(generic);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> jsonValue.getRawType(), "Unresolved ParameterizedType should cause IllegalArgumentException");
    }

    @Test
    void getRawType_throwsIllegalArgumentExceptionForUnresolvedGenericArrayType() throws Exception {
        // GIVEN: a field List<T>[] where T is an unresolved TypeVariable
        Field field = GenericHolder.class.getDeclaredField("unresolvedArray");
        // GenericArrayType List<T>[]
        Type generic = field.getGenericType();
        jsonValue.setType(generic);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> jsonValue.getRawType(), "Unresolved GenericArrayType should cause IllegalArgumentException");
    }

    @Test
    void getRawType_propagatesRuntimeExceptionFromMalformedTypeImplementation() {
        // GIVEN: a custom Type implementation that throws RuntimeException from getTypeName()
        Type malformed = new Type() {

            @Override
            public String getTypeName() {
                throw new RuntimeException("malformed type");
            }

            @Override
            public String toString() {
                return "MalformedType";
            }
        };
        jsonValue.setType(malformed);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonValue.getRawType(), "The original RuntimeException should propagate");
        assertEquals("malformed type", ex.getMessage());
    }

    /**
     * NOTE: The original JSON specification mentions a "strict mode" where a null internal
     * type should cause a NullPointerException. The current {@code JsonValue} implementation
     * simply returns {@code null} for a null type, and there is no public API to enable such a
     * strict mode. This test documents the expected behaviour under the existing implementation.
     */
    @Test
    void getRawType_returnsNullWhenTypeIsNull_evenInStrictScenario() {
        // GIVEN
        jsonValue.setType(null);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertNull(raw, "Current implementation returns null for a null internal type");
    }
}
