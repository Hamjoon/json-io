package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class JsonObject_containsKey_Test {

    private JsonObject jsonObject;

    // sentinel for "do not put anything"
    private static final Object NO_ENTRY = new Object();

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    private static Stream<Arguments> provideKeysArrayNullCases() {
        // key, value to store (or NO_ENTRY), expected result
        return Stream.of(// key present in store
        Arguments.of("alpha", "someValue", true), // key absent from store
        Arguments.of("beta", NO_ENTRY, false), // null key present in store
        Arguments.of(null, "nullValue", true), // null key absent from store
        Arguments.of(null, NO_ENTRY, false));
    }

    private static Stream<Arguments> provideKeysArrayPresentMatchingCases() {
        return Stream.of(Arguments.of("alpha", String.class), Arguments.of(5, Integer.class), Arguments.of(Integer.valueOf(5), Integer.class));
    }

    private static Stream<Arguments> provideKeysArrayPresentNonMatchingCases() {
        return Stream.of(Arguments.of("gamma"), Arguments.of(10), Arguments.of("delta"));
    }

    @Test
    void containsKey_returnsTrue_whenKeyPresentInKeysArray() {
        // use a concrete key for this test
        Object key = "alpha";
        // Populate the keys array with the supplied key (using its original instance)
        jsonObject.setKeys(new Object[] { key });
        // Also add a different entry to jsonStore to prove the array takes precedence
        jsonObject.put("someOtherKey", "value");
        assertTrue(jsonObject.containsKey(key), () -> "Key " + key + " should be found in the keys array regardless of jsonStore content");
    }

    @Test
    void containsKey_returnsFalse_whenKeyAbsentFromKeysArray() {
        // use a concrete key that is NOT in the keys array
        Object key = "gamma";
        // keys array does NOT contain the test key
        jsonObject.setKeys(new Object[] { "alpha", "beta", 5 });
        // Ensure jsonStore *does* contain the key to verify it is ignored
        jsonObject.put(key, "valueInStore");
        assertFalse(jsonObject.containsKey(key), () -> "Key " + key + " is not in the keys array, so containsKey must return false even if jsonStore has it");
    }

    @Test
    void containsKey_ignoresJsonStore_whenKeysArrayIsPresent() {
        jsonObject.setKeys(new Object[] { "alpha" });
        // same key also in store
        jsonObject.put("alpha", "valueInStore");
        // key only in store
        jsonObject.put("beta", "valueInStore");
        assertTrue(jsonObject.containsKey("alpha"), "Key present in keys array must return true even if also present in jsonStore");
        assertFalse(jsonObject.containsKey("beta"), "Key not present in keys array must return false even if present in jsonStore");
    }

    @Test
    void containsKey_handlesNullKeyInKeysArray() {
        jsonObject.setKeys(new Object[] { null, "notNull" });
        assertTrue(jsonObject.containsKey(null), "Null key should be found in the keys array");
        assertFalse(jsonObject.containsKey("somethingElse"), "Non‑null key must not match a null entry");
    }

//     @Test
//     void containsKey_delegatesToJsonStore_whenKeysArrayIsNull() {
//         // keys array stays null (default)
//         if (valueInStore != NO_ENTRY) {
//             jsonObject.put(key, valueInStore);
//         }
//         assertEquals(expected, jsonObject.containsKey(key), () -> "When keys array is null, containsKey should " + (expected ? "return true" : "return false"));
//     }

    @Test
    void containsKey_handlesNullKeyInJsonStore_whenKeysArrayIsNull() {
        jsonObject.put(null, "nullValue");
        assertTrue(jsonObject.containsKey(null));
        assertFalse(jsonObject.containsKey("anyOther"));
    }

    @Test
    void containsKey_returnsFalse_whenKeysArrayIsEmpty_evenIfJsonStoreHasKey() {
        // empty array
        jsonObject.setKeys(new Object[0]);
        jsonObject.put("existsInStore", "value");
        assertFalse(jsonObject.containsKey("existsInStore"), "An empty keys array must override the jsonStore and cause containsKey to return false");
    }
}