package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_newInstance_Test {

    private TestArrayFactory factory;

    /**
     * Simple concrete subclass that supplies the required abstract members.
     */
    private static class TestArrayFactory extends ArrayFactory<Integer[]> {

        TestArrayFactory() {
            super(Integer[].class);
        }

        @Override
        public Class<?> getType() {
            return Integer[].class;
        }

        @Override
        public boolean isObjectFinal() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestArrayFactory();
    }

    /**
     * Helper that creates a minimal concrete {@link ArrayFactory} for the required array type.
     */
    private static ArrayFactory<?> createFactory(Class<?> arrayClass) {
        // Use a raw ArrayFactory to avoid generic type‑argument mismatch.
        return new ArrayFactory(arrayClass) {

            @Override
            public Class<?> getType() {
                return arrayClass;
            }

            @Override
            public boolean isObjectFinal() {
                return false;
            }
        };
    }

    /* --------------------------------------------------------------------- */
    private static Object captureTarget(JsonObject jsonObject) {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(jsonObject).setTarget(captor.capture());
        return captor.getValue();
    }

    @Test
    void newInstance_whenItemsIsNull_returnsJsonObjectWithNullTarget() {
        // Arrange
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(null);
        when(jsonObject.setTarget(null)).thenReturn(jsonObject);
        // Act
        Object result = factory.newInstance(Integer[].class, jsonObject, resolver);
        // Assert
        assertNull(result, "Result should be null because target is null");
        verify(jsonObject).setTarget(null);
        verifyNoMoreInteractions(jsonObject, resolver, converter);
    }

    @Test
    void newInstance_whenItemsArrayProvided_convertsAndSetsArrayTarget() {
        // Arrange
        // mixture of Integer, String, and null
        Object[] rawItems = new Object[] { 1, "2", null };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(rawItems);
        // Capture the array passed to setTarget
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        when(jsonObject.setTarget(targetCaptor.capture())).thenReturn(jsonObject);
        // Converter should turn the String "2" into Integer 2; other values are returned unchanged.
        when(converter.convert(eq(1), eq(Integer.class))).thenReturn(1);
        when(converter.convert(eq("2"), eq(Integer.class))).thenReturn(2);
        // The fallback conversion (used in the catch block) can behave the same.
        when(converter.convert(any(), eq(Integer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Act
        Object result = factory.newInstance(Integer[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.getClass().isArray(), "Result must be an array");
        Object captured = targetCaptor.getValue();
        assertNotNull(captured, "Target array must not be null");
        assertTrue(captured.getClass().isArray(), "Target must be an array");
        // Verify array contents
        int length = Array.getLength(captured);
        assertEquals(3, length, "Array length should match input length");
        assertEquals(1, Array.get(captured, 0));
        assertEquals(2, Array.get(captured, 1));
        assertNull(Array.get(captured, 2));
        // Verify interactions
        verify(jsonObject).getItems();
        verify(jsonObject).setTarget(any());
        verify(resolver).getConverter();
        verify(converter).convert(eq(1), eq(Integer.class));
        verify(converter).convert(eq("2"), eq(Integer.class));
        verifyNoMoreInteractions(jsonObject, resolver, converter);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_arrayElementIsNull_storesNullInResult() {
        // Arrange
        Object[] items = new Object[] { null, "foo" };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // conversion of the string "foo" to String is a no‑op
        when(converter.convert(eq("foo"), eq(String.class))).thenReturn("foo");
        // Act
        Object result = createFactory(String[].class).newInstance(String[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertTrue(target.getClass().isArray());
        assertEquals(2, Array.getLength(target));
        assertNull(Array.get(target, 0));
        assertEquals("foo", Array.get(target, 1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_primitiveElementConversion_convertsStringToInt() {
        // Arrange
        Object[] items = new Object[] { "123" };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        when(converter.convert(eq("123"), eq(int.class))).thenReturn(123);
        // Act
        Object result = createFactory(int[].class).newInstance(int[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(123, Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_jsonObjectWithoutValue_usesComponentTypeForConversion() {
        // Arrange
        JsonObject inner = mock(JsonObject.class);
        when(inner.getType()).thenReturn(null);
        when(inner.hasValue()).thenReturn(false);
        // The outer JsonObject (the array element)
        JsonObject element = mock(JsonObject.class);
        when(element.getType()).thenReturn(null);
        when(element.hasValue()).thenReturn(false);
        // not used because hasValue() is false
        when(element.getValue()).thenReturn(inner);
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(new Object[] { element });
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // conversion of the JsonObject itself to Long (component type)
        when(converter.convert(eq(element), eq(Long.class))).thenReturn(42L);
        // Act
        Object result = createFactory(Long[].class).newInstance(Long[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(42L, Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_nestedJsonObject_convertsUsingInnermostDeclaredType() {
        // Arrange
        // innermost JsonObject: value = 7, type = Integer
        JsonObject innerMost = mock(JsonObject.class);
        when(innerMost.getType()).thenReturn(Integer.class);
        when(innerMost.hasValue()).thenReturn(true);
        when(innerMost.getValue()).thenReturn(7);
        // outer JsonObject: type = Double, value = innerMost
        JsonObject outer = mock(JsonObject.class);
        when(outer.getType()).thenReturn(Double.class);
        when(outer.hasValue()).thenReturn(true);
        when(outer.getValue()).thenReturn(innerMost);
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(new Object[] { outer });
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // final conversion to Double
        when(converter.convert(eq(7), eq(Double.class))).thenReturn(7.0);
        // Act
        Object result = createFactory(Double[].class).newInstance(Double[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(7.0, Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_arraySetThrows_usesFallbackConversion() {
        // Arrange
        Object[] items = new Object[] { "notANumber" };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // First call returns the original String (causing Array.set to fail),
        // second call returns the fallback int value.
        Mockito.doAnswer(new Answer<Object>() {

            private int count = 0;

            @Override
            public Object answer(InvocationOnMock inv) {
                return (count++ == 0) ? inv.getArgument(0) : 0;
            }
        }).when(converter).convert(eq("notANumber"), eq(int.class));
        // Act
        Object result = createFactory(int[].class).newInstance(int[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(0, Array.get(target, 0));
        // Verify that convert was invoked twice (once before the exception, once in the catch block)
        verify(converter, times(2)).convert(eq("notANumber"), eq(int.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_emptyItemsArray_createsEmptyTargetArray() {
        // Arrange
        Object[] items = new Object[0];
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // Act
        Object result = createFactory(String[].class).newInstance(String[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertTrue(target.getClass().isArray());
        assertEquals(0, Array.getLength(target));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_jsonObjectExplicitTypeNullValue_convertsNullToComponentType() {
        // Arrange
        JsonObject element = mock(JsonObject.class);
        when(element.getType()).thenReturn(Long.class);
        when(element.hasValue()).thenReturn(true);
        when(element.getValue()).thenReturn(null);
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(new Object[] { element });
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        when(converter.convert(isNull(), eq(Long.class))).thenReturn(null);
        // Act
        Object result = createFactory(Long[].class).newInstance(Long[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertNull(Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_jsonObjectExplicitTypeWithPrimitiveValue_convertsCorrectly() {
        // Arrange
        JsonObject element = mock(JsonObject.class);
        when(element.getType()).thenReturn(Double.class);
        when(element.hasValue()).thenReturn(true);
        // Integer value
        when(element.getValue()).thenReturn(3);
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(new Object[] { element });
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        when(converter.convert(eq(3), eq(Double.class))).thenReturn(3.0);
        // Act
        Object result = createFactory(Double[].class).newInstance(Double[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(3.0, Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_mixedConversionWithoutJsonObject_convertsAllToBoolean() {
        // Arrange
        Object[] items = new Object[] { "true", 1, "false" };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        when(converter.convert(eq("true"), eq(Boolean.class))).thenReturn(true);
        when(converter.convert(eq(1), eq(Boolean.class))).thenReturn(true);
        when(converter.convert(eq("false"), eq(Boolean.class))).thenReturn(false);
        // Act
        Object result = createFactory(Boolean[].class).newInstance(Boolean[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(3, Array.getLength(target));
        assertEquals(true, Array.get(target, 0));
        assertEquals(true, Array.get(target, 1));
        assertEquals(false, Array.get(target, 2));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_primitiveComponentAlreadyCorrectInstance_storesWithoutConversion() {
        // Arrange
        Object[] items = new Object[] { new Integer(7) };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // No conversion needed – we do not stub converter at all
        // Act
        Object result = createFactory(int[].class).newInstance(int[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(7, Array.get(target, 0));
        // Ensure conversion was *not* invoked for the primitive value
        verify(converter, never()).convert(any(), any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_objectArrayJsonObjectLackingExplicitType_usesComponentType() {
        // Arrange
        JsonObject element = mock(JsonObject.class);
        when(element.getType()).thenReturn(null);
        when(element.hasValue()).thenReturn(true);
        when(element.getValue()).thenReturn("hello");
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(new Object[] { element });
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        when(converter.convert(eq("hello"), eq(Object.class))).thenReturn("hello");
        // Act
        Object result = createFactory(Object[].class).newInstance(Object[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals("hello", Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_primitiveArrayNullValue_fallbackConversionSuppliesDefault() {
        // Arrange
        Object[] items = new Object[] { null };
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(items);
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // First conversion throws, second returns default 0
        Mockito.doAnswer(new Answer<Object>() {

            private int count = 0;

            @Override
            public Object answer(InvocationOnMock inv) {
                if (count++ == 0) {
                    throw new IllegalArgumentException("null not allowed");
                }
                return 0;
            }
        }).when(converter).convert(isNull(), eq(int.class));
        // Act
        Object result = createFactory(int[].class).newInstance(int[].class, jsonObject, resolver);
        // Assert
        assertNotNull(result);
        Object target = captureTarget(jsonObject);
        assertEquals(1, Array.getLength(target));
        assertEquals(0, Array.get(target, 0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void newInstance_itemsNotArray_propagatesIllegalArgumentException() {
        // Arrange
        List<String> list = new ArrayList<>(List.of("a", "b"));
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        when(jsonObject.getItems()).thenReturn(list.toArray());
        when(jsonObject.setTarget(any())).thenReturn(jsonObject);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> createFactory(String[].class).newInstance(String[].class, jsonObject, resolver));
    }
}
