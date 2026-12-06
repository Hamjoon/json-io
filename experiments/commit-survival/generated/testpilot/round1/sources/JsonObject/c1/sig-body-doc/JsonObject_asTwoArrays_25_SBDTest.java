package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class JsonObject_asTwoArrays_25_SBDTest {

    @Test
    public void testAsTwoArrays() {
        // -------------------------------------------------
        // 1. Populate a JsonObject with a few entries
        // -------------------------------------------------
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", "two");
        jo.put("c", true);

        // -------------------------------------------------
        // 2. First call – should create the internal arrays
        // -------------------------------------------------
        Map.Entry<Object[], Object[]> entry1 = jo.asTwoArrays();
        assertNotNull("Entry must not be null", entry1);

        Object[] keys1   = entry1.getKey();
        Object[] values1 = entry1.getValue();

        // verify size
        assertEquals("Key array length", 3, keys1.length);
        assertEquals("Value array length", 3, values1.length);

        // verify order (JsonObject preserves insertion order)
        assertArrayEquals("Keys order", new Object[]{"a", "b", "c"}, keys1);
        assertArrayEquals("Values order", new Object[]{1, "two", true}, values1);

        // -------------------------------------------------
        // 3. Second call – should return the same array instances
        // -------------------------------------------------
        Map.Entry<Object[], Object[]> entry2 = jo.asTwoArrays();
        assertSame("Key array instance should be reused", keys1, entry2.getKey());
        assertSame("Value array instance should be reused", values1, entry2.getValue());

        // -------------------------------------------------
        // 4. Empty JsonObject – should yield empty arrays
        // -------------------------------------------------
        JsonObject empty = new JsonObject();
        Map.Entry<Object[], Object[]> emptyEntry = empty.asTwoArrays();
        assertEquals("Empty key array length", 0, emptyEntry.getKey().length);
        assertEquals("Empty value array length", 0, emptyEntry.getValue().length);
    }
}
