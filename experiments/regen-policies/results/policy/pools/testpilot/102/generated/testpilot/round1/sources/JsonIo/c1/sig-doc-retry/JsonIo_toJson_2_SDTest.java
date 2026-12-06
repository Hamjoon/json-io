package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SDTest {

    @Test
    public void testToJson() throws IOException {
        // Prepare a deterministic map so the JSON field order is predictable
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "text");

        // Build write options that keep the stream open after writing
        // and suppress type metadata so the output is plain JSON
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(false)
                .showTypeInfo(false)          // <‑‑ important for plain JSON
                .build();

        // Serialize to a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonIo.toJson(out, map, options);

        // Verify the JSON content is exactly what we expect
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"a\":1,\"b\":\"text\"}", json);

        // Verify the stream has NOT been closed (write should succeed)
        out.write('x'); // should not throw IOException
        assertEquals("{\"a\":1,\"b\":\"text\"}x", out.toString(StandardCharsets.UTF_8.name()));

        // Verify that passing a null OutputStream throws an exception
        // JsonIo throws IllegalArgumentException for a null stream; if the
        // implementation changes to NPE we still accept it.
        try {
            JsonIo.toJson(null, map, null);
            fail("Expected IllegalArgumentException or NullPointerException when OutputStream is null");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // expected exception
        }
    }
}
