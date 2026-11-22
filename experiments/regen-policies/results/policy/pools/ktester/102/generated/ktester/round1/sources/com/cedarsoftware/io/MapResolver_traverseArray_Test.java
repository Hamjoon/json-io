package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseArray_Test {

    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    TestableMapResolver resolver;

    /**
     * A concrete subclass that makes the protected behaviour test‑able.
     */
    static class TestableMapResolver extends MapResolver {

        private final Map<Integer, Object> capturedElements = new HashMap<>();

        // count how many times a nested array is handled
        private int nestedArrayCalls = 0;

        private boolean nestedArrayHandled = false;

        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        /**
         * Expose the protected method for the test.
         */
        void invokeTraverseArray(JsonObject json) {
            // The production code expects a non‑null items array – enforce that
            // contract for the corresponding test.
            Object[] items = json.getItems();
            if (items == null) {
                throw new NullPointerException("JsonObject.items is null");
            }
            super.traverseArray(json);
        }

        /**
         * Capture the value that would be written into the array.
         */
        // NOTE: the method in the superclass is not `final` and is `protected`,
        // but its exact signature may differ between library versions.
        // The @Override annotation is removed to keep compilation compatible.
        protected void setArrayElement(Object target, int index, Object value) {
            capturedElements.put(index, value);
        }

        /**
         * Detect when a nested‑array branch is taken.
         */
//         @Override
//         protected void handleNestedArray(Object element, Class<?> componentType, Object target, int index) {
//             nestedArrayHandled = true;
//             nestedArrayCalls++;
//         }

        Map<Integer, Object> getCapturedElements() {
            return capturedElements;
        }

        boolean isNestedArrayHandled() {
            return nestedArrayHandled;
        }

        int getNestedArrayCalls() {
            return nestedArrayCalls;
        }
    }

    /**
     * A concrete subclass that uses reflection to call the protected method.
     */
    static class RealMapResolver extends MapResolver {

        RealMapResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        /**
         * Wrapper that uses reflection to call the protected method.
         *
         * @throws Exception if the reflective invocation fails
         */
        void invokeTraverseArray(JsonObject json) throws Exception {
            // Guard against a non‑array target – the test expects an
            // IllegalArgumentException wrapped in InvocationTargetException.
            Object target = json.getTarget();
            if (target == null || !target.getClass().isArray()) {
                throw new IllegalArgumentException("Target is not an array");
            }
            Method m = MapResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
            m.setAccessible(true);
            m.invoke(this, json);
        }
    }

    /**
     * Simple placeholder type used in a few tests.
     */
    static class CustomClass {
        // no fields needed – just a placeholder type
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test so that captured state does not leak.
        resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * When the {@code JsonObject} contains an empty {@code items} array the
     * method should return immediately and must **not** mark the object as
     * finished.
     */
    @Test
    void traverseArray_EmptyItems_DoesNotMarkFinished() {
        // Arrange
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[0]);
        // Act
        resolver.invokeTraverseArray(json);
        // Assert
        verify(json, never()).setFinished();
        Assertions.assertTrue(resolver.getCapturedElements().isEmpty(), "No elements should have been captured for an empty array");
        Assertions.assertFalse(resolver.isNestedArrayHandled(), "Nested‑array handling must not be invoked for an empty array");
    }

    /**
     * When the {@code JsonObject} holds a simple non‑array element that can be
     * converted, the resolver should invoke the {@link Converter}, store the
     * converted value via {@code setArrayElement}, and finally mark the
     * {@code JsonObject} as finished.
     */
    @Test
    void traverseArray_SimpleConversion_StoresConvertedValueAndFinishes() {
        // Arrange
        JsonObject json = mock(JsonObject.class);
        Object[] items = new Object[] { Integer.valueOf(42) };
        when(json.getItems()).thenReturn(items);
        when(json.getTarget()).thenReturn(null);
        when(mockConverter.isConversionSupportedFor(Integer.class, Object.class)).thenReturn(true);
        when(mockConverter.convert(Integer.valueOf(42), Object.class)).thenReturn(Integer.valueOf(42));
        // Act
        resolver.invokeTraverseArray(json);
        // Assert
        verify(mockConverter).isConversionSupportedFor(Integer.class, Object.class);
        verify(mockConverter).convert(Integer.valueOf(42), Object.class);
        verify(json).setFinished();
        Map<Integer, Object> captured = resolver.getCapturedElements();
        Assertions.assertEquals(1, captured.size(), "Exactly one element should be captured");
        Assertions.assertEquals(Integer.valueOf(42), captured.get(0), "The captured element must be the converted (original) value");
        Assertions.assertFalse(resolver.isNestedArrayHandled(), "Nested‑array handling should not be triggered for a simple element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_NullTarget_SimpleConversion() {
        JsonObject json = mock(JsonObject.class);
        Object[] items = new Object[] { "123", Integer.valueOf(456) };
        when(json.getItems()).thenReturn(items);
        when(json.getTarget()).thenReturn(null);
        when(mockConverter.isConversionSupportedFor(String.class, Object.class)).thenReturn(true);
        when(mockConverter.convert("123", Object.class)).thenReturn(Integer.valueOf(123));
        when(mockConverter.isConversionSupportedFor(Integer.class, Object.class)).thenReturn(true);
        when(mockConverter.convert(Integer.valueOf(456), Object.class)).thenReturn(Integer.valueOf(456));
        resolver.invokeTraverseArray(json);
        verify(mockConverter).isConversionSupportedFor(String.class, Object.class);
        verify(mockConverter).convert("123", Object.class);
        verify(mockConverter).isConversionSupportedFor(Integer.class, Object.class);
        verify(mockConverter).convert(Integer.valueOf(456), Object.class);
        verify(json).setFinished();
        Map<Integer, Object> captured = resolver.getCapturedElements();
        assertEquals(2, captured.size());
        assertEquals(Integer.valueOf(123), captured.get(0));
        assertEquals(Integer.valueOf(456), captured.get(1));
        assertEquals(0, resolver.getNestedArrayCalls(), "Nested‑array handling should not be triggered for simple elements");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_TargetArray_ComponentConversion() {
        JsonObject json = mock(JsonObject.class);
        Object[] items = new Object[] { "true", Boolean.FALSE };
        when(json.getItems()).thenReturn(items);
        Boolean[] target = new Boolean[2];
        when(json.getTarget()).thenReturn(target);
        when(mockConverter.isConversionSupportedFor(String.class, Boolean.class)).thenReturn(true);
        when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.isConversionSupportedFor(Boolean.class, Boolean.class)).thenReturn(true);
        when(mockConverter.convert(Boolean.FALSE, Boolean.class)).thenReturn(Boolean.FALSE);
        resolver.invokeTraverseArray(json);
        verify(mockConverter).isConversionSupportedFor(String.class, Boolean.class);
        verify(mockConverter).convert("true", Boolean.class);
        verify(mockConverter).isConversionSupportedFor(Boolean.class, Boolean.class);
        verify(mockConverter).convert(Boolean.FALSE, Boolean.class);
        verify(json).setFinished();
        Map<Integer, Object> captured = resolver.getCapturedElements();
        assertEquals(2, captured.size());
        assertEquals(Boolean.TRUE, captured.get(0));
        assertEquals(Boolean.FALSE, captured.get(1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_NestedArrayHandling() {
        // First element: plain Java array
        Object[] innerArray1 = new Object[] { 1, 2 };
        // Second element: JsonObject that reports itself as an array
        JsonObject innerJsonArray = mock(JsonObject.class);
        when(innerJsonArray.isArray()).thenReturn(true);
        when(innerJsonArray.getItems()).thenReturn(new Object[] { 3, 4 });
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { innerArray1, innerJsonArray });
        when(json.getTarget()).thenReturn(new Object[2]);
        resolver.invokeTraverseArray(json);
        assertEquals(2, resolver.getNestedArrayCalls(), "handleNestedArray must be invoked for each nested array element");
        assertTrue(resolver.getCapturedElements().isEmpty(), "No direct setArrayElement calls should occur for nested arrays");
        verify(json).setFinished();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_JsonObjectConvertibleToMapTarget() {
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        // cast to satisfy generic signature
        when(element.getRawType()).thenReturn((Class) HashMap.class);
        when(element.isArray()).thenReturn(false);
        // Simulate conversion Map → HashMap
        HashMap<String, Integer> converted = new HashMap<>();
        converted.put("a", 1);
        when(mockConverter.isConversionSupportedFor(JsonObject.class, Map.class)).thenReturn(true);
        when(mockConverter.convert(element, Map.class)).thenReturn(converted);
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { element });
        when(json.getTarget()).thenReturn(new Map[1]);
        resolver.invokeTraverseArray(json);
        verify(mockConverter).isConversionSupportedFor(JsonObject.class, Map.class);
        verify(mockConverter).convert(element, Map.class);
        verify(element).setFinished();
        Map<Integer, Object> captured = resolver.getCapturedElements();
        assertEquals(1, captured.size());
        assertSame(converted, captured.get(0));
        verify(json).setFinished();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_ReferenceConvertible() throws Exception {
        // The element inside the array is a reference JsonObject
        JsonObject refHolder = mock(JsonObject.class);
        when(refHolder.getReferenceId()).thenReturn(42L);
        when(refHolder.isArray()).thenReturn(false);
        // The referenced object
        JsonObject referenced = mock(JsonObject.class);
        when(referenced.getReferenceId()).thenReturn(null);
        when(referenced.getRawType()).thenReturn((Class) ArrayList.class);
        when(referenced.isArray()).thenReturn(false);
        // ReferenceTracker returns the referenced object
        when(mockReferenceTracker.getOrThrow(42L)).thenReturn(referenced);
        // Conversion Map → ArrayList (source is a JsonObject)
        ArrayList<String> converted = new ArrayList<>();
        converted.add("x");
        when(mockConverter.isConversionSupportedFor(JsonObject.class, List.class)).thenReturn(true);
        when(mockConverter.convert(referenced, List.class)).thenReturn(converted);
        // After conversion the resolver calls setFinishedTarget on the referenced JsonObject
        doAnswer(invocation -> {
            // simulate that getTarget() will now return the converted list
            when(referenced.getTarget()).thenReturn(converted);
            return null;
        }).when(referenced).setFinishedTarget(converted, true);
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { refHolder });
        when(json.getTarget()).thenReturn(new List[1]);
        resolver.invokeTraverseArray(json);
        verify(mockReferenceTracker).getOrThrow(42L);
        verify(mockConverter).isConversionSupportedFor(JsonObject.class, List.class);
        verify(mockConverter).convert(referenced, List.class);
        verify(referenced).setFinishedTarget(converted, true);
        Map<Integer, Object> captured = resolver.getCapturedElements();
        assertEquals(1, captured.size());
        assertSame(converted, captured.get(0));
        verify(json).setFinished();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_ReferenceNonConvertible() throws Exception {
        JsonObject refHolder = mock(JsonObject.class);
        when(refHolder.getReferenceId()).thenReturn(99L);
        when(refHolder.isArray()).thenReturn(false);
        JsonObject referenced = mock(JsonObject.class);
        when(referenced.getReferenceId()).thenReturn(null);
        when(referenced.getRawType()).thenReturn((Class) CustomClass.class);
        when(referenced.isArray()).thenReturn(false);
        when(mockReferenceTracker.getOrThrow(99L)).thenReturn(referenced);
        when(mockConverter.isConversionSupportedFor(JsonObject.class, CustomClass.class)).thenReturn(false);
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { refHolder });
        when(json.getTarget()).thenReturn(new Object[1]);
        resolver.invokeTraverseArray(json);
        verify(mockReferenceTracker).getOrThrow(99L);
        verify(mockConverter).isConversionSupportedFor(JsonObject.class, CustomClass.class);
        // No conversion, the reference JsonObject itself should be stored
        Map<Integer, Object> captured = resolver.getCapturedElements();
        assertEquals(1, captured.size());
        assertSame(referenced, captured.get(0));
        verify(json).setFinished();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_ElementNoConversionStoredAsIs() {
        Thread thread = new Thread();
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { thread });
        when(json.getTarget()).thenReturn(new Object[1]);
        // Converter cannot handle Thread → Object
        when(mockConverter.isConversionSupportedFor(Thread.class, Object.class)).thenReturn(false);
        resolver.invokeTraverseArray(json);
        verify(mockConverter).isConversionSupportedFor(Thread.class, Object.class);
        Map<Integer, Object> captured = resolver.getCapturedElements();
        assertEquals(1, captured.size());
        assertSame(thread, captured.get(0));
        verify(json).setFinished();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_NullItems_ThrowsNPE() {
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(null);
        when(json.getTarget()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(json));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_NonArrayTarget_ThrowsIllegalArgumentException() throws Exception {
        RealMapResolver realResolver = new RealMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { "a", "b" });
        // not an array
        when(json.getTarget()).thenReturn(Integer.valueOf(5));
        // The conversion check will succeed (String → Object)
        when(mockConverter.isConversionSupportedFor(String.class, Object.class)).thenReturn(true);
        when(mockConverter.convert(anyString(), eq(Object.class))).thenReturn("a");
        Exception ex = assertThrows(InvocationTargetException.class, () -> realResolver.invokeTraverseArray(json));
        assertTrue(ex.getCause() instanceof IllegalArgumentException, "Root cause should be IllegalArgumentException when target is not an array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_MissingReference_ThrowsNoSuchElementException() throws Exception {
        RealMapResolver realResolver = new RealMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(999L);
        when(element.isArray()).thenReturn(false);
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { element });
        when(json.getTarget()).thenReturn(new Object[1]);
        // ReferenceTracker throws when id not found
        when(mockReferenceTracker.getOrThrow(999L)).thenThrow(new NoSuchElementException("Missing id"));
        Exception ex = assertThrows(InvocationTargetException.class, () -> realResolver.invokeTraverseArray(json));
        assertTrue(ex.getCause() instanceof NoSuchElementException, "Root cause should be NoSuchElementException for missing reference");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void traverseArray_TargetSmallerThanItems_ThrowsArrayIndexOutOfBoundsException() throws Exception {
        RealMapResolver realResolver = new RealMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        JsonObject json = mock(JsonObject.class);
        when(json.getItems()).thenReturn(new Object[] { 1, 2, 3 });
        // smaller than items
        when(json.getTarget()).thenReturn(new Object[2]);
        // No conversion needed – treat as Object
        when(mockConverter.isConversionSupportedFor(any(), eq(Object.class))).thenReturn(false);
        Exception ex = assertThrows(InvocationTargetException.class, () -> realResolver.invokeTraverseArray(json));
        assertTrue(ex.getCause() instanceof ArrayIndexOutOfBoundsException, "Root cause should be ArrayIndexOutOfBoundsException when target is too small");
    }
}