package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonObject_hasValue_Test {

    /**
     * Helper that obtains the protected static constant {@code VALUE} from {@link JsonValue}.
     */
    private static Object getValueKey() {
        try {
            Field f = JsonValue.class.getDeclaredField("VALUE");
            f.setAccessible(true);
            // static field, no instance needed
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access JsonValue.VALUE field", e);
        }
    }

    @Test
    void hasValue_returnsTrueWhenOnlyValueEntryPresent() {
        JsonObject jObj = new JsonObject();
        // setValue stores the value under the internal VALUE key
        jObj.setValue("someValue");
        assertTrue(jObj.hasValue(), "hasValue() should be true when the object contains exactly one entry with the VALUE key");
    }

    @Test
    void hasValue_returnsFalseWhenObjectIsEmpty() {
        JsonObject jObj = new JsonObject();
        assertFalse(jObj.hasValue(), "hasValue() should be false for an empty JsonObject");
    }

    @Test
    void hasValue_returnsFalseWhenOnlyNonValueEntryPresent() {
        JsonObject jObj = new JsonObject();
        // Put a regular key/value pair – this does NOT use the internal VALUE key
        jObj.put("foo", "bar");
        assertFalse(jObj.hasValue(), "hasValue() should be false when the sole entry is not the internal VALUE key");
    }

    @Test
    void hasValue_returnsFalseWhenValueEntryAndAnotherEntryPresent() {
        JsonObject jObj = new JsonObject();
        // creates the VALUE entry
        jObj.setValue(123);
        // adds a second entry
        jObj.put("extra", "data");
        assertFalse(jObj.hasValue(), "hasValue() should be false when more than one entry exists, even if a VALUE entry is present");
    }

    @Test
    void hasValue_trueWhenValueIsNull() {
        JsonObject jObj = new JsonObject();
        // null is a legitimate stored value
        jObj.setValue(null);
        assertTrue(jObj.hasValue(), "hasValue() should be true when the single VALUE entry holds a null value");
    }

    @Test
    void hasValue_trueWhenKeyIsNewStringEqualToVALUE() {
        JsonObject jObj = new JsonObject();
        Object valueKey = getValueKey();
        // Use a distinct String instance that is equal to the VALUE constant
        jObj.put(new String(valueKey.toString()), "payload");
        assertTrue(jObj.hasValue(), "hasValue() should be true when the map contains exactly one entry whose key equals VALUE, even if the key is a different String instance");
    }

    @Test
    void hasValue_falseAfterClear() {
        JsonObject jObj = new JsonObject();
        jObj.setValue("temp");
        // removes all entries
        jObj.clear();
        assertFalse(jObj.hasValue(), "hasValue() should be false after clear() removes the sole VALUE entry");
    }

    @Test
    void hasValue_falseAfterRemoveVALUE() {
        JsonObject jObj = new JsonObject();
        Object valueKey = getValueKey();
        jObj.setValue("temp");
        // explicitly remove the VALUE entry
        jObj.remove(valueKey);
        assertFalse(jObj.hasValue(), "hasValue() should be false after remove(VALUE) deletes the only entry");
    }

    @Test
    void hasValue_falseWhenThreeEntriesIncludingVALUE() {
        JsonObject jObj = new JsonObject();
        jObj.setValue("first");
        jObj.put("secondKey", "secondValue");
        jObj.put("thirdKey", "thirdValue");
        assertFalse(jObj.hasValue(), "hasValue() should be false when more than one entry exists, even if one of them is VALUE");
    }

    @Test
    void hasValue_trueWhenPutAllOnlyVALUE() {
        JsonObject jObj = new JsonObject();
        Object valueKey = getValueKey();
        Map<Object, Object> source = new HashMap<>();
        source.put(valueKey, "onlyValue");
        jObj.putAll(source);
        assertTrue(jObj.hasValue(), "hasValue() should be true after putAll() with a map that contains only the VALUE entry");
    }

    @Test
    void hasValue_falseWhenPutAllVALUEAndExtra() {
        JsonObject jObj = new JsonObject();
        Object valueKey = getValueKey();
        Map<Object, Object> source = new HashMap<>();
        source.put(valueKey, "value");
        source.put("extra", "data");
        jObj.putAll(source);
        assertFalse(jObj.hasValue(), "hasValue() should be false after putAll() with VALUE plus at least one additional entry");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @CsvSource({ // size, containsValueKey, expectedResult, description
    "0,false,false,'Empty JsonObject (size==0)'", "1,true,true,'Only VALUE entry present'", "1,false,false,'Single non‑VALUE entry'", "2,true,false,'VALUE entry plus another entry'" })
    void hasValue_parameterizedTests(int size, boolean containsValueKey, boolean expected, String description) {
        JsonObject jObj = new JsonObject();
        Object valueKey = getValueKey();
        // Populate according to the parameters
        if (size > 0) {
            if (containsValueKey) {
                // Ensure the VALUE key is present
                jObj.setValue("val");
                // If we need more entries, add dummy ones
                for (int i = 1; i < size; i++) {
                    jObj.put("extra" + i, "data" + i);
                }
            } else {
                // No VALUE key – use ordinary keys
                for (int i = 0; i < size; i++) {
                    jObj.put("key" + i, "val" + i);
                }
            }
        }
        assertEquals(expected, jObj.hasValue(), () -> "hasValue() returned unexpected result for scenario: " + description);
    }
}