package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SBUTest {

    @Test
    public void testToJson() throws Exception {
        // Arrange: a deterministic map so JSON order is predictable
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Use a real ByteArrayOutputStream wrapped in a Mockito spy to verify close()
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = spy(realOut);

        // Build WriteOptions that request the stream be closed after writing
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(true)   // ensure close() is invoked
                .build();

        // Act: write JSON to the spied output stream
        JsonIo.toJson(spyOut, map, options);

        // Assert: the stream was closed
        verify(spyOut, times(1)).close();

        // Assert: the JSON output matches the expected string
        String json = realOut.toString("UTF-8");
        assertEquals("{\"a\":1,\"b\":2}", json);
    }
}
