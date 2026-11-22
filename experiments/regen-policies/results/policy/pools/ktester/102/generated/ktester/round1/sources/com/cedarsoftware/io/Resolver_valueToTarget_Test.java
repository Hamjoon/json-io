package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Array;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Resolver_valueToTarget_Test {

    /**
     * Dependencies required by {@link Resolver}.
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferences;

    @Mock
    Converter mockConverter;

    /**
     * The resolver under test – a concrete subclass with no‑op abstract methods.
     */
    Resolver resolver;

    @BeforeEach
    void setupBeforeEach() {
        resolver = new Resolver(mockReadOptions, mockReferences, mockConverter) {

            @Override
            protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
                return null;
            }

            @Override
            protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
                return null;
            }

            @Override
            protected void setArrayElement(Object array, int index, Object element) {
                // No‑op – not needed for the tests.
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
                // No‑op – not needed for the tests.
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
                // No‑op – not needed for the tests.
            }

            @Override
            public void traverseFields(JsonObject jsonObj) {
                // No‑op.
            }

            @Override
            public <T> T traverseJsonObject(JsonObject root) {
                return null;
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
                // No‑op.
            }

            @Override
            protected void traverseObject(JsonObject jsonObj) {
                // No‑op.
            }

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
                // No‑op.
            }

            @Override
            protected void cleanup() {
                // No‑op.
            }

            @Override
            Object createInstance(JsonObject jsonObj) {
                return null;
            }

            @Override
            Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
                return null;
            }

            @Override
            public Converter getConverter() {
                return mockConverter;
            }

            @Override
            public ReadOptions getReadOptions() {
                return mockReadOptions;
            }

            @Override
            public ReferenceTracker getReferences() {
                return mockReferences;
            }

            @Override
            public SealedSupplier getSealedSupplier() {
                return null;
            }

            @Override
            public void push(JsonObject jsonObject) {
                // No‑op.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        Mockito.reset(mockReadOptions, mockReferences, mockConverter);
    }

    /**
     * Helper to create a mock JsonObject with the given type and raw type.
     */
//     private JsonObject mockJsonObject(Object type, Class<?> rawType) {
//         JsonObject jo = mock(JsonObject.class);
//         when(jo.getType()).thenReturn(type);
//         when(jo.getRawType()).thenReturn((Class) rawType);
//         return jo;
//     }

    /**
     * Adds a stub for {@code getItems()} on a JsonObject mock.
     */
    private void stubItems(JsonObject json, Object[] items) {
        when(json.getItems()).thenReturn(items);
    }

    /* ----------------------------------------------------- *
     *  Parameterized test for array‑conversion edge cases    *
     * ----------------------------------------------------- */
    private static Stream<Arguments> primitiveArrayScenarios() {
        return Stream.of(Arguments.of(int[].class, new Object[] { 1, 2 }, new int[] { 1, 2 }), Arguments.of(double[].class, new Object[] { 1.5, 2.5 }, new double[] { 1.5, 2.5 }));
    }

    @Test
    void valueToTarget_returnsFalseWhenJsonObjectHasNoType() {
        JsonObject json = mock(JsonObject.class);
        when(json.getType()).thenReturn(null);
        boolean result = resolver.valueToTarget(json);
        assertFalse(result, "Method should return false when JsonObject.type == null");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void valueToTarget_returnsFalseWhenSimpleConversionNotSupported() {
        JsonObject json = mockJsonObject(Object.class, String.class);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(false);
        boolean result = resolver.valueToTarget(json);
        assertFalse(result, "Method should return false when simple conversion is not supported");
        verify(mockConverter).isSimpleTypeConversionSupported(String.class, String.class);
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void valueToTarget_convertsSimpleNonArraySuccessfully() {
        JsonObject json = mockJsonObject(Object.class, Integer.class);
        Integer converted = 42;
        when(mockConverter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert(json, Integer.class)).thenReturn(converted);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result, "Method should return true after successful conversion");
        verify(mockConverter).isSimpleTypeConversionSupported(Integer.class, Integer.class);
        verify(mockConverter).convert(json, Integer.class);
        verify(json).setFinishedTarget(converted, true);
    }

    @Test
    void valueToTarget_handlesEmptyArrayGracefully() {
        JsonObject json = mockJsonObject(Object.class, String[].class);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(true);
        // signals empty array
        when(json.getItems()).thenReturn(null);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result, "Empty array should be handled and return true");
        verify(json).setFinishedTarget(null, true);
    }

    @Test
    void valueToTarget_convertsPopulatedArraySuccessfully() {
        JsonObject json = mockJsonObject(Object.class, Integer[].class);
        when(mockConverter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
        JsonObject innerJson = mock(JsonObject.class);
        when(innerJson.getType()).thenReturn(Double.class);
        when(innerJson.getRawType()).thenReturn((Class) Double.class);
        when(innerJson.getItems()).thenReturn(null);
        Object[] items = new Object[] { 7, innerJson, "99" };
        when(json.getItems()).thenReturn(items);
        when(mockConverter.convert(7, Integer.class)).thenReturn(7);
        when(mockConverter.convert(innerJson, Long.class)).thenReturn(123L);
        when(mockConverter.convert("99", Integer.class)).thenReturn(99);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result, "Array conversion should succeed and return true");
        ArgumentCaptor<Object> arrayCaptor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(arrayCaptor.capture(), eq(true));
        Object capturedArray = arrayCaptor.getValue();
        assertTrue(capturedArray.getClass().isArray(), "Result should be an array");
        assertEquals(3, Array.getLength(capturedArray));
        assertEquals(7, Array.get(capturedArray, 0));
        assertEquals(123L, Array.get(capturedArray, 1));
        assertEquals(99, Array.get(capturedArray, 2));
    }

    @Test
    void valueToTarget_wrapsExceptionFromSimpleConversion() {
        JsonObject json = mockJsonObject(Object.class, Integer.class);
        RuntimeException cause = new RuntimeException("boom");
        when(mockConverter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert(json, Integer.class)).thenThrow(cause);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json), "Converter exception should be wrapped in JsonIoException");
        assertEquals("boom", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void valueToTarget_convertsEmptyZeroLengthArray() {
        JsonObject json = mockJsonObject(Object.class, Boolean[].class);
        when(mockConverter.isSimpleTypeConversionSupported(Boolean.class, Boolean[].class)).thenReturn(true);
        stubItems(json, new Object[0]);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object array = captor.getValue();
        assertTrue(array.getClass().isArray());
        assertEquals(0, Array.getLength(array));
    }

    @Test
    void valueToTarget_convertsPrimitiveArraySuccessfully() {
        JsonObject json = mockJsonObject(Object.class, int[].class);
        when(mockConverter.isSimpleTypeConversionSupported(int.class, int[].class)).thenReturn(true);
        stubItems(json, new Object[] { 7, 8, 9 });
        when(mockConverter.convert(7, int.class)).thenReturn(7);
        when(mockConverter.convert(8, int.class)).thenReturn(8);
        when(mockConverter.convert(9, int.class)).thenReturn(9);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object array = captor.getValue();
        assertTrue(array.getClass().isArray());
        assertEquals(int.class, array.getClass().getComponentType());
        assertArrayEquals(new int[] { 7, 8, 9 }, (int[]) array);
    }

    @Test
    void valueToTarget_convertsArrayWithPrimitiveItems() {
        JsonObject json = mockJsonObject(Object.class, Integer[].class);
        when(mockConverter.isSimpleTypeConversionSupported(Integer.class, Integer[].class)).thenReturn(true);
        stubItems(json, new Object[] { 1, 2, 3 });
        when(mockConverter.convert(1, Integer.class)).thenReturn(1);
        when(mockConverter.convert(2, Integer.class)).thenReturn(2);
        when(mockConverter.convert(3, Integer.class)).thenReturn(3);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object array = captor.getValue();
        assertTrue(array.getClass().isArray());
        assertArrayEquals(new Integer[] { 1, 2, 3 }, (Integer[]) array);
    }

    @Test
    void valueToTarget_convertsArrayWithJsonObjectItems() {
        JsonObject json = mockJsonObject(Object.class, Number[].class);
        when(mockConverter.isSimpleTypeConversionSupported(Number.class, Number[].class)).thenReturn(true);
        JsonObject inner1 = mock(JsonObject.class);
        when(inner1.getType()).thenReturn(Double.class);
        when(inner1.getRawType()).thenReturn((Class) Double.class);
        JsonObject inner2 = mock(JsonObject.class);
        when(inner2.getType()).thenReturn(Object.class);
        when(inner2.getRawType()).thenReturn((Class) Number.class);
        stubItems(json, new Object[] { inner1, inner2 });
        when(mockConverter.convert(inner1, Double.class)).thenReturn(1.5);
        when(mockConverter.convert(inner2, Number.class)).thenReturn(2L);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object array = captor.getValue();
        assertTrue(array.getClass().isArray());
        Number[] expected = new Number[] { 1.5, 2L };
        assertArrayEquals(expected, (Number[]) array);
    }

    @Test
    void valueToTarget_wrapsExceptionDuringArrayElementConversion() {
        JsonObject json = mockJsonObject(Object.class, String[].class);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, String[].class)).thenReturn(true);
        JsonObject badItem = mock(JsonObject.class);
        when(badItem.getType()).thenReturn(Object.class);
        when(badItem.getRawType()).thenReturn((Class) Integer.class);
        stubItems(json, new Object[] { "ok", badItem });
        when(mockConverter.convert("ok", String.class)).thenReturn("ok");
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        when(mockConverter.convert(badItem, Integer.class)).thenThrow(cause);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json), "Element conversion failure must be wrapped");
        assertEquals("bad", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void valueToTarget_wrapsArraySetTypeMismatch() {
        JsonObject json = mockJsonObject(Object.class, Integer[].class);
        when(mockConverter.isSimpleTypeConversionSupported(Integer.class, Integer[].class)).thenReturn(true);
        stubItems(json, new Object[] { "string" });
        // Force a type‑mismatch at runtime; the generic return type is Integer,
        // so we cast the String to Integer to satisfy the compiler.
        when(mockConverter.convert("string", Integer.class)).thenReturn((Integer) (Object) "string");
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json), "Array.set type mismatch should be wrapped");
        assertTrue(ex.getMessage().toLowerCase().contains("cannot set") || ex.getMessage().toLowerCase().contains("argument type mismatch"));
    }

    @Test
    void valueToTarget_wrapsNullIntoPrimitiveArray() {
        JsonObject json = mockJsonObject(Object.class, int[].class);
        when(mockConverter.isSimpleTypeConversionSupported(int.class, int[].class)).thenReturn(true);
        stubItems(json, new Object[] { null });
        // The generic return type is Integer; we return null cast to Integer.
        when(mockConverter.convert(null, int.class)).thenReturn((Integer) null);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json), "Setting null into primitive array must be wrapped");
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    @Test
    void valueToTarget_returnsFalseWhenArrayConversionNotSupported() {
        JsonObject json = mockJsonObject(Object.class, String[].class);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, String[].class)).thenReturn(false);
        boolean result = resolver.valueToTarget(json);
        assertFalse(result);
        verify(mockConverter).isSimpleTypeConversionSupported(String.class, String[].class);
        verifyNoMoreInteractions(mockConverter);
        verify(json, never()).setFinishedTarget(any(), anyBoolean());
    }

    @Test
    void valueToTarget_simpleConversionReturnsNull() {
        JsonObject json = mockJsonObject(Object.class, Object.class);
        when(mockConverter.isSimpleTypeConversionSupported(Object.class, Object.class)).thenReturn(true);
        when(mockConverter.convert(json, Object.class)).thenReturn(null);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        verify(json).setFinishedTarget(null, true);
    }

    @Test
    void valueToTarget_arrayElementConversionReturnsNull() {
        JsonObject json = mockJsonObject(Object.class, String[].class);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, String[].class)).thenReturn(true);
        JsonObject nullItem = mock(JsonObject.class);
        when(nullItem.getType()).thenReturn(Object.class);
        when(nullItem.getRawType()).thenReturn((Class) String.class);
        stubItems(json, new Object[] { "first", nullItem });
        when(mockConverter.convert("first", String.class)).thenReturn("first");
        when(mockConverter.convert(nullItem, String.class)).thenReturn(null);
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object array = captor.getValue();
        assertTrue(array.getClass().isArray());
        String[] expected = new String[] { "first", null };
        assertArrayEquals(expected, (String[]) array);
    }

    @Test
    void valueToTarget_nullRawTypeLeadsToNPE() {
        JsonObject json = mock(JsonObject.class);
        when(json.getType()).thenReturn(Object.class);
        // triggers NPE inside method
        when(json.getRawType()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.valueToTarget(json));
    }

    @ParameterizedTest
    @MethodSource("primitiveArrayScenarios")
    void valueToTarget_primitiveArrayScenarios(Class<?> arrayClass, Object[] items, Object expectedArray) {
        JsonObject json = mockJsonObject(Object.class, arrayClass);
        Class<?> component = arrayClass.getComponentType();
        when(mockConverter.isSimpleTypeConversionSupported(component, arrayClass)).thenReturn(true);
        stubItems(json, items);
        // Use a generic answer because the return type depends on the runtime component class.
        for (Object item : items) {
            when(mockConverter.convert(item, component)).thenAnswer(invocation -> item);
        }
        boolean result = resolver.valueToTarget(json);
        assertTrue(result);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object actual = captor.getValue();
        assertTrue(actual.getClass().isArray());
        assertEquals(Array.getLength(expectedArray), Array.getLength(actual));
        for (int i = 0; i < Array.getLength(expectedArray); i++) {
            assertEquals(Array.get(expectedArray, i), Array.get(actual, i));
        }
    }
}