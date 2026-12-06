package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonObject_getValue_Test {

    /**
     * The object under test – a fresh instance for each test method.
     */
    private JsonObject jsonObject;

    /**
     * The constant key used internally by {@link JsonObject}. Obtained via reflection.
     */
    private static Object VALUE_KEY;

    @BeforeAll
    static void initValueKey() throws Exception {
        // JsonValue defines a static field named VALUE (type String). We need its value.
        Field f = JsonValue.class.getDeclaredField("VALUE");
        f.setAccessible(true);
        VALUE_KEY = f.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        jsonObject = null;
        jsonObject = null;
    }

    /**
     * Removes the internal {@code VALUE} entry directly using the constant key.
     *
     * @return the previous value associated with the key, or {@code null}
     */
    private Object removeValueKey() {
        return jsonObject.remove(VALUE_KEY);
    }

    @Test
    void getValue_returnsNullWhenNoValueHasBeenSet() {
        // By default the internal map does not contain the VALUE key.
        assertNull(jsonObject.getValue(), "getValue() should return null when no value has been stored");
    }

    @Test
    void getValue_returnsValuePreviouslySet() {
        String expected = "test string";
        jsonObject.setValue(expected);
        Object actual = jsonObject.getValue();
        assertSame(expected, actual, "getValue() should return the exact object that was set via setValue()");
    }

    @Test
    void getValue_returnsUpdatedValueAfterOverwrite() {
        Integer first = 42;
        Integer second = 99;
        jsonObject.setValue(first);
        assertEquals(first, jsonObject.getValue(), "Initial value should be returned correctly");
        jsonObject.setValue(second);
        assertEquals(second, jsonObject.getValue(), "After overwriting, getValue() should return the new value");
    }

    @Test
    void getValue_returnsComplexObjectReference() {
        // Use a mutable object to ensure the reference is preserved.
        java.util.List<String> list = new java.util.ArrayList<>();
        list.add("one");
        list.add("two");
        jsonObject.setValue(list);
        Object returned = jsonObject.getValue();
        assertSame(list, returned, "The same mutable object reference should be returned");
        // Mutate the original list and verify the change is visible through the returned reference.
        list.add("three");
        @SuppressWarnings("unchecked")
        java.util.List<String> returnedList = (java.util.List<String>) returned;
        assertEquals(3, returnedList.size(), "Changes to the original object must be reflected in the value returned by getValue()");
    }

    @Test
    void getValue_returnsNullWhenSetValueIsNull() {
        // setValue(null) should store a null value under the VALUE key.
        jsonObject.setValue(null);
        assertNull(jsonObject.getValue(), "When setValue(null) is called, getValue() must return null");
    }

    @Test
    void getValue_returnsNullAfterRemovingValueKey() {
        jsonObject.setValue("toBeRemoved");
        // Direct removal using the internal constant key.
        Object removed = removeValueKey();
        assertEquals("toBeRemoved", removed, "remove(VALUE) should return the previously stored value");
        assertNull(jsonObject.getValue(), "After removing the VALUE entry, getValue() must return null");
    }

    @Test
    void getValue_returnsNullAfterClear() {
        jsonObject.setValue("abc");
        jsonObject.clear();
        assertNull(jsonObject.getValue(), "After clear(), the VALUE entry is gone, so getValue() should be null");
    }

    @Test
    void getValue_returnsSecondWhenPutOverridesValue() {
        jsonObject.setValue("first");
        // Explicit put using the internal key.
        jsonObject.put(VALUE_KEY, "second");
        assertEquals("second", jsonObject.getValue(), "put(VALUE, ...) must replace the existing value");
    }

    @Test
    void getValue_returnsFromMapWhenPutAllContainsValue() {
        Map<Object, Object> source = new LinkedHashMap<>();
        source.put(VALUE_KEY, "fromMap");
        source.put("otherKey", 123);
        jsonObject.putAll(source);
        assertEquals("fromMap", jsonObject.getValue(), "putAll containing the VALUE entry should make getValue() return that value");
    }

    @Test
    void getValue_returnsPrimitiveInteger() {
        Integer expected = 42;
        jsonObject.setValue(expected);
        assertEquals(expected, jsonObject.getValue(), "Integer values must be returned unchanged");
    }

    @Test
    void getValue_returnsCollectionReference() {
        List<Integer> expected = Arrays.asList(1, 2, 3);
        jsonObject.setValue(expected);
        assertSame(expected, jsonObject.getValue(), "Collections should be stored by reference, not copied");
    }

    @Test
    void getValue_reflectsExternalMutationOfStoredList() {
        List<Integer> mutable = new ArrayList<>(Arrays.asList(1, 2));
        jsonObject.setValue(mutable);
        // mutate after setValue
        mutable.add(3);
        @SuppressWarnings("unchecked")
        List<Integer> returned = (List<Integer>) jsonObject.getValue();
        assertEquals(Arrays.asList(1, 2, 3), returned, "Mutations after setValue must be visible through getValue()");
    }

    @Test
    void getValue_returnsSecondAfterMultipleSetValueCalls() {
        jsonObject.setValue("firstCall");
        jsonObject.setValue("secondCall");
        assertEquals("secondCall", jsonObject.getValue(), "The last setValue call wins");
    }

    @Test
    void getValue_returnsNullWhenOnlyOtherKeysExist() {
        jsonObject.put("other", "x");
        assertNull(jsonObject.getValue(), "If VALUE key is absent, getValue() must return null even when other entries exist");
    }

    @Test
    void getValue_stillPresentAfterRemovingNonValueKey() {
        jsonObject.setValue("stillThere");
        // remove a key that does not exist
        jsonObject.remove("otherKey");
        assertEquals("stillThere", jsonObject.getValue(), "Removing a non‑VALUE key must not affect the stored VALUE");
    }
}