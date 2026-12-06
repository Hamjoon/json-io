package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_newInstance_Test {

    // ----------------------------------------------------------------------
    @Mock
    JsonObject // used for the whole JsonObject passed to newInstance
    jsonObjectMock;

    @Mock
    Resolver // resolves converters
    resolverMock;

    @Mock
    Converter // does the conversion work
    converterMock;

    // factory for String[]
    ArrayFactory<String[]> stringArrayFactory;

    // factory for Integer[]
    ArrayFactory<Integer[]> intArrayFactory;

    // factory for Integer[]
    ArrayFactory<Integer[]> integerArrayFactory;

    // Primitive‑array factories are declared as raw types because generics cannot use primitives
    @SuppressWarnings("rawtypes")
    ArrayFactory // factory for int[]
    intPrimitiveFactory;

    @SuppressWarnings("rawtypes")
    ArrayFactory // factory for Number[]
    numberArrayFactory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise factories with the concrete array class they are supposed to create
        stringArrayFactory = new ArrayFactory<>(String[].class);
        intArrayFactory = new ArrayFactory<>(Integer[].class);
        // Default behaviour for resolver: always return our converter mock
        when(resolverMock.getConverter()).thenReturn(converterMock);
        // By default the converter just returns the supplied value (identity conversion)
        when(converterMock.convert(any(), any(Class.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Initialise the remaining factories
        integerArrayFactory = new ArrayFactory<>(Integer[].class);
        intPrimitiveFactory = new ArrayFactory<>(int[].class);
        numberArrayFactory = new ArrayFactory<>(Number[].class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(jsonObjectMock, resolverMock, converterMock);
    }

    @Test
    void newInstance_whenItemsIsNull_returnsNullAndSetsTarget() {
        // GIVEN
        when(jsonObjectMock.getItems()).thenReturn(null);
        // setTarget should simply return the argument it receives – we mimic that behaviour
        when(jsonObjectMock.setTarget(null)).thenReturn(null);
        // WHEN
        String[] result = stringArrayFactory.newInstance(String[].class, jsonObjectMock, resolverMock);
        // THEN
        assertNull(result, "Result should be null when JsonObject contains no items");
        verify(jsonObjectMock).setTarget(null);
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_withSimpleValues_createsArrayWithConvertedElements() {
        // GIVEN
        Integer[] source = new Integer[] { 1, 2, 3 };
        when(jsonObjectMock.getItems()).thenReturn(source);
        // setTarget should return the array it receives – we capture the argument to assert later
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(targetCaptor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        Integer[] result = intArrayFactory.newInstance(Integer[].class, jsonObjectMock, resolverMock);
        // THEN
        assertNotNull(result, "Resulting array must not be null");
        assertArrayEquals(source, result, "Array contents should match the source values after conversion");
        // Verify that the target set on JsonObject is exactly the array we built
        assertSame(result, targetCaptor.getValue(), "JsonObject.setTarget should be called with the created array");
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_withJsonObjectElements_convertsAccordingToEmbeddedTypeOrComponentType() {
        // GIVEN
        // First element is a plain String, second element is a JsonObject that wraps a String
        Object[] mixed = new Object[2];
        mixed[0] = "plain";
        JsonObject innerJson = mock(JsonObject.class);
        // no explicit @type
        when(innerJson.getType()).thenReturn(null);
        when(innerJson.hasValue()).thenReturn(true);
        when(innerJson.getValue()).thenReturn("wrapped");
        mixed[1] = innerJson;
        when(jsonObjectMock.getItems()).thenReturn(mixed);
        // Capture the array passed to setTarget
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(targetCaptor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        String[] result = stringArrayFactory.newInstance(String[].class, jsonObjectMock, resolverMock);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result array should have the same length as source");
        assertEquals("plain", result[0], "First element should be the original plain string");
        assertEquals("wrapped", result[1], "Second element should be the value extracted from inner JsonObject");
        // Verify that the inner JsonObject was interrogated correctly
        verify(innerJson).getType();
        verify(innerJson).hasValue();
        verify(innerJson).getValue();
        // Verify interactions with the outer JsonObject
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_withSimplePrimitiveArray_copiesValues() {
        // GIVEN
        // Use an Object[] because JsonObject#getItems() returns Object[]
        Object[] source = new Object[] { 1, 2, 3 };
        when(jsonObjectMock.getItems()).thenReturn(source);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        int[] result = (int[]) intPrimitiveFactory.newInstance(int[].class, jsonObjectMock, resolverMock);
        // THEN
        assertArrayEquals(new int[] { 1, 2, 3 }, result, "Primitive array values must be copied unchanged");
        assertSame(result, captor.getValue(), "JsonObject.setTarget should receive the created array");
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_primitiveArrayWithNullElement_convertsToDefault() {
        // GIVEN
        // Items is an Object[] containing a null; ArrayFactory will try to set it into an int[]
        Object[] items = new Object[] { 1, null, 3 };
        when(jsonObjectMock.getItems()).thenReturn(items);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        int[] result = (int[]) intPrimitiveFactory.newInstance(int[].class, jsonObjectMock, resolverMock);
        // THEN
        assertArrayEquals(new int[] { 1, 0, 3 }, result, "Null element should become the default primitive value (0) in the resulting int[]");
        assertSame(result, captor.getValue());
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_objectArrayWithExplicitJsonObjectTypes_convertsAccordingToEmbeddedType() {
        // GIVEN
        JsonObject jsonLong = mock(JsonObject.class);
        JsonObject jsonDouble = mock(JsonObject.class);
        when(jsonLong.getType()).thenReturn(Long.class);
        when(jsonLong.hasValue()).thenReturn(true);
        when(jsonLong.getValue()).thenReturn(5L);
        when(jsonDouble.getType()).thenReturn(Double.class);
        when(jsonDouble.hasValue()).thenReturn(true);
        when(jsonDouble.getValue()).thenReturn(2.5);
        Object[] items = new Object[] { jsonLong, jsonDouble };
        when(jsonObjectMock.getItems()).thenReturn(items);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        Number[] result = (Number[]) numberArrayFactory.newInstance(Number[].class, jsonObjectMock, resolverMock);
        // THEN
        assertArrayEquals(new Number[] { 5L, 2.5 }, result, "Each JsonObject element should be converted to the type declared in its @type");
        assertSame(result, captor.getValue());
        verify(jsonLong).getType();
        verify(jsonLong).hasValue();
        verify(jsonLong).getValue();
        verify(jsonDouble).getType();
        verify(jsonDouble).hasValue();
        verify(jsonDouble).getValue();
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_nestedJsonObjectValues_unwrapsUntilNonJsonObject() {
        // GIVEN
        // Inner JsonObject holds the final String value
        JsonObject inner = mock(JsonObject.class);
        when(inner.getType()).thenReturn(String.class);
        when(inner.hasValue()).thenReturn(true);
        when(inner.getValue()).thenReturn("key");
        // Outer JsonObject wraps the inner one and declares a Map type (which we ignore in conversion)
        JsonObject outer = mock(JsonObject.class);
        when(outer.getType()).thenReturn(java.util.Map.class);
        when(outer.hasValue()).thenReturn(true);
        when(outer.getValue()).thenReturn(inner);
        Object[] items = new Object[] { outer };
        when(jsonObjectMock.getItems()).thenReturn(items);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        Object[] result = (Object[]) stringArrayFactory.newInstance(String[].class, jsonObjectMock, resolverMock);
        // THEN
        assertEquals(1, result.length);
        assertEquals("key", result[0], "The value should be the innermost non‑JsonObject value");
        assertSame(result, captor.getValue());
        // Verify the unwrapping sequence
        verify(outer).getType();
        verify(outer).hasValue();
        verify(outer).getValue();
        verify(inner).getType();
        verify(inner).hasValue();
        verify(inner).getValue();
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_jsonObjectWithoutExplicitType_usesComponentType() {
        // GIVEN
        JsonObject element = mock(JsonObject.class);
        // no @type
        when(element.getType()).thenReturn(null);
        when(element.hasValue()).thenReturn(true);
        when(element.getValue()).thenReturn("hello");
        Object[] items = new Object[] { element };
        when(jsonObjectMock.getItems()).thenReturn(items);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        String[] result = stringArrayFactory.newInstance(String[].class, jsonObjectMock, resolverMock);
        // THEN
        assertArrayEquals(new String[] { "hello" }, result);
        assertSame(result, captor.getValue());
        verify(element).getType();
        verify(element).hasValue();
        verify(element).getValue();
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_emptyItemsArray_returnsEmptyArray() {
        // GIVEN
        Object[] empty = new Object[0];
        when(jsonObjectMock.getItems()).thenReturn(empty);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // WHEN
        Object[] result = (Object[]) stringArrayFactory.newInstance(Object[].class, jsonObjectMock, resolverMock);
        // THEN
        assertEquals(0, result.length, "Result should be an empty array");
        assertSame(result, captor.getValue());
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_conversionExceptionFallsBackToSecondConversion() {
        // GIVEN
        Object[] items = new Object[] { "notANumber" };
        when(jsonObjectMock.getItems()).thenReturn(items);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // Simulate first conversion throwing, second conversion returning 0
        final boolean[] firstCall = { true };
        when(converterMock.convert(any(), any(Class.class))).thenAnswer(invocation -> {
            Object val = invocation.getArgument(0);
            Class<?> target = invocation.getArgument(1);
            if (val instanceof String && target == int.class) {
                if (firstCall[0]) {
                    firstCall[0] = false;
                    throw new IllegalArgumentException("cannot convert");
                }
                // fallback value
                return 0;
            }
            return val;
        });
        // WHEN
        int[] result = (int[]) intPrimitiveFactory.newInstance(int[].class, jsonObjectMock, resolverMock);
        // THEN
        assertArrayEquals(new int[] { 0 }, result, "Fallback conversion should produce 0");
        assertSame(result, captor.getValue());
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_wrapperComponentTypeConversion_convertsNumbersAndStrings() {
        // GIVEN
        Object[] items = new Object[] { 1L, "2" };
        when(jsonObjectMock.getItems()).thenReturn(items);
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        when(jsonObjectMock.setTarget(captor.capture())).thenAnswer(i -> i.getArgument(0));
        // Mock converter to perform the expected conversions
        when(converterMock.convert(1L, Integer.class)).thenReturn(1);
        when(converterMock.convert("2", Integer.class)).thenReturn(2);
        // WHEN
        Integer[] result = integerArrayFactory.newInstance(Integer[].class, jsonObjectMock, resolverMock);
        // THEN
        assertArrayEquals(new Integer[] { 1, 2 }, result);
        assertSame(result, captor.getValue());
        verify(converterMock).convert(1L, Integer.class);
        verify(converterMock).convert("2", Integer.class);
        verify(jsonObjectMock).getItems();
        verify(jsonObjectMock).setTarget(any());
        verifyNoMoreInteractions(jsonObjectMock);
    }

    @Test
    void newInstance_invalidItemsType_throwsIllegalArgumentException() {
        // GIVEN
        List<String> badItems = new ArrayList<>();
        badItems.add("a");
        badItems.add("b");
        // Force a wrong return type (List) by casting – this will cause a ClassCastException inside the
        // ArrayFactory, which we expect to be wrapped as IllegalArgumentException.
        when(jsonObjectMock.getItems()).thenReturn((Object[]) (Object) badItems);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> stringArrayFactory.newInstance(String[].class, jsonObjectMock, resolverMock), "Array.getLength on a non‑array should throw IllegalArgumentException");
        assertNotNull(ex.getMessage());
        verify(jsonObjectMock).getItems();
        verifyNoMoreInteractions(jsonObjectMock);
    }
}
