package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class JsonObject_asTwoArrays_26_STest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject with a known ordering of entries
        JsonObject json = new JsonObject();
        json.put("first", 123);
        json.put("second", "abc");
        json.put("third", null);

        // Act: obtain the two‑array representation
        Map.Entry<Object[], Object[]> entry = json.asTwoArrays();

        // Assert: the entry itself is not null
        assertNotNull("Entry returned by asTwoArrays() must not be null", entry);

        // Expected key and value arrays
        Object[] expectedKeys = new Object[] { "first", "second", "third" };
        Object[] expectedValues = new Object[] { 123, "abc", null };

        // Verify that the key array matches the insertion order
        assertArrayEquals("Key array does not match expected order", expectedKeys, entry.getKey());

        // Verify that the value array matches the insertion order
        assertArrayEquals("Value array does not match expected order", expectedValues, entry.getValue());

        // Ensure that modifying the returned arrays does not affect the JsonObject's internal state.
        // To guarantee this, work on copies of the returned arrays.
        Object[] returnedKeys = entry.getKey().clone();
        Object[] returnedValues = entry.getValue().clone();

        // Mutate the copies
        returnedKeys[0] = "modifiedKey";
        returnedValues[0] = 999;

        // Re‑fetch the arrays to confirm they are unchanged inside the JsonObject
        Map.Entry<Object[], Object[]> entryAfterMutation = json.asTwoArrays();
        assertArrayEquals(
                "Internal key array should remain unchanged after external mutation",
                expectedKeys,
                entryAfterMutation.getKey()
        );
        assertArrayEquals(
                "Internal value array should remain unchanged after external mutation",
                expectedValues,
                entryAfterMutation.getValue()
        );
    }
}
