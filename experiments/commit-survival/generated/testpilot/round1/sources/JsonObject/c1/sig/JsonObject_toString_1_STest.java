package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_toString_1_STest {

    @Test
    public void testToString() {
        // Empty JsonObject should render as an empty JSON object
        JsonObject empty = new JsonObject();
        assertEquals("{}", empty.toString());

        // Populate the JsonObject with a variety of value types
        JsonObject obj = new JsonObject();
        obj.put("name", "John");
        obj.put("age", 30);
        obj.put("married", false);
        obj.put("children", null);

        JsonObject address = new JsonObject();
        address.put("city", "New York");
        address.put("zip", "10001");
        obj.put("address", address);

        obj.put("scores", new int[]{95, 88, 76});

        // Expected JSON string – json‑io produces compact JSON without whitespace
        String expected = "{\"name\":\"John\",\"age\":30,\"married\":false,\"children\":null,"
                        + "\"address\":{\"city\":\"New York\",\"zip\":\"10001\"},"
                        + "\"scores\":[95,88,76]}";

        assertEquals(expected, obj.toString());
    }
}
