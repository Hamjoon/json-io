package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_25_SBTest {

    @Test
    public void testAsTwoArrays() {
        // Arrange: create a JsonObject with a known insertion order
        JsonObject jo = new JsonObject();
        jo.put("first", "value1");
        jo.put("second", "value2");
        jo.put("third", 3);

        // Act: obtain the two‑array entry
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // Assert: the keys and values arrays reflect the insertion order
        Object[] expectedKeys = new Object[] { "first", "second", "third" };
        Object[] expectedValues = new Object[] { "value1", "value2", 3 };

        assertArrayEquals("Keys array should match insertion order", expectedKeys, entry.getKey());
        assertArrayEquals("Values array should match insertion order", expectedValues, entry.getValue());

        // Assert: subsequent calls return the same cached array instances
        Map.Entry<Object[], Object[]> secondEntry = jo.asTwoArrays();
        assertSame("Keys array should be cached and identical", entry.getKey(), secondEntry.getKey());
        assertSame("Values array should be cached and identical", entry.getValue(), secondEntry.getValue());
    }
}
