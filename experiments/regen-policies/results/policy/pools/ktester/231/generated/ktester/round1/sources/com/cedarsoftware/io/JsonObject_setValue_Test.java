package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonObject_setValue_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    private static class CustomKey {

        final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == this.id;
        }

        @Override
        public String toString() {
            return "CustomKey{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        jsonObject = null;
        jsonObject = null;
    }

    /**
     * Creates a nested {@code JsonObject} used by the “nested object” test.
     */
    private static JsonObject createInnerJsonObject() {
        JsonObject inner = new JsonObject();
        inner.put("key", "inner");
        inner.setValue(99);
        return inner;
    }

    private static Stream<Arguments> simpleValuesProvider() {
        return Stream.of(Arguments.of(42, true), // hasValue() should still be true because the key exists
        Arguments.of(null, true));
    }

    @Test
    void setValue_storesAndRetrievesSimpleObject() {
        String expected = "hello world";
        jsonObject.setValue(expected);
        assertEquals(expected, jsonObject.getValue(), "The value set via setValue should be returned by getValue()");
    }

    @Test
    void setValue_overwritesPreviousValue() {
        jsonObject.setValue("first");
        Object first = jsonObject.getValue();
        int hashFirst = jsonObject.hashCode();
        jsonObject.setValue("second");
        assertEquals("second", jsonObject.getValue(), "The second call must replace the previous value");
        assertNotEquals(first, jsonObject.getValue(), "Stored value should actually change");
        assertNotEquals(hashFirst, jsonObject.hashCode(), "hashCode must change when the logical content changes");
    }

    @Test
    void setValue_acceptsNull() {
        jsonObject.setValue("not null");
        assertNotNull(jsonObject.getValue());
        jsonObject.setValue(null);
        assertNull(jsonObject.getValue(), "Setting a null value should clear the stored value");
    }

    @Test
    void setValue_resetsHashCache() {
        // Populate the object with a value and capture its hash code.
        jsonObject.setValue("initial");
        int hashBefore = jsonObject.hashCode();
        // Change the stored value – the cached hash must be cleared,
        // resulting in a different hash code.
        jsonObject.setValue("different");
        int hashAfter = jsonObject.hashCode();
        assertNotEquals(hashBefore, hashAfter, "Changing the stored value must invalidate the cached hash, producing a new hashCode");
    }

    @Test
    void setValue_multipleCallsWithSameValueKeepsConsistentHash() {
        jsonObject.setValue("constant");
        int firstHash = jsonObject.hashCode();
        // Re‑set the same value – the hash should stay the same because the logical state
        // of the JsonObject hasn't changed.
        jsonObject.setValue("constant");
        int secondHash = jsonObject.hashCode();
        assertEquals(firstHash, secondHash, "Setting the same value again should not alter the hashCode");
    }

    @ParameterizedTest(name = "setValue with simple value: {0}")
    @MethodSource("simpleValuesProvider")
    void setValue_simpleValues(Object value, boolean expectHasValue) {
        int hashBefore = jsonObject.hashCode();
        jsonObject.setValue(value);
        assertEquals(value, jsonObject.getValue(), "getValue() must return the value supplied to setValue()");
        assertEquals(expectHasValue, jsonObject.hasValue(), "hasValue() should reflect the presence of the VALUE entry");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode must be recomputed after setValue()");
    }

    @Test
    void setValue_withArrayValue() {
        int[] array = new int[] { 1, 2, 3 };
        int hashBefore = jsonObject.hashCode();
        jsonObject.setValue(array);
        assertSame(array, jsonObject.getValue(), "Array should be stored by reference, not copied");
        assertTrue(jsonObject.hasValue(), "hasValue() must be true after storing a value (even an array)");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode must be recomputed after storing an array");
    }

    @Test
    void setValue_withNestedJsonObject() {
        JsonObject inner = createInnerJsonObject();
        int hashBefore = jsonObject.hashCode();
        jsonObject.setValue(inner);
        assertSame(inner, jsonObject.getValue(), "Nested JsonObject should be stored by reference");
        assertTrue(jsonObject.hasValue(), "hasValue() must be true after storing a nested JsonObject");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode must incorporate the nested object's hash");
    }

    @Test
    void setValue_afterClear() {
        // Populate the object with unrelated data
        jsonObject.put("someKey", "someValue");
        jsonObject.setValue("old");
        jsonObject.clear();
        assertEquals(0, jsonObject.size(), "clear() must remove all entries");
        int hashBefore = jsonObject.hashCode();
        jsonObject.setValue("cleared");
        assertEquals("cleared", jsonObject.getValue(), "Value after setValue should be the newly supplied one");
        assertTrue(jsonObject.hasValue(), "hasValue() must be true after setValue");
        assertEquals(1, jsonObject.size(), "Only the VALUE entry should remain after setValue");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "hashCode must be recomputed after setValue following a clear");
    }

    @Test
    void setValue_idempotentSameValue() {
        jsonObject.setValue("same");
        int hashFirst = jsonObject.hashCode();
        jsonObject.setValue("same");
        assertEquals("same", jsonObject.getValue(), "Value must stay the same after idempotent setValue");
        assertEquals(hashFirst, jsonObject.hashCode(), "hashCode should remain unchanged when the logical content does not change");
    }

    @Test
    void setValue_withMutableCollectionReference() {
        List<String> mutable = new ArrayList<>(Arrays.asList("a", "b"));
        jsonObject.setValue(mutable);
        assertSame(mutable, jsonObject.getValue(), "The collection reference must be stored as‑is");
        // Mutate after storing
        mutable.add("c");
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) jsonObject.getValue();
        assertEquals(Arrays.asList("a", "b", "c"), retrieved, "Changes to the original mutable collection must be reflected when retrieved");
    }

    @Test
    void setValue_withCustomObjectHavingOwnHashCode() {
        CustomKey custom = new CustomKey(1);
        int hashBefore = jsonObject.hashCode();
        jsonObject.setValue(custom);
        assertSame(custom, jsonObject.getValue(), "Custom object should be stored by reference");
        assertTrue(jsonObject.hasValue(), "hasValue() must be true after storing a custom object");
        assertNotEquals(hashBefore, jsonObject.hashCode(), "JsonObject's hashCode must incorporate the custom object's hashCode");
    }

    @Test
    void setValue_clearsCacheEvenIfResultingHashIsIdentical() {
        jsonObject.setValue(100);
        int firstHash = jsonObject.hashCode();
        // Force recomputation – should stay the same
        assertEquals(firstHash, jsonObject.hashCode(), "Repeated hashCode calls without state change must return the same value");
        // Set the same value again – internal cache is cleared and recomputed,
        // but because the logical content is unchanged the resulting hash stays equal.
        jsonObject.setValue(100);
        assertEquals(firstHash, jsonObject.hashCode(), "Hash should remain identical after setting an identical value again");
    }
}
