package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseFields_Test {

    /**
     * Mocks shared by all tests
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferences;

    @Mock
    Converter mockConverter;

    /**
     * The resolver under test – created fresh for each test
     */
    MapResolver resolver;

    /* -------------------------------------------------
       Utility matcher for JsonObject that wraps a specific array
       ------------------------------------------------- */
    private static class JsonObjectArrayMatcher implements ArgumentMatcher<JsonObject> {

        private final Object[] expected;

        JsonObjectArrayMatcher(Object[] expected) {
            this.expected = expected;
        }

        @Override
        public boolean matches(JsonObject argument) {
            return argument != null && Arrays.equals(expected, (Object[]) argument.getJsonArray());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The protected constructor can be called because the test class is in the same package.
        resolver = new MapResolver(mockReadOptions, mockReferences, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockReadOptions, mockReferences, mockConverter);
    }

    /**
     * Helper to create a JsonObject with a single entry
     */
    private JsonObject jsonObjectWithEntry(String key, Object value) {
        JsonObject jo = new JsonObject();
        jo.put(key, value);
        return jo;
    }

    @Test
    void traverseFields_nullTargetAndNullValue_putsNull() {
        JsonObject json = new JsonObject();
        // target == null → injectorMap == null
        json.setTarget(null);
        // rhs == null branch
        json.put("field", null);
        resolver.traverseFields(json);
        assertTrue(json.containsKey("field"));
        assertNull(json.get("field"));
        // target is cleared by the method
        assertNull(json.getTarget());
    }

    @Test
    void traverseFields_arrayValue_pushesArrayAndKeepsReference() {
        // target non‑null so we go through injectorMap lookup (return null for simplicity)
        Object dummyTarget = new Object();
        JsonObject json = new JsonObject();
        json.setTarget(dummyTarget);
        Object[] array = new Object[] { "a", "b" };
        json.put("arr", array);
        // spy the resolver to verify push(...)
        MapResolver spyResolver = spy(resolver);
        spyResolver.traverseFields(json);
        // verify that push was called with a JsonObject that wraps the same array
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(spyResolver, times(1)).push(captor.capture());
        JsonObject pushed = captor.getValue();
        assertNotNull(pushed);
        assertArrayEquals(array, (Object[]) pushed.getJsonArray());
        // the original map entry must still contain the original array reference
        assertSame(array, json.get("arr"));
    }

    @Test
    void traverseFields_injectorNonReferenceable_convertsValueAndContinues() {
        // Prepare injector that reports a non‑referenceable class (e.g., Integer)
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Integer.class);
        Map<String, Injector> injectorMap = Collections.singletonMap("num", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        when(mockReadOptions.isNonReferenceableClass(Integer.class)).thenReturn(true);
        when(mockConverter.convert("5", Integer.class)).thenReturn(42);
        // JsonObject that will be the RHS
        JsonObject inner = new JsonObject();
        // original value before conversion
        inner.setValue("5");
        JsonObject json = new JsonObject();
        // non‑null target → injectorMap is looked‑up
        json.setTarget(new Object());
        json.put("num", inner);
        resolver.traverseFields(json);
        // conversion should have been applied to the inner JsonObject
        assertEquals(42, inner.getValue());
        // No further processing for this entry – the map still contains the same JsonObject
        assertSame(inner, json.get("num"));
    }

    @Test
    void traverseFields_jsonObjectWithReference_replacesWithReferenceObject() {
        // Prepare a JsonObject RHS that has a reference id
        JsonObject refTarget = new JsonObject();
        refTarget.put("id", 123);
        JsonObject rhs = new JsonObject();
        // simulate @ref: 1
        rhs.setReferenceId(1L);
        // mock the reference tracker to return the referenced object
        when(mockReferences.get(1L)).thenReturn(refTarget);
        JsonObject json = new JsonObject();
        // non‑null target
        json.setTarget(new Object());
        json.put("refField", rhs);
        resolver.traverseFields(json);
        // The entry should now point to the referenced JsonObject
        assertSame(refTarget, json.get("refField"));
        // Verify that push was *not* called for this entry
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        verify(spy, never()).push(any());
    }

    @Test
    void traverseFields_jsonObjectWithoutReference_pushesIt() {
        // JsonObject RHS without reference id and without injector
        JsonObject inner = new JsonObject();
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("obj", inner);
        // spy to verify push
        MapResolver spyResolver = spy(resolver);
        spyResolver.traverseFields(json);
        verify(spyResolver, times(1)).push(inner);
        // The map entry should still contain the original JsonObject
        assertSame(inner, json.get("obj"));
    }

    @Test
    void traverseFields_injectorPrimitiveConversion_appliesConverter() {
        // Injector for a primitive type (int)
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) int.class);
        Map<String, Injector> injectorMap = Collections.singletonMap("prim", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        when(mockConverter.convert(10L, int.class)).thenReturn(10);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // rhs is a Long, needs conversion to int
        json.put("prim", 10L);
        resolver.traverseFields(json);
        assertEquals(10, json.get("prim"));
    }

    @Test
    void traverseFields_injectorStringEmpty_convertsToNull() {
        // Injector for a non‑String field (Integer) – empty string should become null
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Integer.class);
        Map<String, Injector> injectorMap = Collections.singletonMap("empty", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // blank string
        json.put("empty", "   ");
        resolver.traverseFields(json);
        assertNull(json.get("empty"));
    }

    /* ----------------------------------------------------------------------
       1. Null RHS – target non‑null, value null
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_nullRhs_targetNonNull_putsNullAndClearsTarget() {
        JsonObject json = new JsonObject();
        // non‑null target → injectorMap will be looked up (but we return null)
        json.setTarget(new Object());
        // RHS is null
        json.put("field", null);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        resolver.traverseFields(json);
        assertTrue(json.containsKey("field"));
        assertNull(json.get("field"));
        assertNull(json.getTarget(), "target must be cleared after traversal");
    }

    /* ----------------------------------------------------------------------
       2. Array RHS – target non‑null
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_arrayRhs_targetNonNull_pushesArrayAndKeepsReference() {
        Object[] array = new Object[] { "a", "b" };
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("arr", array);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        // Verify push was called with a JsonObject that wraps the same array
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(spy, times(1)).push(captor.capture());
        JsonObject pushed = captor.getValue();
        assertNotNull(pushed);
        assertArrayEquals(array, (Object[]) pushed.getJsonArray());
        // Original map entry must still reference the original array object
        assertSame(array, json.get("arr"));
        assertNull(json.getTarget());
    }

    /* ----------------------------------------------------------------------
       3. JsonObject with non‑referenceable class (conversion & continue)
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_jsonObjectNonReferenceable_convertsAndSkipsFurtherProcessing() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Integer.class);
        Map<String, Injector> map = Collections.singletonMap("field", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(Integer.class)).thenReturn(true);
        when(mockConverter.convert("123", Integer.class)).thenReturn(123);
        JsonObject inner = new JsonObject();
        // raw string
        inner.setValue("123");
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("field", inner);
        resolver.traverseFields(json);
        // The inner JsonObject's value should be converted
        assertEquals(123, inner.getValue());
        // No additional push should have happened for this entry
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        verify(spy, never()).push(any());
    }

    /* ----------------------------------------------------------------------
       5. JsonObject without reference id – should be pushed
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_jsonObjectWithoutReference_pushesForFurtherProcessing() {
        JsonObject inner = new JsonObject();
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("nested", inner);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        verify(spy, times(1)).push(inner);
        assertSame(inner, json.get("nested"));
    }

    /* ----------------------------------------------------------------------
       7. Injector empty string → null for non‑String field
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_injectorEmptyString_convertsToNullForNonString() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Integer.class);
        Map<String, Injector> map = Collections.singletonMap("empty", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // whitespace-only string
        json.put("empty", "   ");
        resolver.traverseFields(json);
        assertNull(json.get("empty"));
    }

    /* ----------------------------------------------------------------------
       8. Null target handling – entry left untouched (no injector)
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_nullTarget_noInjectorLeavesValueUnchanged() {
        JsonObject json = new JsonObject();
        // null target → injectorMap == null
        json.setTarget(null);
        // RHS is a plain String
        json.put("num", "456");
        resolver.traverseFields(json);
        assertEquals("456", json.get("num"));
        assertNull(json.getTarget());
    }

    /* ----------------------------------------------------------------------
       9. Null target – array handling still pushes
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_nullTarget_arrayValuePushesArray() {
        Object[] arr = new Object[] { "a", "b" };
        JsonObject json = new JsonObject();
        json.setTarget(null);
        json.put("arr", arr);
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(spy, times(1)).push(captor.capture());
        JsonObject pushed = captor.getValue();
        assertArrayEquals(arr, (Object[]) pushed.getJsonArray());
        assertSame(arr, json.get("arr"));
    }

    /* ----------------------------------------------------------------------
       10. Null target – reference resolution works
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_nullTarget_jsonObjectWithReference_resolvesCorrectly() {
        JsonObject refObj = new JsonObject();
        refObj.put("value", "resolved");
        JsonObject rhs = new JsonObject();
        rhs.setReferenceId(99L);
        when(mockReferences.get(99L)).thenReturn(refObj);
        JsonObject json = new JsonObject();
        json.setTarget(null);
        json.put("refField", rhs);
        resolver.traverseFields(json);
        assertSame(refObj, json.get("refField"));
    }

    /* ----------------------------------------------------------------------
       11. Injector with referenceable class – should push (no conversion)
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_injectorReferenceableClass_pushesJsonObject() {
        Injector injector = mock(Injector.class);
        // referenceable class
        when(injector.getType()).thenReturn((Class) HashMap.class);
        Map<String, Injector> map = Collections.singletonMap("nested", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(HashMap.class)).thenReturn(false);
        JsonObject inner = new JsonObject();
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("nested", inner);
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        verify(spy, times(1)).push(inner);
        // No conversion should have been performed
        assertSame(inner, json.get("nested"));
    }

    /* ----------------------------------------------------------------------
       12. Injector Date conversion
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_injectorDateConversion_convertsToDate() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Date.class);
        Map<String, Injector> map = Collections.singletonMap("timestamp", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        // 2021‑06‑01T12:00:00Z
        Date expected = new Date(1622548800000L);
        when(mockConverter.convert("1622548800000", Date.class)).thenReturn(expected);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("timestamp", "1622548800000");
        resolver.traverseFields(json);
        assertEquals(expected, json.get("timestamp"));
    }

    /* ----------------------------------------------------------------------
       13. Injector String field – no conversion performed
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_injectorStringField_noConversion() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        Map<String, Injector> map = Collections.singletonMap("name", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // RHS is Integer, not a String
        json.put("name", 12345);
        resolver.traverseFields(json);
        // Value should stay unchanged because injector type is String
        assertEquals(12345, json.get("name"));
    }

    /* ----------------------------------------------------------------------
       14. Array containing JsonObject elements – inner objects not pushed
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_arrayWithJsonObjectElements_pushesOnlyArrayWrapper() {
        JsonObject inner = new JsonObject();
        Object[] mixed = new Object[] { 1, inner };
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("mixedArray", mixed);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        MapResolver spy = spy(resolver);
        spy.traverseFields(json);
        // Verify push called once with wrapper for the whole array
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        verify(spy, times(1)).push(captor.capture());
        JsonObject pushed = captor.getValue();
        assertArrayEquals(mixed, (Object[]) pushed.getJsonArray());
        // Ensure inner JsonObject was NOT individually pushed
        verify(spy, never()).push(inner);
    }

    /* ----------------------------------------------------------------------
       15. Empty string for String field – should remain unchanged
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_injectorStringFieldEmptyString_staysWhitespace() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        Map<String, Injector> map = Collections.singletonMap("title", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // whitespace string
        json.put("title", "   ");
        resolver.traverseFields(json);
        assertEquals("   ", json.get("title"));
    }

    /* ----------------------------------------------------------------------
       16. BigInteger conversion from numeric string
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_injectorBigIntegerConversion_convertsStringToBigInteger() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) BigInteger.class);
        Map<String, Injector> map = Collections.singletonMap("bigInt", injector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(map);
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        BigInteger expected = new BigInteger("9876543210123456789");
        when(mockConverter.convert("9876543210123456789", BigInteger.class)).thenReturn(expected);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("bigInt", "9876543210123456789");
        resolver.traverseFields(json);
        assertEquals(expected, json.get("bigInt"));
    }

    /* ----------------------------------------------------------------------
       17. Null JsonObject argument – expect NullPointerException
       ---------------------------------------------------------------------- */
    @Test
    void traverseFields_nullJsonObject_throwsNPE() {
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(null));
    }
}
