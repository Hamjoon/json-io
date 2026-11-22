package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseFields_Test {

    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    @Mock
    Injector mockInjector;

    /**
     * Helper subclass that exposes the protected constructor of {@link MapResolver}.
     */
    private static class TestableMapResolver extends MapResolver {

        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }
    }

    /**
     * Spy subclass that records every object pushed onto the internal traversal stack.
     */
    private static class SpyMapResolver extends MapResolver {

        final List<JsonObject> pushed = new ArrayList<>();

        SpyMapResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        @Override
        public void push(JsonObject obj) {
            // must be at least as visible as the parent method
            pushed.add(obj);
            // The real implementation may do more; for our verification we only need the record.
        }
    }

    // -------------------------------------------------------------------------
    private static class Custom {
    }

    /**
     * When the target object is {@code null} the method should simply iterate over the entries
     * without attempting injector look‑ups.  The map content must stay unchanged and the
     * internal target reference cleared.
     */
    @Test
    void traverseFields_targetIsNull_noInjectorMap() {
        JsonObject json = new JsonObject();
        json.setTarget(null);
        json.put("a", 1);
        json.put("b", "text");
        // No injector map is required – getDeepInjectorMap will never be called because target is null
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The map should still contain the original entries
        assertEquals(1, json.get("a"));
        assertEquals("text", json.get("b"));
        // Target must be cleared (set to null)
        assertNull(json.getTarget());
    }

    /**
     * When a field value is a {@link JsonObject} that contains a {@code @ref} id,
     * the resolver must replace the map entry with the referenced object obtained from
     * {@link ReferenceTracker#getOrThrow(Long)}.
     */
    @Test
    void traverseFields_jsonObjectWithReference_isReplacedByTrackedObject() {
        // --- prepare the RHS JsonObject that carries a reference id ---
        JsonObject rhs = new JsonObject();
        Long refId = 42L;
        // simulate {"@ref":42}
        rhs.setReferenceId(refId);
        // --- prepare the object that the tracker should return ---
        JsonObject referenced = new JsonObject();
        referenced.put("inner", "value");
        // Mock the tracker to return the referenced object
        when(mockReferenceTracker.getOrThrow(refId)).thenReturn(referenced);
        // The main JsonObject that we will traverse
        JsonObject json = new JsonObject();
        // non‑null target so injector map lookup occurs
        json.setTarget(new Object());
        json.put("field", rhs);
        // No injector map for the field name
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The entry should now point to the object returned by the tracker
        assertSame(referenced, json.get("field"));
        // Target cleared
        assertNull(json.getTarget());
    }

    /**
     * When an {@link Injector} is present and the converter supports conversion,
     * the RHS value must be converted to the field type.
     */
    @Test
    void traverseFields_injectorConversionSupported_convertsValue() {
        // RHS is a Long that should become Integer
        Long rhsValue = 7L;
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("num", rhsValue);
        // Prepare injector map containing the mock injector for key "num"
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("num", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        when(mockInjector.getType()).thenReturn((Class) Integer.class);
        when(mockConverter.isConversionSupportedFor(Long.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert(rhsValue, Integer.class)).thenReturn(7);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The value must be the converted Integer
        assertEquals(Integer.valueOf(7), json.get("num"));
        assertNull(json.getTarget());
    }

    /**
     * When an {@link Injector} is present but conversion is not supported and the RHS is an empty
     * string, the field should be set to {@code null} (as per the empty‑string‑to‑null rule).
     */
    @Test
    void traverseFields_injectorEmptyStringToNull_setsNull() {
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // empty after trim
        json.put("num", "   ");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("num", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        when(mockInjector.getType()).thenReturn((Class) Integer.class);
        // conversion not supported for String -> Integer
        when(mockConverter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(false);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The empty string should have been turned into null
        assertNull(json.get("num"));
        assertNull(json.getTarget());
    }

    /**
     * When an {@link Injector} is present and the field type is marked as non‑referenceable,
     * the resolver must convert the value using the {@link Converter} and skip further processing.
     */
    @Test
    void traverseFields_injectorNonReferenceableClass_convertsAndContinues() {
        // Simulate a JsonObject value that contains a primitive that should be coerced
        JsonObject inner = new JsonObject();
        // raw JSON value as String
        inner.setValue("123");
        // The field is annotated with @type => we want a conversion to Long
        when(mockReadOptions.isNonReferenceableClass(Long.class)).thenReturn(true);
        when(mockInjector.getType()).thenReturn((Class) Long.class);
        when(mockConverter.convert("123", Long.class)).thenReturn(123L);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("id", inner);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("id", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The inner JsonObject should now hold the converted Long value
        assertEquals(123L, inner.getValue());
        // No further changes to the map entry itself
        assertSame(inner, json.get("id"));
        assertNull(json.getTarget());
    }

    /**
     * Null RHS handling – a map entry whose value is {@code null} must stay {@code null}
     * and no further processing should be performed.
     */
    @Test
    void traverseFields_nullRhs_isStoredAsNull() {
        JsonObject json = new JsonObject();
        json.setTarget(null);
        json.put("a", null);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        assertTrue(json.containsKey("a"));
        assertNull(json.get("a"));
        assertNull(json.getTarget());
    }

    /**
     * Array RHS handling – an object array should be stored directly and a JsonObject
     * wrapping the array must be pushed onto the traversal stack.
     */
    @Test
    void traverseFields_objectArray_isStoredAndPushed() {
        Integer[] numbers = new Integer[] { 1, 2, 3 };
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("numbers", numbers);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        SpyMapResolver resolver = new SpyMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The map must keep the original array instance
        assertSame(numbers, json.get("numbers"));
        // One JsonObject should have been pushed containing the same items
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertArrayEquals(numbers, (Object[]) pushed.getItems());
        // Target cleared
        assertNull(json.getTarget());
    }

    /**
     * Primitive array RHS handling – primitive arrays cannot be cast to {@code Object[]}
     * and therefore a {@link ClassCastException} is expected.
     */
    @Test
    void traverseFields_primitiveArray_throwsClassCastException() {
        int[] primitives = new int[] { 1, 2, 3 };
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("primitives", primitives);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        assertThrows(ClassCastException.class, () -> resolver.traverseFields(json));
    }

    /**
     * JsonObject without a reference id – the object should be kept in the map and
     * also be pushed onto the traversal stack for later processing.
     */
    @Test
    void traverseFields_nestedJsonObject_isPushed() {
        JsonObject child = new JsonObject();
        child.put("inner", "value");
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("child", child);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        SpyMapResolver resolver = new SpyMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        // The original child object stays in the map
        assertSame(child, json.get("child"));
        // It must have been pushed for later traversal
        assertEquals(1, resolver.pushed.size());
        assertSame(child, resolver.pushed.get(0));
        assertNull(json.getTarget());
    }

    /**
     * Injector conversion unsupported – non‑empty string should be left unchanged.
     */
    @Test
    void traverseFields_injectorUnsupportedNonEmptyString_keepsOriginal() {
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("custom", "not-a-number");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("custom", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        // some dummy class
        when(mockInjector.getType()).thenReturn((Class) Custom.class);
        when(mockConverter.isConversionSupportedFor(String.class, Custom.class)).thenReturn(false);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        assertEquals("not-a-number", json.get("custom"));
        assertNull(json.getTarget());
    }

    /**
     * No injector map – when the target class does not provide a deep injector map,
     * values must remain untouched.
     */
    @Test
    void traverseFields_noInjectorMap_targetPlainMap_unchanged() {
        JsonObject json = new JsonObject();
        // plain map as target
        json.setTarget(new HashMap<>());
        json.put("key", 5);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(json);
        assertEquals(5, json.get("key"));
        assertNull(json.getTarget());
    }

    /**
     * Passing a {@code null} JsonObject must result in a {@link NullPointerException}.
     */
    @Test
    void traverseFields_nullJsonObject_throwsNPE() {
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(null));
    }

    /**
     * Non‑String map keys cause a {@link ClassCastException} because the implementation
     * casts every key to {@code String}.
     */
    @Test
    void traverseFields_nonStringKey_throwsClassCastException() {
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        // key is Integer
        json.put(123, "value");
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        assertThrows(ClassCastException.class, () -> resolver.traverseFields(json));
    }

    /**
     * Missing reference id – the {@link ReferenceTracker#getOrThrow(Long)} call must
     * propagate the runtime exception thrown by the tracker.
     */
    @Test
    void traverseFields_missingReferenceId_propagatesException() {
        JsonObject rhs = new JsonObject();
        Long missingId = 99L;
        rhs.setReferenceId(missingId);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("refField", rhs);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(null);
        when(mockReferenceTracker.getOrThrow(missingId)).thenThrow(new RuntimeException("Reference not found"));
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseFields(json));
        assertEquals("Reference not found", ex.getMessage());
    }

    /**
     * Converter throws an exception during conversion – the exception must propagate out of
     * {@code traverseFields}.
     */
    @Test
    void traverseFields_converterThrowsException_propagates() {
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("intField", "notANumber");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        when(mockInjector.getType()).thenReturn((Class) Integer.class);
        when(mockConverter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert("notANumber", Integer.class)).thenThrow(new NumberFormatException("For input string: \"notANumber\""));
        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        assertThrows(NumberFormatException.class, () -> resolver.traverseFields(json));
    }
}
