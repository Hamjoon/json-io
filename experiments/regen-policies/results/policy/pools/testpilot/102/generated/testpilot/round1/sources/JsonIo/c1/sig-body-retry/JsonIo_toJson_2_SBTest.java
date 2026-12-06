package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SBTest {

    @Test
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify normal JSON output and that the stream remains open
        //    when the default WriteOptions (closeStream = false) are used.
        // ------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Use a LinkedHashMap to guarantee iteration order for the test.
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", 2);

        // Build WriteOptions that suppress type information (the default includes it).
        WriteOptions options = WriteOptions.builder()
                                            .showTypeInfo(false)   // no @type metadata
                                            .closeStream(false)    // keep the stream open
                                            .build();

        // Write JSON to the stream using the options above.
        JsonIo.toJson(baos, data, options);

        String json = baos.toString("UTF-8");
        // The expected JSON string (no pretty‑print, no extra whitespace, no type info).
        assertEquals("{\"a\":1,\"b\":2}", json);

        // Because closeStream is false, the stream should still be usable.
        baos.write('x');
        assertEquals("{\"a\":1,\"b\":2}x", baos.toString("UTF-8"));

        // ------------------------------------------------------------
        // 2. Verify that a null OutputStream results in an IllegalArgumentException
        //    with the expected message.
        // ------------------------------------------------------------
        try {
            JsonIo.toJson((OutputStream) null, data, options);
            fail("Expected IllegalArgumentException when OutputStream is null");
        } catch (IllegalArgumentException e) {
            // The library uses Convention.throwIfNull which includes the supplied message.
            assertThat(e.getMessage(), Matchers.containsString("OutputStream cannot be null"));
        }
    }
}
