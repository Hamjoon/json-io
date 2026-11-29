package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SDTest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a deterministic map so the JSON order is predictable
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("int", 42);
        source.put("str", "hello");
        source.put("bool", true);

        // Use WriteOptions that keep the stream open after writing
        WriteOptions options = WriteOptions.builder()
                                           .closeStream(false)
                                           .build();

        // Spy on a ByteArrayOutputStream to verify that close() is NOT called
        ByteArrayOutputStream realBaos = new ByteArrayOutputStream();
        OutputStream baos = spy(realBaos);

        // Act – serialize the map
        JsonIo.toJson(baos, source, options);
        // Flush to make sure all bytes are written
        baos.flush();

        // Assert – JSON string matches expected output
        String json = realBaos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"int\":42,\"str\":\"hello\",\"bool\":true}", json);

        // Verify that the stream was not closed (closeStream = false)
        verify(baos, never()).close();

        // Additional check: we can still write to the stream after toJson
        baos.write('\n');
        baos.flush();
        String jsonWithNewline = realBaos.toString(StandardCharsets.UTF_8.name());
        assertTrue(jsonWithNewline.endsWith("\n"));
    }
}
