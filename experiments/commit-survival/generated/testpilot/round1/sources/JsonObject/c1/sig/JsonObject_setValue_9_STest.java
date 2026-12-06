package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_setValue_9_STest {

    @Test
    public void testSetValue() {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // 1. Set a simple scalar value and verify it is stored correctly
        String scalar = "scalarValue";
        jsonObject.setValue(scalar);
        assertEquals("Scalar value should be returned unchanged", scalar, jsonObject.getValue());

        // 2. Set a complex value (a map) and verify the reference is stored
        Map<String, Object> map = new HashMap<>();
        map.put("key1", 123);
        map.put("key2", "value2");
        jsonObject.setValue(map);
        assertSame("Map reference should be stored exactly as provided", map, jsonObject.getValue());

        // 3. Set null and verify that getValue returns null
        jsonObject.setValue(null);
        assertNull("Setting null should result in a null value", jsonObject.getValue());
    }
}
