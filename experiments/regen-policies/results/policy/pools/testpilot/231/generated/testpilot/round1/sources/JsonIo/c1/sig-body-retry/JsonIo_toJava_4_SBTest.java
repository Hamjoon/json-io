package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBTest {

    @Test
    public void testToJava() throws Exception {
        // Arrange – a simple JSON document representing a map
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – obtain a JavaStreamBuilder and read the object
        Object result = JsonIo.toJava(in, ReadOptions.builder().build()).read();

        // Assert – the result should be a Map with the expected entries
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        assertEquals("John", map.get("name"));
        // Json-io parses numbers as Long by default
        assertEquals(30L, ((Number) map.get("age")).longValue());
    }
}
