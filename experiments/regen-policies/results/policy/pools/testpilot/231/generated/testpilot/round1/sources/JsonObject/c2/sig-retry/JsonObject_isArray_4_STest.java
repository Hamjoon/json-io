package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isArray_4_STest {

    @Test
    public void testIsArray() {
        // JsonObject created as an array should report true for isArray()
        JsonObject arrayObj = new JsonObject();
        arrayObj.add(1);
        arrayObj.add(2);
        arrayObj.add(3);
        assertTrue("JsonObject constructed as an array must be identified as an array", arrayObj.isArray());

        // JsonObject created as a map should report false for isArray()
        JsonObject mapObj = new JsonObject();
        mapObj.put("key", "value");
        assertFalse("JsonObject constructed as a map must not be identified as an array", mapObj.isArray());
    }
}
