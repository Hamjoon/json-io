package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class JsonObject_asTwoArrays_25_SBTest {

    @Test
    public void testAsTwoArrays() {
        // ----- Test with a populated JsonObject -----
        JsonObject obj = new JsonObject();
        obj.put("first", "value1");
        obj.put("second", "value2");

        // First call creates the internal KEYS/ITEMS arrays
        Map.Entry<Object[], Object[]> entry1 = obj.asTwoArrays();
        assertNotNull("Entry should not be null", entry1);

        Object[] keys1 = entry1.getKey();
        Object[] values1 = entry1.getValue();

        assertArrayEquals("Keys array should match insertion order",
                new Object[]{"first", "second"}, keys1);
        assertArrayEquals("Values array should match insertion order",
                new Object[]{"value1", "value2"}, values1);

        // Second call must return the same cached arrays (reference equality)
        Map.Entry<Object[], Object[]> entry2 = obj.asTwoArrays();
        assertSame("Keys array should be cached and identical on second call",
                keys1, entry2.getKey());
        assertSame("Values array should be cached and identical on second call",
                values1, entry2.getValue());

        // ----- Test with an empty JsonObject -----
        JsonObject empty = new JsonObject();
        Map.Entry<Object[], Object[]> emptyEntry = empty.asTwoArrays();
        assertNotNull("Entry for empty JsonObject should not be null", emptyEntry);
        assertEquals("Keys array for empty JsonObject should be length 0",
                0, emptyEntry.getKey().length);
        assertEquals("Values array for empty JsonObject should be length 0",
                0, emptyEntry.getValue().length);
    }
}
