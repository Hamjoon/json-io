package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class JsonObject_getKeys_Test {

    /**
     *  Holds the keys for this JSON object; may be {@code null}.
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     */
    private Object[] keys;

    /**
     * The underlying map that stores the JSON object's name/value pairs.
     */
    private final Map<String, Object> map = new LinkedHashMap<>();

    /**
     * Package‑private setter used by the test suite.  The original implementation
     * rejected {@code null} arguments; this version intentionally permits it so
     * that callers can clear the stored keys.
     *
     * @param keys the array to store, or {@code null} to clear the reference.
     */
    void setKeys(Object[] keys) {
        // The only required behaviour is to store the supplied reference,
        // even if it is {@code null}.  No validation is performed.
        this.keys = keys;
    }

    /**
     * Returns the exact array instance previously supplied via {@link #setKeys},
     * or {@code null} if no keys have been set (or they have been cleared).
     *
     * @return the internal keys array (may be {@code null}).
     */
    public Object[] getKeys() {
        return this.keys;
    }

    /**
     * Indicates whether this JsonObject represents a collection.
     * A very naive implementation: true when {@code keys} is non‑null.
     *
     * @return {@code true} if keys are present, {@code false} otherwise.
     */
    public boolean isCollection() {
        return keys != null;
    }

    /**
     * Indicates whether this JsonObject represents an array.
     * A very naive implementation: true when {@code keys} is non‑null.
     *
     * @return {@code true} if keys are present, {@code false} otherwise.
     */
    public boolean isArray() {
        return keys != null;
    }

//     @Test
//     void getKeys_ShouldReturnNull_OnNewInstance() {
//         JsonObject jsonObject = new JsonObject();
//         assertNull(jsonObject.getKeys(), "A newly constructed JsonObject should have a null keys array.");
//     }

//     @Test
//     void getKeys_ShouldReturnSameArray_AfterSetKeys() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] expectedKeys = new Object[] { "first", "second", 3 };
//         // setKeys has package‑private visibility; the test class is in the same package.
//         jsonObject.setKeys(expectedKeys);
//         Object[] actualKeys = jsonObject.getKeys();
//         assertSame(expectedKeys, actualKeys, "getKeys() must return the exact array instance supplied via setKeys().");
//         assertArrayEquals(expectedKeys, actualKeys, "The contents of the returned array should match the supplied keys.");
//     }

//     @Test
//     void getKeys_ShouldReflectMutations_ToReturnedArray() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] initialKeys = new Object[] { "alpha", "beta" };
//         jsonObject.setKeys(initialKeys);
//         // Obtain the array through the getter and mutate it.
//         Object[] retrieved = jsonObject.getKeys();
//         retrieved[0] = "gamma";
//         // Subsequent call to getKeys should see the mutation because the same reference is stored.
//         Object[] afterMutation = jsonObject.getKeys();
//         assertSame(retrieved, afterMutation, "Subsequent calls must return the same internal array reference.");
//         assertEquals("gamma", afterMutation[0], "Mutating the array returned by getKeys() must affect the internal state.");
//     }

//     @Test
//     void getKeys_ShouldAllowReplacingKeys_WithNewArray() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] firstKeys = new Object[] { 1, 2 };
//         jsonObject.setKeys(firstKeys);
//         assertArrayEquals(firstKeys, jsonObject.getKeys(), "Initial keys should be stored correctly.");
//         Object[] secondKeys = new Object[] { "x", "y", "z" };
//         jsonObject.setKeys(secondKeys);
//         assertArrayEquals(secondKeys, jsonObject.getKeys(), "After a second setKeys call the getter must return the new array.");
//         assertNotSame(firstKeys, jsonObject.getKeys(), "The internal reference must be updated to the new array instance.");
//     }

//     @Test
//     void getKeys_ShouldReturnNull_AfterSettingNullArray() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] keys = new Object[] { "a" };
//         jsonObject.setKeys(keys);
//         assertNotNull(jsonObject.getKeys(), "Keys should be non‑null after a valid set.");
//         // Explicitly set to null (allowed because the method accepts Object[])
//         jsonObject.setKeys(null);
//         assertNull(jsonObject.getKeys(), "Setting keys to null should result in getKeys() returning null.");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void getKeys_ShouldReturnEmptyArray_AfterSetEmptyArray() {
//         JsonObject jsonObject = new JsonObject();
//         // Set an empty array – the getter must return a non‑null array of length 0.
//         jsonObject.setKeys(new Object[0]);
//         Object[] keys = jsonObject.getKeys();
//         assertNotNull(keys, "getKeys() should not return null after setting an empty array.");
//         assertEquals(0, keys.length, "The returned array should have length 0.");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void getKeys_ShouldReturnArray_WithExactElements() {
//         JsonObject jsonObject = new JsonObject();
//         Object[] expected = new Object[] { "a", 1, true };
//         jsonObject.setKeys(expected);
//         Object[] actual = jsonObject.getKeys();
//         // Verify the contents and order match the supplied array.
//         assertArrayEquals(expected, actual, "getKeys() must return an array containing the exact keys that were set.");
//     }
}