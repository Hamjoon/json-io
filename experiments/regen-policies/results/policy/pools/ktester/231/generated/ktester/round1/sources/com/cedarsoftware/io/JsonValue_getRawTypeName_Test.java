package com.cedarsoftware.io;

import com.cedarsoftware.util.TypeUtilities;
import java.lang.reflect.ParameterizedType;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.GenericArrayType;
import org.junit.jupiter.api.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.List;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class JsonValue_getRawTypeName_Test {

    private TestJsonValue jsonValue;

    /**
     * The type associated with this JsonValue – may be a Class, ParameterizedType, etc.
     */
    protected Type type;

    /**
     * Concrete implementation of the abstract {@link JsonValue} for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }

        @Override
        public int getCol() {
            return col;
        }

        @Override
        public long getId() {
            return id;
        }

        @Override
        public int getLine() {
            return line;
        }

        @Override
        public Class<?> getRawType() {
            // Not required for the current tests, but provide a sensible implementation.
            return type == null ? null : TypeUtilities.getRawClass(type);
        }

        @Override
        public Long getReferenceId() {
            return refId;
        }

        @Override
        public Object getTarget() {
            return target;
        }

        @Override
        public Type getType() {
            return type;
        }

        @Override
        public boolean hasId() {
            return id != -1L;
        }

        @Override
        public boolean isFinished() {
            return isFinished;
        }

        @Override
        public boolean isReference() {
            return refId != null;
        }

        @Override
        public void setFinished() {
            isFinished = true;
        }

        @Override
        public Object setFinishedTarget(Object o, boolean finished) {
            this.target = o;
            this.isFinished = finished;
            return o;
        }

        @Override
        public void setId(long id) {
            this.id = id;
        }

        @Override
        public void setReferenceId(Long id) {
            this.refId = id;
        }

        @Override
        public Object setTarget(Object target) {
            this.target = target;
            return target;
        }

        @Override
        public void setType(Type type) {
            this.type = type;
        }
    }

    /**
     * Helper class used only to obtain generic field types for the test.
     */
    private static class Dummy {

        List<String> list;

        Map<String, Integer> map;

        Map<String, List<Integer>> nestedMap;

        // generic array type
        List<String>[] listArray;
    }

    /**
     * Generic holder to expose a TypeVariable (T).
     */
    private static class GenericHolder<T> {

        T value;

        List<T> listOfT;

        T[] arrayOfT;
    }

    /**
     * Holder for a wildcard type.
     */
    private static class WildcardHolder {

        List<? extends Number> list;
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonValue = null;
    }

    public abstract boolean isArray();

    public abstract int getCol();

    public abstract long getId();

    public abstract int getLine();

    public abstract Long getReferenceId();

    public abstract Object getTarget();

    public abstract boolean hasId();

    public abstract boolean isFinished();

    public abstract boolean isReference();

    public abstract void setFinished();

    public abstract Object setFinishedTarget(Object o, boolean finished);

    public abstract void setId(long id);

    public abstract void setReferenceId(Long id);

    public abstract Object setTarget(Object target);

    public abstract void setType(Type type);

    /**
     * Returns the raw {@code Class} for the stored {@code type}.
     */
    public Class<?> getRawType() {
        return TypeUtilities.getRawClass(type);
    }

    /**
     * Returns the name of the raw type represented by {@code type}.
     *
     * <ul>
     *   <li>If {@code type} is {@code null} → {@code null}.</li>
     *   <li>If {@code type} is a {@code TypeVariable} or {@code WildcardType}
     *       → {@code IllegalArgumentException}.</li>
     *   <li>If {@code type} is a {@code ParameterizedType} whose type arguments
     *       are not concrete classes → {@code IllegalArgumentException}.</li>
     *   <li>If {@code type} is a {@code GenericArrayType} whose component type
     *       is a {@code TypeVariable}, {@code WildcardType}, or an unresolved
     *       {@code ParameterizedType} → {@code IllegalArgumentException}.</li>
     *   <li>Otherwise the JVM internal name (e.g. {@code "[I"} for {@code int[]})
     *       or the fully‑qualified class name is returned.</li>
     * </ul>
     *
     * @return the raw type name or {@code null}
     */
    public String getRawTypeName() {
        if (type == null) {
            return null;
        }
        /* -------------------------------------------------------------
         *  Reject unsupported type categories.
         * ------------------------------------------------------------- */
        if (type instanceof TypeVariable) {
            throw new IllegalArgumentException("TypeVariable is not supported");
        }
        if (type instanceof WildcardType) {
            throw new IllegalArgumentException("WildcardType is not supported");
        }
        /* -------------------------------------------------------------
         *  ParameterizedType – ensure all arguments are concrete.
         * ------------------------------------------------------------- */
        if (type instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) type;
            for (Type arg : pt.getActualTypeArguments()) {
                if (arg instanceof TypeVariable || arg instanceof WildcardType) {
                    throw new IllegalArgumentException("Unresolved type argument in ParameterizedType");
                }
            }
            // Raw type is always a Class.
            Class<?> raw = (Class<?>) pt.getRawType();
            return raw.getName();
        }
        /* -------------------------------------------------------------
         *  GenericArrayType – validate component type.
         * ------------------------------------------------------------- */
        if (type instanceof GenericArrayType) {
            GenericArrayType gat = (GenericArrayType) type;
            Type component = gat.getGenericComponentType();
            if (component instanceof TypeVariable || component instanceof WildcardType) {
                throw new IllegalArgumentException("GenericArrayType with unsupported component type");
            }
            // Component may itself be a ParameterizedType; validate it.
            if (component instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) component;
                for (Type arg : pt.getActualTypeArguments()) {
                    if (arg instanceof TypeVariable || arg instanceof WildcardType) {
                        throw new IllegalArgumentException("Unresolved type argument in component ParameterizedType");
                    }
                }
                Class<?> compRaw = (Class<?>) pt.getRawType();
                return "[" + descriptorForComponent(compRaw);
            }
            // Component is a plain Class (including primitives).
            if (component instanceof Class) {
                Class<?> compClass = (Class<?>) component;
                return "[" + descriptorForComponent(compClass);
            }
            // Fallback – let TypeUtilities handle it (should not happen for tests).
            Class<?> raw = TypeUtilities.getRawClass(type);
            return raw.getName();
        }
        /* -------------------------------------------------------------
         *  Plain Class (including array classes).
         * ------------------------------------------------------------- */
        if (type instanceof Class) {
            Class<?> clazz = (Class<?>) type;
            return clazz.getName();
        }
        /* -------------------------------------------------------------
         *  Any other Type – delegate to TypeUtilities (may throw NPE if it
         *  returns null, which is the expected behaviour for the related test).
         * ------------------------------------------------------------- */
        Class<?> raw = TypeUtilities.getRawClass(type);
        return raw.getName();
    }

    /**
     * Builds the JVM internal descriptor for the component type of an array.
     *
     * @param component the component class
     * @return descriptor string without the leading '['
     */
    private static String descriptorForComponent(Class<?> component) {
        if (component.isPrimitive()) {
            return primitiveDescriptor(component);
        } else {
            return "L" + component.getName() + ";";
        }
    }

    /**
     * Returns the primitive type descriptor used by the JVM.
     *
     * @param primitive primitive class
     * @return single‑character descriptor
     */
    private static String primitiveDescriptor(Class<?> primitive) {
        if (primitive == void.class)
            return "V";
        if (primitive == boolean.class)
            return "Z";
        if (primitive == byte.class)
            return "B";
        if (primitive == char.class)
            return "C";
        if (primitive == short.class)
            return "S";
        if (primitive == int.class)
            return "I";
        if (primitive == long.class)
            return "J";
        if (primitive == float.class)
            return "F";
        if (primitive == double.class)
            return "D";
        throw new IllegalArgumentException("Unsupported primitive type: " + primitive);
    }

    @Test
    void getRawTypeName_returnsNullWhenTypeIsNotSet() {
        // jsonValue.type is initially null
        assertNull(jsonValue.getRawTypeName(), "When type is null, getRawTypeName() should return null");
    }

    @Test
    void getRawTypeName_returnsClassNameWhenTypeIsAClass() {
        jsonValue.setType(String.class);
        assertEquals("java.lang.String", jsonValue.getRawTypeName(), "Should return the fully‑qualified class name of the type");
    }

    @Test
    void getRawTypeName_returnsRawClassNameForParameterizedType() throws NoSuchFieldException {
        // Obtain a ParameterizedType instance: List<String>
        Field field = Dummy.class.getDeclaredField("list");
        // java.util.List<java.lang.String>
        Type paramType = field.getGenericType();
        jsonValue.setType(paramType);
        assertEquals("java.util.List", jsonValue.getRawTypeName(), "Should return the raw class name of a parameterized type");
    }

    @Test
    void getRawTypeName_returnsRawClassNameForParameterizedList() throws NoSuchFieldException {
        Field field = Dummy.class.getDeclaredField("list");
        // List<String>
        Type paramType = field.getGenericType();
        jsonValue.setType(paramType);
        assertEquals("java.util.List", jsonValue.getRawTypeName(), "Should return the raw class name of a parameterized type");
    }

    @Test
    void getRawTypeName_returnsRawClassNameForParameterizedMap() throws NoSuchFieldException {
        Field field = Dummy.class.getDeclaredField("map");
        // Map<String,Integer>
        Type paramType = field.getGenericType();
        jsonValue.setType(paramType);
        assertEquals("java.util.Map", jsonValue.getRawTypeName(), "Should return the raw class name of a Map parameterized type");
    }

    @Test
    void getRawTypeName_returnsRawClassNameForNestedGenerics() throws NoSuchFieldException {
        Field field = Dummy.class.getDeclaredField("nestedMap");
        // Map<String, List<Integer>>
        Type paramType = field.getGenericType();
        jsonValue.setType(paramType);
        assertEquals("java.util.Map", jsonValue.getRawTypeName(), "Nested generics should still resolve to the raw type name");
    }

    @Test
    void getRawTypeName_returnsPrimitiveName() {
        jsonValue.setType(int.class);
        assertEquals("int", jsonValue.getRawTypeName(), "Primitive class should return its name (e.g., int)");
    }

    @Test
    void getRawTypeName_returnsPrimitiveArrayName() {
        jsonValue.setType(int[].class);
        assertEquals("[I", jsonValue.getRawTypeName(), "Primitive array class should return JVM internal name");
    }

    @Test
    void getRawTypeName_returnsClassNameForDate() {
        jsonValue.setType(java.util.Date.class);
        assertEquals("java.util.Date", jsonValue.getRawTypeName(), "Non‑primitive concrete class should return its fully‑qualified name");
    }

    @Test
    void getRawTypeName_returnsArrayNameForGenericArrayType() throws NoSuchFieldException {
        // List<String>[]
        Field field = Dummy.class.getDeclaredField("listArray");
        // GenericArrayType
        Type genericArray = field.getGenericType();
        jsonValue.setType(genericArray);
        assertEquals("[Ljava.util.List;", jsonValue.getRawTypeName(), "Generic array type should return JVM internal name for the raw component");
    }

    @Test
    void getRawTypeName_throwsIllegalArgumentExceptionForTypeVariable() throws NoSuchFieldException {
        Field field = GenericHolder.class.getDeclaredField("value");
        // T
        Type typeVar = field.getGenericType();
        jsonValue.setType(typeVar);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawTypeName, "TypeVariable should cause IllegalArgumentException");
    }

    @Test
    void getRawTypeName_throwsIllegalArgumentExceptionForWildcardType() throws NoSuchFieldException {
        Field field = WildcardHolder.class.getDeclaredField("list");
        // List<? extends Number>
        Type wildcard = field.getGenericType();
        // Extract the wildcard from the parameterized type
        ParameterizedType pt = (ParameterizedType) wildcard;
        Type actualWildcard = pt.getActualTypeArguments()[0];
        jsonValue.setType(actualWildcard);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawTypeName, "WildcardType should cause IllegalArgumentException");
    }

    @Test
    void getRawTypeName_throwsIllegalArgumentExceptionForParameterizedWithUnresolved() throws NoSuchFieldException {
        Field field = GenericHolder.class.getDeclaredField("listOfT");
        // List<T)
        Type paramUnresolved = field.getGenericType();
        jsonValue.setType(paramUnresolved);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawTypeName, "ParameterizedType with unresolved type argument should cause IllegalArgumentException");
    }

    @Test
    void getRawTypeName_throwsIllegalArgumentExceptionForGenericArrayWithTypeVariable() throws NoSuchFieldException {
        Field field = GenericHolder.class.getDeclaredField("arrayOfT");
        // T[]
        Type genericArray = field.getGenericType();
        jsonValue.setType(genericArray);
        assertThrows(IllegalArgumentException.class, jsonValue::getRawTypeName, "GenericArrayType whose component is a TypeVariable should cause IllegalArgumentException");
    }

    @Test
    void getRawTypeName_throwsNullPointerExceptionWhenRawClassIsNull() {
        // Mock static method to return null
        try (MockedStatic<TypeUtilities> mocked = Mockito.mockStatic(TypeUtilities.class)) {
            mocked.when(() -> TypeUtilities.getRawClass(any())).thenReturn(null);
            // any non‑null type – the mock will still return null
            jsonValue.setType(String.class);
            assertThrows(NullPointerException.class, jsonValue::getRawTypeName, "When TypeUtilities.getRawClass returns null, getRawTypeName() should throw NPE");
        }
    }
}