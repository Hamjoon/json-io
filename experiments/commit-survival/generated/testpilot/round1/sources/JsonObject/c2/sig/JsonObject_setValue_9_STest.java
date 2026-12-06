package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class JsonObject_setValue_9_STest {

    @Test
    public void testSetValue() {
        // 1. Set a simple String value and verify retrieval
        JsonObject jo = new JsonObject();
        jo.setValue("hello");
        assertEquals("hello", jo.getValue());

        // 2. Overwrite with an Integer and verify the new value
        jo.setValue(42);
        assertEquals(42, jo.getValue());

        // 3. Set a complex Map as the value and ensure the same instance is stored
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        jo.setValue(map);
        assertSame(map, jo.getValue());

        // 4. Setting null should result in a null internal value
        jo.setValue(null);
        assertNull(jo.getValue());
    }
}
