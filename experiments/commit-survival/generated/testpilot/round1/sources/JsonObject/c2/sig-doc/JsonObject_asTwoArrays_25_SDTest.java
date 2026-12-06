package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code JsonObject#asTwoArrays()} method.
 */
public class JsonObject_asTwoArrays_25_SDTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange – create a JsonObject with a known insertion order
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 10);
        jsonObject.put("second", "value");
        jsonObject.put(3, Boolean.TRUE);

        // Act – obtain the two‑array entry
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert – entry is not null
        assertNotNull("The entry returned by asTwoArrays() must not be null", entry);

        // Extract the key and value arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        // Verify array lengths match the number of map entries
        assertEquals("Key array length should match map size", 3, keys.length);
        assertEquals("Value array length should match map size", 3, values.length);

        // Verify the content and order (JsonObject preserves insertion order)
        assertThat("Keys should be in insertion order",
                keys,
                Matchers.arrayContaining("first", "second", 3));

        assertThat("Values should correspond to the keys in insertion order",
                values,
                Matchers.arrayContaining(10, "value", Boolean.TRUE));
    }
}
