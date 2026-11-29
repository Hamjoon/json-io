package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Test for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_STest {

    @Test
    public void testToJson() {
        // Arrange: create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "text");

        // Act: serialize the map with default WriteOptions (no pretty‑print, no type info)
        WriteOptions options = new WriteOptions(); // use the default constructor
        String json = JsonIo.toJson(map, options);

        // Assert: the JSON string should be compact and match the expected representation
        assertEquals("{\"a\":1,\"b\":\"text\"}", json);
    }
}
