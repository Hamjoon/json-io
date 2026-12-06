package com.cedarsoftware.io;

import java.lang.reflect.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class JsonValue_getRawType_Test {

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
     * The type associated with this JSON value – may be any {@link Type}.
     */
    protected Type type;

    /**
     * Simple concrete implementation of the abstract {@link JsonValue}.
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

    /**
     * Clears the stored type.
     */
    public void clear() {
        type = null;
    }

    /**
     * Stores the supplied type without performing any validation.
     *
     * @param t the type to store; may be {@code null}
     */
    public void setType(Type t) {
        this.type = t;
    }

    /**
     * Returns the raw {@link Class} represented by the stored {@link Type}.
     *
     * @return the raw class, or {@code null} if no type has been set
     * @throws IllegalArgumentException if the type is a generic construct that cannot be resolved
     * @throws RuntimeException         if a malformed {@link Type} implementation throws one
     */
    public Class<?> getRawType() {
        if (type == null) {
            return null;
        }
        // -----------------------------------------------------------------
        // Simple Class
        // -----------------------------------------------------------------
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        // -----------------------------------------------------------------
        // ParameterizedType (e.g. List<String>)
        // -----------------------------------------------------------------
        if (type instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) type;
            Type raw = pt.getRawType();
            // raw must be a Class
            if (!(raw instanceof Class)) {
                throw new IllegalArgumentException("ParameterizedType raw type is not a Class");
            }
            // Ensure all type arguments are resolvable; otherwise the type is considered
            // unresolved and we must throw IllegalArgumentException.
            for (Type arg : pt.getActualTypeArguments()) {
                if (arg instanceof TypeVariable) {
                    throw new IllegalArgumentException("Unresolved type variable in ParameterizedType");
                }
                if (arg instanceof WildcardType) {
                    // Resolve the upper bound of the wildcard; if it is a TypeVariable we treat it as unresolved.
                    WildcardType wt = (WildcardType) arg;
                    Type[] upper = wt.getUpperBounds();
                    if (upper.length == 0) {
                        continue;
                    }
                    if (upper[0] instanceof TypeVariable) {
                        throw new IllegalArgumentException("Unresolved wildcard upper bound");
                    }
                }
                if (arg instanceof GenericArrayType) {
                    // GenericArrayType inside a ParameterizedType is also considered unresolved for this use‑case.
                    throw new IllegalArgumentException("Unresolved GenericArrayType in ParameterizedType");
                }
                // For other Types (e.g. Class, ParameterizedType) we accept them.
            }
            return (Class<?>) raw;
        }
        // -----------------------------------------------------------------
        // GenericArrayType (e.g. List<String>[])
        // -----------------------------------------------------------------
        if (type instanceof GenericArrayType) {
            GenericArrayType gat = (GenericArrayType) type;
            Type component = gat.getGenericComponentType();
            // Resolve the raw component type first.
            Class<?> componentRaw = resolveComponentRawType(component);
            // Create an array class of the component type.
            // The easiest way is to create a zero‑length array via reflection.
            @SuppressWarnings("unchecked")
            Class<?> arrayClass = java.lang.reflect.Array.newInstance(componentRaw, 0).getClass();
            return arrayClass;
        }
        // -----------------------------------------------------------------
        // TypeVariable (e.g. T)
        // -----------------------------------------------------------------
        if (type instanceof TypeVariable) {
            TypeVariable<?> tv = (TypeVariable<?>) type;
            // If the type variable has explicit bounds, use the first bound that is a Class.
            for (Type bound : tv.getBounds()) {
                if (bound instanceof Class) {
                    return (Class<?>) bound;
                }
                if (bound instanceof ParameterizedType) {
                    Type raw = ((ParameterizedType) bound).getRawType();
                    if (raw instanceof Class) {
                        return (Class<?>) raw;
                    }
                }
            }
            // No concrete bound – fall back to Object.class as per test expectation.
            return Object.class;
        }
        // -----------------------------------------------------------------
        // WildcardType (e.g. ? extends Number)
        // -----------------------------------------------------------------
        if (type instanceof WildcardType) {
            WildcardType wt = (WildcardType) type;
            Type[] upper = wt.getUpperBounds();
            if (upper.length > 0) {
                Type ub = upper[0];
                if (ub instanceof Class) {
                    return (Class<?>) ub;
                }
                if (ub instanceof ParameterizedType) {
                    Type raw = ((ParameterizedType) ub).getRawType();
                    if (raw instanceof Class) {
                        return (Class<?>) raw;
                    }
                }
            }
            // No usable upper bound – default to Object.class.
            return Object.class;
        }
        // -----------------------------------------------------------------
        // Unknown Type implementation – delegate to getTypeName()
        // -----------------------------------------------------------------
        try {
            // The call may itself throw a RuntimeException (the test case).
            String name = type.getTypeName();
            // Attempt to load the class by name – if it fails we treat it as unresolved.
            return Class.forName(name);
        } catch (RuntimeException re) {
            // Propagate the original runtime exception unchanged.
            throw re;
        } catch (Exception e) {
            // Any other exception (e.g. ClassNotFoundException) means the type cannot be resolved.
            throw new IllegalArgumentException("Cannot resolve raw type for: " + type, e);
        }
    }

    /**
     * Helper that resolves the raw {@link Class} for a component type that may be a
     * {@link Class}, {@link ParameterizedType} or {@link TypeVariable}.
     *
     * @param component the component type
     * @return the raw {@link Class}
     * @throws IllegalArgumentException if the component type cannot be resolved
     */
    private static Class<?> resolveComponentRawType(Type component) {
        if (component instanceof Class) {
            return (Class<?>) component;
        }
        if (component instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) component;
            Type raw = pt.getRawType();
            if (raw instanceof Class) {
                // Ensure the parameterized type itself does not contain unresolved arguments.
                for (Type arg : pt.getActualTypeArguments()) {
                    if (arg instanceof TypeVariable || arg instanceof GenericArrayType) {
                        throw new IllegalArgumentException("Unresolved component type in GenericArrayType");
                    }
                }
                return (Class<?>) raw;
            }
        }
        if (component instanceof TypeVariable) {
            // Unbound type variable – cannot create an array class.
            throw new IllegalArgumentException("Unresolved component type variable");
        }
        if (component instanceof GenericArrayType) {
            // Nested GenericArrayType is not supported for this test suite.
            throw new IllegalArgumentException("Nested GenericArrayType not supported");
        }
        // Fallback – treat as unresolved.
        throw new IllegalArgumentException("Cannot resolve component raw type: " + component);
    }

    /**
     * Returns the name of the raw type (or {@code null} if no type is set).
     *
     * @return the raw type name
     */
    public String getRawTypeName() {
        Class<?> raw = getRawType();
        return raw == null ? null : raw.getName();
    }

    // -----------------------------------------------------------------
    public abstract boolean isArray();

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
        // Obtain the generic type of the field 'dummyListField' which is List<String>
        Field field = JsonValue_getRawType_Test.class.getDeclaredField("dummyListField");
        // this is a ParameterizedType
        Type genericType = field.getGenericType();
        jsonValue.setType(genericType);
        // WHEN
        Class<?> raw = jsonValue.getRawType();
        // THEN
        assertEquals(List.class, raw, "Raw type of ParameterizedType List<String> should be List.class");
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