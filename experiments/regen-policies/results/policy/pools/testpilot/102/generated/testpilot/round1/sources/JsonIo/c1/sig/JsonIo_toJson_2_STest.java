package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_STest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a simple list that we know the JSON representation for
        List<Integer> source = Arrays.asList(1, 2, 3);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Use default WriteOptions (no pretty‑print, no type suppression)
        WriteOptions options = WriteOptions.builder().build();

        // Act – write JSON to the stream
        JsonIo.toJson(out, source, options);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // The default JsonIo output for a plain List is a JSON array without type metadata
        assertEquals("[1,2,3]", json);

        // Verify that the JSON can be read back to an equal object
        @SuppressWarnings("unchecked")
        List<Integer> roundTrip = (List<Integer>) JsonIo.toObject(json, Object.class);
        assertEquals(source, roundTrip);
    }
}
