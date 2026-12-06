package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class JsonObject_asTwoArrays_26_SDTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject with a known insertion order
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("firstKey", 100);
        jsonObject.put("secondKey", "secondValue");
        jsonObject.put("thirdKey", true);

        // Act: invoke asTwoArrays()
        Map.Entry<Object[], Object[]> result = jsonObject.asTwoArrays();

        // Assert: the key array contains the keys in insertion order
        Object[] expectedKeys = new Object[] { "firstKey", "secondKey", "thirdKey" };
        assertArrayEquals("Keys array does not match expected order", expectedKeys, result.getKey());

        // Assert: the value array contains the corresponding values in the same order
        Object[] expectedValues = new Object[] { 100, "secondValue", true };
        assertArrayEquals("Values array does not match expected order", expectedValues, result.getValue());

        // Additional sanity check: the entry size should match the number of entries added
        assertEquals("Entry size mismatch", expectedKeys.length, result.getKey().length);
        assertEquals("Entry size mismatch", expectedValues.length, result.getValue().length);
    }
}
