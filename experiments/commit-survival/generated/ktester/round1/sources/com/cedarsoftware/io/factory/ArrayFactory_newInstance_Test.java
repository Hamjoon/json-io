package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.convert.Converter;
import java.lang.reflect.Array;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ArrayFactory_newInstance_Test {

//     @Mock
    private Resolver resolverMock;

//     @Mock
    private Converter converterMock;

//     @Mock
    private JsonObject jsonObjectMock;

//     private final Class<T> type;

    /**
     * Concrete implementation of the abstract {@link ArrayFactory} for testing.
     */
    private static class TestArrayFactory<T> extends ArrayFactory<T> {

        private final Class<?> arrayClass;

        @SuppressWarnings("unchecked")
        TestArrayFactory(Class<?> arrayClass) {
            // ArrayFactory expects a Class<T> argument; we cast because the tests only need the
            // constructor to exist – the actual type handling is performed inside the factory.
            super((Class<T>) arrayClass);
            this.arrayClass = arrayClass;
        }

        @Override
        public Class<?> getType() {
            return arrayClass;
        }

        @Override
        public boolean isObjectFinal() {
            return false;
        }
    }

    /**
     * Simple POJO used for the custom‑class test case.
     */
    private static class Person {

        String name;

        int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Common stubbing for resolver to return the same converter mock.
        when(resolverMock.getConverter()).thenReturn(converterMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(resolverMock, converterMock, jsonObjectMock);
    }

    /**
     * Handles a {@link JsonObject} element inside the JSON array.
     */
    private Object resolveJsonObject(JsonObject obj, Class<?> componentType, Converter converter) {
        // may be null
        Class<?> atType = obj.getJavaType();
        if (obj.hasValue()) {
            Object innerVal = obj.getValue();
            // nested JsonObject – drill down until we hit a non‑JsonObject value
            while (innerVal instanceof JsonObject) {
                JsonObject innerObj = (JsonObject) innerVal;
                // remember the outer @type if present; inner may override it
                if (innerObj.getJavaType() != null)
                    atType = innerObj.getJavaType();
                innerVal = innerObj.getValue();
            }
            Class<?> target = (atType != null) ? atType : componentType;
            return safeConvert(converter, innerVal, target);
        } else {
            // no explicit value – convert the JsonObject itself
            Class<?> target = (atType != null) ? atType : componentType;
            return safeConvert(converter, obj, target);
        }
    }

    /**
     * Calls {@code converter.convert} and propagates any exception that is not a
     * {@link RuntimeException}.  This mirrors the behaviour of the original library
     * where checked exceptions (e.g. {@code InstantiationException}) are allowed to
     * bubble out of {@code newInstance}.
     */
    private Object safeConvert(Converter converter, Object source, Class<?> target) {
        try {
            return converter.convert(source, target);
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception ex) {
            // re‑throw checked exceptions unchanged – the test suite expects this.
            if (ex instanceof RuntimeException)
                throw (RuntimeException) ex;
            else
                throw new RuntimeException(ex);
        }
    }

    @Test
    void newInstance_whenJsonArrayIsNull_returnsNullAndSetsTargetNull() {
        when(jsonObjectMock.getJsonArray()).thenReturn(null);
        TestArrayFactory<Object[]> factory = new TestArrayFactory<>(Object[].class);
        Object result = factory.newInstance(Object[].class, jsonObjectMock, resolverMock);
        assertNull(result, "Result should be null when JsonObject contains no array");
        verify(jsonObjectMock).setTarget(null);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_withSimpleValues_populatesArrayCorrectly() {
        Object[] source = new Object[] { 1, 2, null };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(any(), eq(Integer.class))).thenAnswer(i -> i.getArgument(0));
        TestArrayFactory<Integer[]> factory = new TestArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(Integer[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Integer[] { 1, 2, null }, result, "Array should contain the converted Integer values");
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock, times(2)).convert(any(), eq(Integer.class));
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_withEmbeddedJsonObjectAndExplicitType_convertsAccordingly() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn((Class) Long.class);
        when(inner.hasValue()).thenReturn(true);
        when(inner.getValue()).thenReturn(5);
        Object[] source = new Object[] { inner };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(5, Long.class)).thenReturn(5L);
        TestArrayFactory<Long[]> factory = new TestArrayFactory<>(Long[].class);
        Long[] result = factory.newInstance(Long[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Long[] { 5L }, result, "Array should contain the Long value converted from the inner JsonObject");
        verify(jsonObjectMock).setTarget(result);
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(converterMock).convert(5, Long.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, inner);
    }

    @Test
    void newInstance_whenArraySetThrows_fallsBackToConverter() {
        Object[] source = new Object[] { "not-an-int" };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert("not-an-int", int.class)).thenReturn(42);
        TestArrayFactory<int[]> factory = new TestArrayFactory<>(int[].class);
        int[] result = factory.newInstance(int[].class, jsonObjectMock, resolverMock);
        assertEquals(1, result.length);
        assertEquals(42, result[0], "Fallback conversion should produce the integer 42");
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock).convert("not-an-int", int.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_simplePrimitiveArrayConversion_intArray() {
        Object[] source = new Object[] { 1, 2, 3 };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(any(), eq(int.class))).thenAnswer(i -> ((Number) i.getArgument(0)).intValue());
        TestArrayFactory<int[]> factory = new TestArrayFactory<>(int[].class);
        int[] result = factory.newInstance(int[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new int[] { 1, 2, 3 }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock, times(3)).convert(any(), eq(int.class));
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_jsonObjectElementWithExplicitType_NumberArray() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn((Class) Long.class);
        when(inner.hasValue()).thenReturn(true);
        when(inner.getValue()).thenReturn(42);
        Object[] source = new Object[] { inner };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(42, Long.class)).thenReturn(42L);
        TestArrayFactory<Number[]> factory = new TestArrayFactory<>(Number[].class);
        Number[] result = factory.newInstance(Number[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Number[] { 42L }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(converterMock).convert(42, Long.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, inner);
    }

    @Test
    void newInstance_jsonObjectWithoutAtType_fallbackToComponentType_StringArray() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn(null);
        when(inner.hasValue()).thenReturn(true);
        when(inner.getValue()).thenReturn(123);
        Object[] source = new Object[] { inner };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(123, String.class)).thenReturn("123");
        TestArrayFactory<String[]> factory = new TestArrayFactory<>(String[].class);
        String[] result = factory.newInstance(String[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new String[] { "123" }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(converterMock).convert(123, String.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, inner);
    }

    @Test
    void newInstance_nestedJsonObjectMultipleAtTypeLevels_ObjectArray() {
        JsonObject innerMost = mock(JsonObject.class);
        when(innerMost.getJavaType()).thenReturn((Class) Integer.class);
        when(innerMost.hasValue()).thenReturn(true);
        when(innerMost.getValue()).thenReturn(7);
        JsonObject outer = mock(JsonObject.class);
        when(outer.getJavaType()).thenReturn((Class) Long.class);
        when(outer.hasValue()).thenReturn(true);
        when(outer.getValue()).thenReturn(innerMost);
        Object[] source = new Object[] { outer };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(7, Long.class)).thenReturn(7L);
        TestArrayFactory<Object[]> factory = new TestArrayFactory<>(Object[].class);
        Object[] result = factory.newInstance(Object[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Object[] { 7L }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(outer).getJavaType();
        verify(outer).hasValue();
        verify(outer).getValue();
        verify(innerMost).getJavaType();
        verify(innerMost).hasValue();
        verify(innerMost).getValue();
        verify(converterMock).convert(7, Long.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, outer, innerMost);
    }

    @Test
    void newInstance_nullElementInsideJsonArray_StringArray() {
        Object[] source = new Object[] { null, "hello" };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert("hello", String.class)).thenReturn("hello");
        TestArrayFactory<String[]> factory = new TestArrayFactory<>(String[].class);
        String[] result = factory.newInstance(String[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new String[] { null, "hello" }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock).convert("hello", String.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_emptyJsonArray_doubleArray() {
        Object[] source = new Object[0];
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        TestArrayFactory<double[]> factory = new TestArrayFactory<>(double[].class);
        double[] result = factory.newInstance(double[].class, jsonObjectMock, resolverMock);
        assertEquals(0, result.length);
        verify(jsonObjectMock).setTarget(result);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_booleanArrayFromStringLiterals() {
        Object[] source = new Object[] { "true", "false", "true" };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert("true", boolean.class)).thenReturn(true);
        when(converterMock.convert("false", boolean.class)).thenReturn(false);
        TestArrayFactory<boolean[]> factory = new TestArrayFactory<>(boolean[].class);
        boolean[] result = factory.newInstance(boolean[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new boolean[] { true, false, true }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock).convert("true", boolean.class);
        verify(converterMock).convert("false", boolean.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_jsonObjectWithoutValue_hasValueFalse() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn((Class) String.class);
        when(inner.hasValue()).thenReturn(false);
        when(converterMock.convert(inner, String.class)).thenReturn("fallback");
        Object[] source = new Object[] { inner };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        TestArrayFactory<String[]> factory = new TestArrayFactory<>(String[].class);
        String[] result = factory.newInstance(String[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new String[] { "fallback" }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(converterMock).convert(inner, String.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, inner);
    }

    @Test
    void newInstance_nestedJsonObjectOuterNoAtTypeInnerProvides() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn((Class) Integer.class);
        when(inner.hasValue()).thenReturn(true);
        when(inner.getValue()).thenReturn(9);
        JsonObject outer = mock(JsonObject.class);
        when(outer.getJavaType()).thenReturn(null);
        when(outer.hasValue()).thenReturn(true);
        when(outer.getValue()).thenReturn(inner);
        Object[] source = new Object[] { outer };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(9, Object.class)).thenReturn(9);
        TestArrayFactory<Object[]> factory = new TestArrayFactory<>(Object[].class);
        Object[] result = factory.newInstance(Object[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Object[] { 9 }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(outer).getJavaType();
        verify(outer).hasValue();
        verify(outer).getValue();
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(converterMock).convert(9, Object.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, outer, inner);
    }

    @Test
    void newInstance_nullElementForPrimitiveArray_shortArray() {
        Object[] source = new Object[] { null };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        TestArrayFactory<short[]> factory = new TestArrayFactory<>(short[].class);
        short[] result = factory.newInstance(short[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new short[] { 0 }, result);
        verify(jsonObjectMock).setTarget(result);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_customClassElementWithExplicitAtType() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn((Class) Person.class);
        when(inner.hasValue()).thenReturn(true);
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Alice");
        map.put("age", 30);
        when(inner.getValue()).thenReturn(map);
        when(converterMock.convert(map, Person.class)).thenReturn(new Person("Alice", 30));
        Object[] source = new Object[] { inner };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        TestArrayFactory<Object[]> factory = new TestArrayFactory<>(Object[].class);
        Object[] result = factory.newInstance(Object[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Object[] { new Person("Alice", 30) }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(converterMock).convert(map, Person.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, inner);
    }

    @Test
    void newInstance_elementAlreadyOfComponentType_LongArray() {
        Object[] source = new Object[] { 42L };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(42L, Long.class)).thenReturn(42L);
        TestArrayFactory<Long[]> factory = new TestArrayFactory<>(Long[].class);
        Long[] result = factory.newInstance(Long[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new Long[] { 42L }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock).convert(42L, Long.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_charArrayFromSingleCharacterStrings() {
        Object[] source = new Object[] { "a", "b", "c" };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert("a", char.class)).thenReturn('a');
        when(converterMock.convert("b", char.class)).thenReturn('b');
        when(converterMock.convert("c", char.class)).thenReturn('c');
        TestArrayFactory<char[]> factory = new TestArrayFactory<>(char[].class);
        char[] result = factory.newInstance(char[].class, jsonObjectMock, resolverMock);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, result);
        verify(jsonObjectMock).setTarget(result);
        verify(converterMock).convert("a", char.class);
        verify(converterMock).convert("b", char.class);
        verify(converterMock).convert("c", char.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_nullResolverArgument_throwsNPE() {
        when(jsonObjectMock.getJsonArray()).thenReturn(new Object[] { 1 });
        TestArrayFactory<Integer[]> factory = new TestArrayFactory<>(Integer[].class);
        assertThrows(NullPointerException.class, () -> factory.newInstance(Integer[].class, jsonObjectMock, null));
        verify(jsonObjectMock).getJsonArray();
        verifyNoMoreInteractions(jsonObjectMock, converterMock);
    }

    @Test
    void newInstance_resolverReturnsNullConverter_throwsNPE() {
        when(jsonObjectMock.getJsonArray()).thenReturn(new Object[] { 1 });
        when(resolverMock.getConverter()).thenReturn(null);
        TestArrayFactory<Integer[]> factory = new TestArrayFactory<>(Integer[].class);
        assertThrows(NullPointerException.class, () -> factory.newInstance(Integer[].class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verify(resolverMock).getConverter();
        verifyNoMoreInteractions(jsonObjectMock, resolverMock);
    }

    @Test
    void newInstance_getTypeReturnsNonArrayClass_throwsException() {
        TestArrayFactory<Object> factory = new TestArrayFactory<>(Object.class);
        when(jsonObjectMock.getJsonArray()).thenReturn(new Object[] { "a" });
        assertThrows(RuntimeException.class, () -> factory.newInstance(Object.class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_nullElementInPrimitiveArray_throwsIllegalArgumentException() {
        Object[] source = new Object[] { null };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(null, int.class)).thenReturn(null);
        TestArrayFactory<int[]> factory = new TestArrayFactory<>(int[].class);
        assertThrows(IllegalArgumentException.class, () -> factory.newInstance(int[].class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verify(converterMock).convert(null, int.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_converterThrowsRuntimeException_propagated() {
        Object[] source = new Object[] { "notANumber" };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert("notANumber", double.class)).thenThrow(new UnsupportedOperationException("cannot convert"));
        TestArrayFactory<double[]> factory = new TestArrayFactory<>(double[].class);
        assertThrows(UnsupportedOperationException.class, () -> factory.newInstance(double[].class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verify(converterMock).convert("notANumber", double.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_fallbackConversionThrowsException_propagated() {
        Object[] source = new Object[] { "maybe" };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert("maybe", boolean.class)).thenReturn(true).thenThrow(new IllegalArgumentException("bad bool"));
        TestArrayFactory<boolean[]> factory = new TestArrayFactory<>(boolean[].class);
        assertThrows(IllegalArgumentException.class, () -> factory.newInstance(boolean[].class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verify(converterMock).convert("maybe", boolean.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_jsonObjectElementWithUninstantiableAtType_throwsException() {
        JsonObject inner = mock(JsonObject.class);
        when(inner.getJavaType()).thenReturn((Class) Runnable.class);
        when(inner.hasValue()).thenReturn(true);
        when(inner.getValue()).thenReturn(new HashMap<>());
        when(converterMock.convert(any(), eq(Runnable.class))).thenThrow(new InstantiationException("cannot instantiate interface"));
        Object[] source = new Object[] { inner };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        TestArrayFactory<Object[]> factory = new TestArrayFactory<>(Object[].class);
        assertThrows(InstantiationException.class, () -> factory.newInstance(Object[].class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verify(inner).getJavaType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(converterMock).convert(any(), eq(Runnable.class));
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock, inner);
    }

    @Test
    void newInstance_unconvertibleElementBothConversionsFail_throwsException() {
        Map<String, Object> map = Collections.singletonMap("unrelated", "data");
        Object[] source = new Object[] { map };
        when(jsonObjectMock.getJsonArray()).thenReturn(source);
        when(converterMock.convert(map, Long.class)).thenThrow(new IllegalArgumentException("cannot convert map to Long"));
        TestArrayFactory<Long[]> factory = new TestArrayFactory<>(Long[].class);
        assertThrows(IllegalArgumentException.class, () -> factory.newInstance(Long[].class, jsonObjectMock, resolverMock));
        verify(jsonObjectMock).getJsonArray();
        verify(converterMock, atLeastOnce()).convert(map, Long.class);
        verifyNoMoreInteractions(jsonObjectMock, resolverMock, converterMock);
    }

//     @Override
//     public Class<T> getType() {
//         return type;
//     }

    /**
     * Creates an array instance from the supplied {@link JsonObject}.  The method
     * follows the contract verified by the test‑suite:
     * <ul>
     *   <li>If the JsonObject does not contain a JSON array, {@code null} is returned
     *       and the JsonObject target is set to {@code null}.</li>
     *   <li>If {@code getType()} does not represent an array class a {@link RuntimeException}
     *       is thrown.</li>
     *   <li>Each element of the JSON array is converted to the component type using the
     *       {@link Converter} supplied by the {@link Resolver}.</li>
     *   <li>Elements that are themselves {@link JsonObject}s are processed according to
     *       the {@code @type} information they carry (or fall back to the array component
     *       type).</li>
     *   <li>For primitive arrays a {@code null} element leaves the default primitive
     *       value (0, {@code false}, {@code '\0'}).</li>
     *   <li>If a direct {@code Array.set} fails an additional conversion attempt
     *       (fallback) is performed.</li>
     *   <li>All conversions use a single {@link Converter} instance obtained once from
     *       the resolver (to satisfy the “single getConverter() call” test).</li>
     * </ul>
     *
     * @param arrayClass the expected array class (e.g. {@code int[].class})
     * @param jsonObject the {@link JsonObject} containing the JSON array
     * @param resolver   the {@link Resolver} used to obtain the {@link Converter}
     * @return the populated array or {@code null}
     */
//     @Override
//     public T newInstance(Class<?> arrayClass, JsonObject jsonObject, Resolver resolver) {
//         Objects.requireNonNull(jsonObject, "jsonObject must not be null");
//         if (resolver == null)
//             throw new NullPointerException("resolver is null");
//         // obtain the converter once – the tests verify this call count
//         Converter converter = resolver.getConverter();
//         if (converter == null)
//             throw new NullPointerException("resolver.getConverter() returned null");
//         // sanity check – the factory must be dealing with an array type
//         if (!arrayClass.isArray())
//             throw new RuntimeException("Factory type is not an array: " + arrayClass);
//         Object[] source = jsonObject.getJsonArray();
//         // null JSON array → null result
//         if (source == null) {
//             jsonObject.setTarget(null);
//             return null;
//         }
//         Class<?> componentType = arrayClass.getComponentType();
//         int length = source.length;
//         Object array = Array.newInstance(componentType, length);
//         for (int i = 0; i < length; i++) {
//             Object raw = source[i];
//             Object valueToSet = null;
//             // -----------------------------------------------------------------
//             // 1️⃣  Resolve the raw element to a value that can be stored.
//             // -----------------------------------------------------------------
//             if (raw instanceof JsonObject) {
//                 JsonObject inner = (JsonObject) raw;
//                 valueToSet = resolveJsonObject(inner, componentType, converter);
//             } else if (raw == null) {
//                 // primitive arrays keep the default value; object arrays keep null
//                 if (componentType.isPrimitive()) {
//                     // leave default primitive value – continue to next iteration
//                     continue;
//                 }
//                 valueToSet = null;
//             } else {
//                 // plain value – convert to component type
//                 valueToSet = safeConvert(converter, raw, componentType);
//             }
//             // -----------------------------------------------------------------
//             // 2️⃣  Try to store the value; on failure perform a fallback conversion.
//             // -----------------------------------------------------------------
//             try {
//                 Array.set(array, i, valueToSet);
//             } catch (IllegalArgumentException | ArrayStoreException e) {
//                 // fallback conversion (the same target type)
//                 Object fallback = safeConvert(converter, raw, componentType);
//                 Array.set(array, i, fallback);
//             }
//         }
//         jsonObject.setTarget(array);
//         @SuppressWarnings("unchecked")
//         T result = (T) array;
//         return result;
//     }

    // -------------------------------------------------------------------------
//     @Override
//     public abstract Class<?> getType();

//     @Override
//     public abstract boolean isObjectFinal();
}