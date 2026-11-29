package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SDTest {

    @Test
    public void testUnknownTypeClass() {
        // JSON that references a class that does not exist.
        String json = "{\"@type\":\"com.nonexistent.Foo\",\"name\":\"test\"}";

        // Build read options that specify LinkedHashMap as the fallback for unknown types.
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .unknownTypeClass(LinkedHashMap.class);

        // Perform the read operation using the builder directly (the overload expects a ReadOptionsBuilder).
        Object result = JsonIo.read(json, builder);

        // Verify that the result is an instance of the fallback class.
        assertTrue("Result should be a LinkedHashMap when the type is unknown",
                result instanceof LinkedHashMap);

        // Verify that the JSON fields were populated into the map.
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("test", map.get("name"));
    }
}
