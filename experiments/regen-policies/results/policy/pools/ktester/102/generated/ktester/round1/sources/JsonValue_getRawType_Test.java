package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class JsonValue_getRawType_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of the abstract {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    private static class GenericHolder {

        List<String> list;

        List<String>[] listArray;

        Map<String, List<Integer>> map;

        String[] stringArray;
    }

    private static class WildcardUpperHolder {

        List<? extends Number> list;
    }

    private static class WildcardLowerHolder {

        List<? super Integer> list;
    }

    private static class TypeVariableHolder<T extends Number> {

        T value;
    }

    private static class UnboundTypeVariableHolder<T> {

        T value;
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        jsonValue = null;
    }

    /**
     * When the internal {@code type} is a plain {@link Class},
     * {@code getRawType()} should return that class.
     */
    @Test
    void getRawType_returnsClassWhenTypeIsClass() {
        // given
        jsonValue.setType(String.class);
        // when
        Class<?> raw = jsonValue.getRawType();
        // then
        assertEquals(String.class, raw, "Raw type should be the class that was set");
    }

    /**
     * When the internal {@code type} is a {@link java.lang.reflect.ParameterizedType},
     * {@code getRawType()} should return the raw class of that parameterized type.
     */
    @Test
    void getRawType_returnsRawClassWhenTypeIsParameterized() throws NoSuchFieldException {
        // given: obtain a ParameterizedType for List<String>
        Field field = GenericHolder.class.getDeclaredField("list");
        // this is a ParameterizedType
        Type paramType = field.getGenericType();
        jsonValue.setType(paramType);
        // when
        Class<?> raw = jsonValue.getRawType();
        // then
        assertEquals(List.class, raw, "Raw type should be the raw class of the ParameterizedType");
    }

    /**
     * When the internal {@code type} is {@code null},
     * {@code getRawType()} should return {@code null}.
     */
    @Test
    void getRawType_returnsNullWhenTypeIsNull() {
        // given
        jsonValue.setType(null);
        // when
        Class<?> raw = jsonValue.getRawType();
        // then
        assertNull(raw, "Raw type should be null when the underlying type is null");
    }

    @Test
    void getRawType_returnsRawClassWhenTypeIsGenericArrayOfParameterized() throws NoSuchFieldException {
        Field field = GenericHolder.class.getDeclaredField("listArray");
        // GenericArrayType List<String>[]
        jsonValue.setType(field.getGenericType());
        assertEquals(List[].class, jsonValue.getRawType(), "Raw type should be an array class whose component is the raw List class");
    }

    @Test
    void getRawType_returnsPrimitiveClassWhenTypeIsPrimitive() {
        jsonValue.setType(int.class);
        assertEquals(int.class, jsonValue.getRawType(), "Raw type should be the primitive class int");
    }

    @Test
    void getRawType_returnsArrayClassWhenTypeIsArrayClass() {
        jsonValue.setType(String[].class);
        assertEquals(String[].class, jsonValue.getRawType(), "Raw type should be the exact array class");
    }

    @Test
    void getRawType_returnsRawClassWhenParameterizedMap() throws NoSuchFieldException {
        Field field = GenericHolder.class.getDeclaredField("map");
        // ParameterizedType Map<String, List<Integer>>
        jsonValue.setType(field.getGenericType());
        assertEquals(Map.class, jsonValue.getRawType(), "Raw type should be the raw Map class");
    }

    @Test
    void getRawType_resolvesUpperBoundWildcardToRawClass() throws NoSuchFieldException {
        Field field = WildcardUpperHolder.class.getDeclaredField("list");
        // ? extends Number
        jsonValue.setType(((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0]);
        assertEquals(Number.class, jsonValue.getRawType(), "Wildcard upper bound should resolve to its upper bound class");
    }

    @Test
    void getRawType_resolvesTypeVariableBoundToRawClass() throws NoSuchFieldException {
        Field field = TypeVariableHolder.class.getDeclaredField("value");
        // TypeVariable T extends Number
        jsonValue.setType(field.getGenericType());
        assertEquals(Number.class, jsonValue.getRawType(), "TypeVariable with bound Number should resolve to Number.class");
    }

    @Test
    void getRawType_genericArrayWithTypeVariableComponentDefaultsToObjectArray() throws NoSuchFieldException {
        // Create a GenericArrayType whose component is a TypeVariable (unbound)
        Field field = UnboundTypeVariableHolder.class.getDeclaredField("value");
        TypeVariable<?> typeVar = (TypeVariable<?>) field.getGenericType();
        // Build a GenericArrayType manually via Proxy (simpler than reflection on a field)
        GenericArrayType genericArray = new GenericArrayType() {

            @Override
            public Type getGenericComponentType() {
                return typeVar;
            }
        };
        jsonValue.setType(genericArray);
        assertEquals(Object[].class, jsonValue.getRawType(), "GenericArrayType with unbound TypeVariable defaults to Object[]");
    }

    @Test
    void getRawType_throwsWhenTypeIsCustomImplementation() {
        Type custom = new Type() {

            @Override
            public String toString() {
                return "CustomType";
            }
        };
        jsonValue.setType(custom);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawType, "Unknown Type implementation should cause IllegalArgumentException");
    }

    @Test
    void getRawType_throwsWhenParameterizedTypeHasUnboundVariable() throws NoSuchFieldException {
        // Parameterized type List<T> where T is unbound
        Field field = UnboundTypeVariableHolder.class.getDeclaredField("value");
        TypeVariable<?> typeVar = (TypeVariable<?>) field.getGenericType();
        ParameterizedType param = new ParameterizedType() {

            @Override
            public Type[] getActualTypeArguments() {
                return new Type[] { typeVar };
            }

            @Override
            public Type getRawType() {
                return List.class;
            }

            @Override
            public Type getOwnerType() {
                return null;
            }
        };
        jsonValue.setType(param);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawType, "ParameterizedType with unbound type argument should cause IllegalArgumentException");
    }

    @Test
    void getRawType_throwsWhenGenericArrayHasUnboundVariableComponent() throws NoSuchFieldException {
        // Re‑use the GenericArrayType from earlier but with unbound TypeVariable component
        Field field = UnboundTypeVariableHolder.class.getDeclaredField("value");
        TypeVariable<?> typeVar = (TypeVariable<?>) field.getGenericType();
        GenericArrayType genericArray = new GenericArrayType() {

            @Override
            public Type getGenericComponentType() {
                return typeVar;
            }
        };
        jsonValue.setType(genericArray);
        // According to the spec, this case is considered unresolved and should throw
        assertThrows(IllegalArgumentException.class, jsonValue::getRawType, "GenericArrayType with unbound TypeVariable should cause IllegalArgumentException");
    }

    @Test
    void getRawType_throwsWhenWildcardHasOnlyLowerBound() throws NoSuchFieldException {
        Field field = WildcardLowerHolder.class.getDeclaredField("list");
        // Extract the WildcardType ? super Integer
        Type wildcard = ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
        jsonValue.setType(wildcard);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawType, "Wildcard with only lower bound should cause IllegalArgumentException");
    }
}
