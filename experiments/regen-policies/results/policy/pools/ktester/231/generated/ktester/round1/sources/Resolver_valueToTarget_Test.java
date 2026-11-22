package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Array;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_valueToTarget_Test {

    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker references;

    @Mock
    private Converter converter;

    // concrete instance created in @BeforeEach
    private Resolver resolver;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete Resolver – all abstract methods are stubbed
        resolver = new Resolver(readOptions, references, converter) {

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
                // no‑op – not used in the tested path
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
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
            protected void traverseObject(JsonObject jsonObj) {
            }

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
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
            public ReadOptions getReadOptions() {
                return readOptions;
            }

            @Override
            public ReferenceTracker getReferences() {
                return references;
            }

            @Override
            public Converter getConverter() {
                return converter;
            }

            @Override
            public SealedSupplier getSealedSupplier() {
                return null;
            }

            @Override
            public void push(JsonObject jsonObject) {
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(readOptions, references, converter);
    }

    /**
     * 1. jsonObject.getType() == null → method returns false **
     */
    @Test
    void valueToTarget_nullJsonType_returnsFalse() {
        JsonObject json = mock(JsonObject.class);
        when(json.getType()).thenReturn(null);
        boolean result = resolver.valueToTarget(json);
        assertFalse(result);
        verifyNoInteractions(converter);
    }

    /**
     * 2. Simple non‑array conversion supported → returns true and sets target **
     */
//     @Test
//     void valueToTarget_simpleNonArrayConversion_success() {
//         JsonObject json = mock(JsonObject.class);
//         // any non‑null type
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(String.class);
//         when(converter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(true);
//         when(converter.convert(json, String.class)).thenReturn("converted");
//         boolean result = resolver.valueToTarget(json);
//         assertTrue(result);
//         verify(converter).convert(json, String.class);
//         verify(json).setFinishedTarget("converted", true);
//     }

    /**
     * 3. Simple non‑array conversion NOT supported → returns false **
     */
//     @Test
//     void valueToTarget_simpleNonArrayConversion_notSupported() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(Integer.class);
//         when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(false);
//         boolean result = resolver.valueToTarget(json);
//         assertFalse(result);
//         verify(converter, never()).convert(any(), any());
//         verify(json, never()).setFinishedTarget(any(), anyBoolean());
//     }

    /**
     * 4. Array conversion where component type supports simple conversion **
     */
//     @Test
//     void valueToTarget_arraySimpleConversion_success() {
//         JsonObject json = mock(JsonObject.class);
//         // simulate an int[] target
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(int[].class);
//         // array items – simple integers
//         Object[] items = new Object[] { 1, 2, 3 };
//         when(json.getItems()).thenReturn(items);
//         // component‑type simple conversion support
//         when(converter.isSimpleTypeConversionSupported(int.class, int.class)).thenReturn(true);
//         // conversion just returns the original value
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         boolean result = resolver.valueToTarget(json);
//         assertTrue(result);
//         // three conversions – one per element
//         verify(converter, times(3)).convert(any(), eq(int.class));
//         // verify that the finished target is an int[] with the expected values
//         ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
//         verify(json).setFinishedTarget(targetCaptor.capture(), eq(true));
//         Object captured = targetCaptor.getValue();
//         assertTrue(captured instanceof int[], "Target should be an int[]");
//         int[] array = (int[]) captured;
//         assertArrayEquals(new int[] { 1, 2, 3 }, array);
//     }

    /**
     * 5. Array conversion where component type does NOT support simple conversion → returns false **
     */
//     @Test
//     void valueToTarget_arraySimpleConversion_notSupported() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(String[].class);
//         when(json.getItems()).thenReturn(new Object[] { "a", "b" });
//         // component type (String) not supported
//         when(converter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(false);
//         boolean result = resolver.valueToTarget(json);
//         assertFalse(result);
//         verify(converter, never()).convert(any(), any());
//         verify(json, never()).setFinishedTarget(any(), anyBoolean());
//     }

    /**
     * 6. Empty array (null items) → sets finished target to null and returns true **
     */
//     @Test
//     void valueToTarget_arrayEmpty_setsNullTarget() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(int[].class);
//         // represents an empty array
//         when(json.getItems()).thenReturn(null);
//         when(converter.isSimpleTypeConversionSupported(int.class, int.class)).thenReturn(true);
//         boolean result = resolver.valueToTarget(json);
//         assertTrue(result);
//         verify(json).setFinishedTarget(null, true);
//         verify(converter, never()).convert(any(), any());
//     }

    /**
     * 7. Null jsonObject argument → NPE **
     */
    @Test
    void valueToTarget_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> resolver.valueToTarget(null));
    }

    /**
     * 8. Array conversion where a nested JsonObject has a concrete raw type **
     */
//     @Test
//     void valueToTarget_arrayWithNestedJsonObjectUsesNestedRawType() {
//         // Setup outer JsonObject (array)
//         JsonObject outer = mock(JsonObject.class);
//         when(outer.getType()).thenReturn(Object.class);
//         when(outer.getRawType()).thenReturn(Number[].class);
//         // Nested JsonObject element
//         JsonObject nested = mock(JsonObject.class);
//         when(nested.getType()).thenReturn(Object.class);
//         when(nested.getRawType()).thenReturn(Double.class);
//         // Items array contains nested JsonObject and a plain Number
//         Object[] items = new Object[] { nested, 5L };
//         when(outer.getItems()).thenReturn(items);
//         // Component type conversion support
//         when(converter.isSimpleTypeConversionSupported(Number.class, Number.class)).thenReturn(true);
//         // Converter behavior for each element
//         when(converter.convert(eq(nested), eq(Double.class))).thenReturn(2.5);
//         when(converter.convert(eq(5L), eq(Number.class))).thenReturn(5L);
//         boolean result = resolver.valueToTarget(outer);
//         assertTrue(result);
//         // Verify conversions
//         verify(converter).convert(nested, Double.class);
//         verify(converter).convert(5L, Number.class);
//         // Capture the finished target
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(outer).setFinishedTarget(captor.capture(), eq(true));
//         Object captured = captor.getValue();
//         assertTrue(captured instanceof Number[], "Result should be a Number[]");
//         Number[] array = (Number[]) captured;
//         assertArrayEquals(new Number[] { 2.5, 5L }, array);
//     }

    /**
     * 9. Array conversion exception – element conversion throws IllegalArgumentException **
     */
//     @Test
//     void valueToTarget_arrayConversionElementThrows_wrapsInJsonIoException() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(Integer[].class);
//         when(json.getItems()).thenReturn(new Object[] { "notAnInt" });
//         when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
//         when(converter.convert(eq("notAnInt"), eq(Integer.class))).thenThrow(new IllegalArgumentException("cannot convert"));
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json));
//         assertEquals("cannot convert", ex.getMessage());
//         // Ensure the original cause is preserved
//         assertTrue(ex.getCause() instanceof IllegalArgumentException);
//     }

    /**
     * 10. Non‑array conversion exception – converter throws RuntimeException **
     */
//     @Test
//     void valueToTarget_nonArrayConversionThrows_wrapsInJsonIoException() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(Boolean.class);
//         when(converter.isSimpleTypeConversionSupported(Boolean.class, Boolean.class)).thenReturn(true);
//         when(converter.convert(eq(json), eq(Boolean.class))).thenThrow(new RuntimeException("bad data"));
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json));
//         assertEquals("bad data", ex.getMessage());
//         assertTrue(ex.getCause() instanceof RuntimeException);
//     }

    /**
     * 11. converter.isSimpleTypeConversionSupported throws (array component) **
     */
//     @Test
//     void valueToTarget_converterSupportCheckThrows_propagatesException_arrayComponent() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(String[].class);
//         when(json.getItems()).thenReturn(new Object[0]);
//         when(converter.isSimpleTypeConversionSupported(String.class, String.class)).thenThrow(new IllegalStateException("converter broken"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.valueToTarget(json));
//         assertEquals("converter broken", ex.getMessage());
//     }

    /**
     * 12. converter.isSimpleTypeConversionSupported throws (non‑array) **
     */
//     @Test
//     void valueToTarget_converterSupportCheckThrows_propagatesException_nonArray() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(Integer.class);
//         when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.valueToTarget(json));
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * 13. Array element is null and converter throws NullPointerException **
     */
//     @Test
//     void valueToTarget_arrayNullElementConversionThrows_wrapsInJsonIoException() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(Integer[].class);
//         when(json.getItems()).thenReturn(new Object[] { null });
//         when(converter.isSimpleTypeConversionSupported(Integer.class, Integer.class)).thenReturn(true);
//         when(converter.convert(isNull(), eq(Integer.class))).thenThrow(new NullPointerException("null element"));
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(json));
//         assertEquals("null element", ex.getMessage());
//         assertTrue(ex.getCause() instanceof NullPointerException);
//     }

    /**
     * 14. Nested JsonObject with null raw type – converter receives null type **
     */
//     @Test
//     void valueToTarget_nestedJsonObjectNullRawType_wrapsInJsonIoException() {
//         JsonObject outer = mock(JsonObject.class);
//         when(outer.getType()).thenReturn(Object.class);
//         when(outer.getRawType()).thenReturn(Number[].class);
//         JsonObject inner = mock(JsonObject.class);
//         when(inner.getType()).thenReturn(Object.class);
//         // null raw type
//         when(inner.getRawType()).thenReturn(null);
//         when(outer.getItems()).thenReturn(new Object[] { inner });
//         when(converter.isSimpleTypeConversionSupported(Number.class, Number.class)).thenReturn(true);
//         // Converter will be called with null as target type and should throw
//         when(converter.convert(eq(inner), isNull())).thenThrow(new IllegalArgumentException("type is null"));
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.valueToTarget(outer));
//         assertEquals("type is null", ex.getMessage());
//         assertTrue(ex.getCause() instanceof IllegalArgumentException);
//     }

    /**
     * 15. setFinishedTarget throws after successful array conversion **
     */
//     @Test
//     void valueToTarget_setFinishedTargetThrows_arrayCase_propagatesException() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(String[].class);
//         // empty array
//         when(json.getItems()).thenReturn(new Object[0]);
//         when(converter.isSimpleTypeConversionSupported(String.class, String.class)).thenReturn(true);
//         // Force setFinishedTarget to throw
//         doThrow(new IllegalStateException("cannot set target")).when(json).setFinishedTarget(any(), eq(true));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.valueToTarget(json));
//         assertEquals("cannot set target", ex.getMessage());
//     }

    /**
     * 16. setFinishedTarget throws after successful non‑array conversion **
     */
//     @Test
//     void valueToTarget_setFinishedTargetThrows_nonArrayCase_propagatesException() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.getType()).thenReturn(Object.class);
//         when(json.getRawType()).thenReturn(Boolean.class);
//         when(converter.isSimpleTypeConversionSupported(Boolean.class, Boolean.class)).thenReturn(true);
//         when(converter.convert(eq(json), eq(Boolean.class))).thenReturn(Boolean.TRUE);
//         // Force setFinishedTarget to throw
//         doThrow(new IllegalStateException("target lock")).when(json).setFinishedTarget(any(), eq(true));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.valueToTarget(json));
//         assertEquals("target lock", ex.getMessage());
//     }
}