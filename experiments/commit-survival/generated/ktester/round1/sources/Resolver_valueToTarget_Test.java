package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Array;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_valueToTarget_Test {

    /**
     * Shared mocks for all tests.
     */
    @Mock
    static ReadOptions readOptions;

    @Mock
    static ReferenceTracker referenceTracker;

    @Mock
    static Converter converter;

    /**
     * The resolver under test (a concrete subclass of the abstract class).
     */
    Resolver resolver;

    /**
     * A spy that allows us to stub {@code isConvertable} while still calling the real logic.
     */
    Resolver resolverSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete Resolver implementation.
        resolver = new Resolver(readOptions, referenceTracker, converter) {

            @Override
            public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            }

            @Override
            protected void cleanup() {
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
            Object createJavaFromJson(Object root) {
                return null;
            }

            @Override
            public Converter getConverter() {
                return converter;
            }

            @Override
            public ReadOptions getReadOptions() {
                return readOptions;
            }

            @Override
            public ReferenceTracker getReferences() {
                return referenceTracker;
            }

            @Override
            public SealedSupplier getSealedSupplier() {
                return null;
            }

            // default – overridden per test
            @Override
            public boolean isConvertable(Class<?> type) {
                return false;
            }

            @Override
            public void push(JsonObject jsonObject) {
            }

            @Override
            protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
                return null;
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
            }

            @Override
            public void traverseFields(JsonObject jsonObj) {
            }

            @Override
            public <T> T traverseJsonObject(JsonObject root) {
                return null;
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
            }

            @Override
            public void traverseSpecificType(JsonObject jsonObj) {
            }
        };
        // Spy on the resolver so we can control the result of isConvertable().
        resolverSpy = spy(resolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on mocks to keep tests isolated.
        clearInvocations(readOptions, referenceTracker, converter);
    }

    /**
     * Helper that creates a mock JsonObject with the given java type and optional JSON array payload.
     */
    private JsonObject mockJsonObject(Class<?> javaType, Object[] jsonArray) {
        JsonObject json = mock(JsonObject.class);
        // Cast to raw Class to satisfy Mockito's generic typing.
        when(json.getJavaType()).thenReturn((Class) javaType);
        when(json.getJsonArray()).thenReturn(jsonArray);
        // setFinishedTarget is a void method – we only need to verify that it is called.
        doNothing().when(json).setFinishedTarget(any(), eq(true));
        return json;
    }

    /**
     * Utility to inject a null into the private {@code converter} field of the resolver.
     */
    private void setResolverConverterToNull(Resolver r) throws Exception {
        Field f = Resolver.class.getDeclaredField("converter");
        f.setAccessible(true);
        f.set(r, null);
    }

//     @Test
//     void valueToTarget_returnsFalseWhenNoTypeInformation() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn(null);
//         // hint type is accessed via JsonValue (the superclass of JsonObject)
//         when(((JsonValue) json).getHintType()).thenReturn(null);
//         boolean result = resolverSpy.valueToTarget(json);
//         assertFalse(result, "Method should return false when both javaType and hintType are null");
//     }

//     @Test
//     void valueToTarget_convertsSimpleValueWhenConvertible() {
//         // Arrange
//         Class<Integer> targetType = Integer.class;
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn((Class) targetType);
//         when(((JsonValue) json).getHintType()).thenReturn(null);
//         when(converter.convert(json, targetType)).thenReturn(42);
//         // Make the resolver think the type is convertible.
//         doReturn(true).when(resolverSpy).isConvertable(targetType);
//         // Act
//         boolean result = resolverSpy.valueToTarget(json);
//         // Assert
//         assertTrue(result, "Conversion should succeed for a convertible simple type");
//         verify(resolverSpy).isConvertable(targetType);
//         verify(converter).convert(json, targetType);
//         verify(json).setFinishedTarget(42, true);
//     }

//     @Test
//     void valueToTarget_returnsFalseWhenNonConvertibleSimpleType() {
//         // Arrange
//         Class<String> targetType = String.class;
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn((Class) targetType);
//         when(((JsonValue) json).getHintType()).thenReturn(null);
//         // Resolver reports the type as NOT convertible.
//         doReturn(false).when(resolverSpy).isConvertable(targetType);
//         // Act
//         boolean result = resolverSpy.valueToTarget(json);
//         // Assert
//         assertFalse(result, "Method should return false when the type is not convertible");
//         verify(resolverSpy).isConvertable(targetType);
//         verifyNoInteractions(converter);
//         verify(json, never()).setFinishedTarget(any(), anyBoolean());
//     }

    @Test
    void valueToTarget_convertsArrayOfConvertableElements() {
        // Arrange
        Class<Integer> componentType = Integer.class;
        // Integer[]
        Class<?> arrayType = Array.newInstance(componentType, 0).getClass();
        Object[] jsonArray = new Object[] { 1, 2, 3 };
        JsonObject json = mockJsonObject(arrayType, jsonArray);
        // Resolver must treat the component type as convertible.
        doReturn(true).when(resolverSpy).isConvertable(componentType);
        // The converter simply returns the supplied value (identity conversion).
        when(converter.convert(any(), eq(componentType))).thenAnswer(invocation -> invocation.getArgument(0));
        // Act
        boolean result = resolverSpy.valueToTarget(json);
        // Assert
        assertTrue(result, "Array conversion should succeed when component type is convertible");
        verify(resolverSpy).isConvertable(componentType);
        verify(converter, times(3)).convert(any(), eq(componentType));
        // Capture the array passed to setFinishedTarget and verify its contents.
        ArgumentCaptor<Object> arrayCaptor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(arrayCaptor.capture(), eq(true));
        Object capturedArray = arrayCaptor.getValue();
        assertTrue(capturedArray.getClass().isArray(), "Finished target must be an array");
        assertEquals(3, Array.getLength(capturedArray), "Array length should match input length");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, (Object[]) capturedArray);
    }

    @Test
    void valueToTarget_handlesNullJsonArrayAsEmptyArray() {
        // Arrange
        Class<String> componentType = String.class;
        // String[]
        Class<?> arrayType = Array.newInstance(componentType, 0).getClass();
        // jsonArray == null -> empty
        JsonObject json = mockJsonObject(arrayType, null);
        // Component type is considered convertible.
        doReturn(true).when(resolverSpy).isConvertable(componentType);
        // Act
        boolean result = resolverSpy.valueToTarget(json);
        // Assert
        assertTrue(result, "Method should treat null jsonArray as an empty array and succeed");
        verify(json).setFinishedTarget(null, true);
        // No conversion calls because there are no elements.
        verify(converter, never()).convert(any(), any());
    }

//     @Test
//     void valueToTarget_assignsHintTypeWhenJavaTypeIsNull_andConvertsNonArray() {
//         // javaType == null, hintType == String.class (non‑array)
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn(null);
//         when(((JsonValue) json).getHintType()).thenReturn((Class<?>) String.class);
//         when(converter.convert(json, String.class)).thenReturn("hello");
//         doReturn(true).when(resolverSpy).isConvertable(String.class);
//         boolean result = resolverSpy.valueToTarget(json);
//         assertTrue(result, "Conversion should succeed when hintType is provided and convertible");
//         verify(resolverSpy).isConvertable(String.class);
//         verify(converter).convert(json, String.class);
//         verify(json).setFinishedTarget("hello", true);
//     }

//     @Test
//     void valueToTarget_assignsHintTypeWhenJavaTypeIsNull_andConvertsArray() {
//         // javaType == null, hintType == Integer[]. Provide a JSON array.
//         Class<?> arrayType = Integer[].class;
//         Object[] jsonArray = new Object[] { 10, 20, 30 };
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn(null);
//         when(((JsonValue) json).getHintType()).thenReturn((Class<?>) arrayType);
//         when(json.getJsonArray()).thenReturn(jsonArray);
//         // Component type Integer must be reported as convertible.
//         doReturn(true).when(resolverSpy).isConvertable(Integer.class);
//         when(converter.convert(any(), eq(Integer.class))).thenAnswer(i -> i.getArgument(0));
//         boolean result = resolverSpy.valueToTarget(json);
//         assertTrue(result, "Array conversion should succeed after hintType assignment");
//         verify(resolverSpy).isConvertable(Integer.class);
//         verify(converter, times(3)).convert(any(), eq(Integer.class));
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(json).setFinishedTarget(captor.capture(), eq(true));
//         Object target = captor.getValue();
//         assertTrue(target.getClass().isArray());
//         assertArrayEquals(new Integer[] { 10, 20, 30 }, (Object[]) target);
//     }

    @Test
    void valueToTarget_convertsEmptyJsonArrayToZeroLengthArray() {
        Class<Integer> component = Integer.class;
        // Integer[]
        Class<?> arrayType = Array.newInstance(component, 0).getClass();
        JsonObject json = mockJsonObject(arrayType, new Object[0]);
        doReturn(true).when(resolverSpy).isConvertable(component);
        when(converter.convert(any(), eq(component))).thenAnswer(i -> i.getArgument(0));
        boolean result = resolverSpy.valueToTarget(json);
        assertTrue(result, "Empty JSON array should produce zero‑length Java array");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object arr = captor.getValue();
        assertTrue(arr.getClass().isArray());
        assertEquals(0, Array.getLength(arr));
    }

    @Test
    void valueToTarget_arrayElementsWithOverriddenJavaType() {
        // Target array type: Number[]
        Class<?> arrayType = Number[].class;
        Class<?> component = Number.class;
        // First element: JsonObject with javaType Double
        JsonObject elem1 = mock(JsonObject.class);
        when(elem1.getJavaType()).thenReturn((Class) Double.class);
        // Second element: JsonObject with javaType Long
        JsonObject elem2 = mock(JsonObject.class);
        when(elem2.getJavaType()).thenReturn((Class) Long.class);
        Object[] jsonArray = new Object[] { elem1, elem2 };
        JsonObject json = mockJsonObject(arrayType, jsonArray);
        doReturn(true).when(resolverSpy).isConvertable(component);
        when(converter.convert(elem1, Double.class)).thenReturn(1.5d);
        when(converter.convert(elem2, Long.class)).thenReturn(2L);
        boolean result = resolverSpy.valueToTarget(json);
        assertTrue(result, "Array conversion should succeed using overridden element types");
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(json).setFinishedTarget(captor.capture(), eq(true));
        Object target = captor.getValue();
        assertTrue(target.getClass().isArray());
        assertArrayEquals(new Number[] { 1.5d, 2L }, (Object[]) target);
    }

    @Test
    void valueToTarget_arrayWithNonConvertibleComponentReturnsFalse() {
        // Target type: List[]
        Class<?> arrayType = List[].class;
        JsonObject json = mockJsonObject(arrayType, new Object[] { "a", "b" });
        // Component type is List.class – we declare it non‑convertable.
        doReturn(false).when(resolverSpy).isConvertable(List.class);
        boolean result = resolverSpy.valueToTarget(json);
        assertFalse(result, "Method should return false when component type is not convertible");
        verify(resolverSpy).isConvertable(List.class);
        verify(json, never()).setFinishedTarget(any(), anyBoolean());
        verifyNoInteractions(converter);
    }

    @Test
    void valueToTarget_converterExceptionDuringArrayElementConversion_isWrapped() {
        Class<Integer> component = Integer.class;
        Class<?> arrayType = Integer[].class;
        JsonObject json = mockJsonObject(arrayType, new Object[] { "notAnInt" });
        doReturn(true).when(resolverSpy).isConvertable(component);
        when(converter.convert(any(), eq(component))).thenThrow(new IllegalArgumentException("cannot convert"));
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolverSpy.valueToTarget(json), "Converter exception should be wrapped in JsonIoException");
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

//     @Test
//     void valueToTarget_converterExceptionDuringNonArrayConversion_isWrapped() {
//         Class<Boolean> target = Boolean.class;
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn((Class) target);
//         when(((JsonValue) json).getHintType()).thenReturn(null);
//         when(converter.convert(json, target)).thenThrow(new IllegalArgumentException("bad boolean"));
//         doReturn(true).when(resolverSpy).isConvertable(target);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> resolverSpy.valueToTarget(json), "Converter exception should be wrapped in JsonIoException");
//         assertTrue(ex.getCause() instanceof IllegalArgumentException);
//     }

    @Test
    void valueToTarget_nullJsonObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolverSpy.valueToTarget(null), "Passing null JsonObject should result in NPE");
    }

    @Test
    @SuppressWarnings("unchecked")
    void valueToTarget_getJsonArrayReturnsNonArray_throwsClassCastException() {
        // jsonObject claims to be a String[] but returns a List from getJsonArray()
        JsonObject json = mock(JsonObject.class);
        when(json.getJavaType()).thenReturn((Class) String[].class);
        // raw Object, not an array
        when(json.getJsonArray()).thenAnswer(invocation -> (Object) new ArrayList<>());
        // Component type is String – make it convertible to reach the array branch.
        doReturn(true).when(resolverSpy).isConvertable(String.class);
        assertThrows(ClassCastException.class, () -> resolverSpy.valueToTarget(json), "A non‑array return from getJsonArray should cause ClassCastException");
    }

    @Test
    void valueToTarget_nullConverterDuringArrayConversion_isWrapped() throws Exception {
        // Prepare resolver with a null converter.
        setResolverConverterToNull(resolverSpy);
        Class<Integer> component = Integer.class;
        Class<?> arrayType = Integer[].class;
        JsonObject json = mockJsonObject(arrayType, new Object[] { 1, 2 });
        doReturn(true).when(resolverSpy).isConvertable(component);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolverSpy.valueToTarget(json), "Null converter should cause NullPointerException wrapped in JsonIoException");
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

//     @Test
//     void valueToTarget_nullConverterDuringNonArrayConversion_isWrapped() throws Exception {
//         setResolverConverterToNull(resolverSpy);
//         Class<Boolean> target = Boolean.class;
//         JsonObject json = mock(JsonObject.class);
//         when(json.getJavaType()).thenReturn((Class) target);
//         when(((JsonValue) json).getHintType()).thenReturn(null);
//         doReturn(true).when(resolverSpy).isConvertable(target);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> resolverSpy.valueToTarget(json), "Null converter should cause NullPointerException wrapped in JsonIoException");
//         assertTrue(ex.getCause() instanceof NullPointerException);
//     }
}