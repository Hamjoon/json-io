package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_25_SDTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange – create a JsonObject with a few entries
        JsonObject obj = new JsonObject();
        obj.put("alpha", 10);
        obj.put("beta", "value");
        obj.put("gamma", null);

        // Act – obtain the two‑array view
        Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();

        // Assert – the entry contains parallel key/value arrays of the correct size
        assertEquals("Key array length", 3, entry.getKey().length);
        assertEquals("Value array length", 3, entry.getValue().length);

        // Assert – the content and order of the arrays match the original map
        Object[] expectedKeys = new Object[] { "alpha", "beta", "gamma" };
        Object[] expectedValues = new Object[] { 10, "value", null };
        assertArrayEquals("Keys array content", expectedKeys, entry.getKey());
        assertArrayEquals("Values array content", expectedValues, entry.getValue());

        // Assert – the JsonObject still behaves like a normal map after the call
        assertEquals(10, obj.get("alpha"));
        assertEquals("value", obj.get("beta"));
        assertNull(obj.get("gamma"));
    }
}
