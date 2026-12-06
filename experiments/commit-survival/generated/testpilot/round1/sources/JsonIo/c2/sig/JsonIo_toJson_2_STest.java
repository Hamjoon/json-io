package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public class JsonIo_toJson_2_STest {

    @Test
    public void testToJson() throws Exception {
        // Arrange: create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("int", 42);
        map.put("str", "hello");

        // Act: write JSON to an in‑memory OutputStream using default WriteOptions
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        WriteOptions options = WriteOptions.builder().build();
        JsonIo.toJson(out, map, options);

        // Assert: the produced JSON matches the expected compact representation
        String json = out.toString("UTF-8");
        assertEquals("{\"int\":42,\"str\":\"hello\"}", json);
    }
}
