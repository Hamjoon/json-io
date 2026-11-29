package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBUTest {

    @Test
    public void testToJava() throws Exception {
        // Arrange – a simple JSON document
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Build ReadOptions that ask JsonIo to return generic JSON objects (i.e. Maps)
        ReadOptions opts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Act – deserialize the InputStream
        Map<?, ?> result = JsonIo.toJava(in, opts).asClass(Map.class);

        // Assert – the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Name field should be deserialized correctly", "John", result.get("name"));
        assertEquals("Age field should be deserialized correctly", 30, ((Number) result.get("age")).intValue());
    }
}
