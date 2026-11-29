package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_25_SBDTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange – create a JsonObject with a known insertion order
        JsonObject jo = new JsonObject();
        jo.put("first", 10);
        jo.put("second", "value");
        jo.put("third", false);

        // Act – obtain the two‑array view
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // Assert – the entry contains the expected key and value arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertNotNull("Keys array should not be null", keys);
        assertNotNull("Values array should not be null", values);
        assertEquals("Keys array length", 3, keys.length);
        assertEquals("Values array length", 3, values.length);
        assertArrayEquals("Keys order must match insertion order",
                new Object[]{"first", "second", "third"}, keys);
        assertArrayEquals("Values must correspond to keys",
                new Object[]{10, "value", false}, values);

        // The side‑effect stores the arrays inside the JsonObject; subsequent calls should return the same instances
        Map.Entry<Object[], Object[]> entry2 = jo.asTwoArrays();
        assertSame("Subsequent call should return the same keys array instance", entry.getKey(), entry2.getKey());
        assertSame("Subsequent call should return the same values array instance", entry.getValue(), entry2.getValue());

        // The original map content must remain unchanged
        assertEquals(10, jo.get("first"));
        assertEquals("value", jo.get("second"));
        assertEquals(false, jo.get("third"));
    }
}
