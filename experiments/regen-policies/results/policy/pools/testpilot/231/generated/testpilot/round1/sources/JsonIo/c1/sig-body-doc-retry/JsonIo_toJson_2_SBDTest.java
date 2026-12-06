package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions.TypeInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SBDTest {

    @Test
    public void testToJson() throws Exception {
        // --------------------------------------------------------------------
        // 1. Default options – stream should be closed automatically and JSON
        //    must match the expected representation (type info suppressed).
        // --------------------------------------------------------------------
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);

        // Build WriteOptions that suppress type information (so we get a plain map JSON)
        WriteOptions defaultOpts = new WriteOptionsBuilder()
                .showTypeInfo(TypeInfo.NO)   // no @type metadata
                .closeStream(true)           // default behaviour – close after write
                .build();

        ByteArrayOutputStream defaultOut = new ByteArrayOutputStream();
        JsonIo.toJson(defaultOut, map, defaultOpts);

        String defaultJson = defaultOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"a\":1}", defaultJson.trim());

        // The stream is closed; any further write must throw an IOException.
        try {
            defaultOut.write('x');
            fail("Expected IOException because the stream should be closed");
        } catch (Exception ignored) {
            // Expected – the stream is closed.
        }

        // --------------------------------------------------------------------
        // 2. closeStream = false – the stream must stay open after serialization.
        //    Type information is also suppressed here.
        // --------------------------------------------------------------------
        ByteArrayOutputStream openOut = new ByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)          // keep the stream open
                .showTypeInfo(TypeInfo.NO)   // no @type metadata
                .build();

        JsonIo.toJson(openOut, map, opts);

        // Verify JSON part is correct.
        String jsonPart = openOut.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"a\":1}", jsonPart);

        // Write additional data; the stream must stay open.
        String extra = "extra";
        openOut.write(extra.getBytes(StandardCharsets.UTF_8));

        String combined = openOut.toString(StandardCharsets.UTF_8.name());
        assertThat(combined, Matchers.startsWith("{\"a\":1}"));
        assertThat(combined, Matchers.endsWith(extra));

        // --------------------------------------------------------------------
        // 3. Null OutputStream – should throw IllegalArgumentException.
        // --------------------------------------------------------------------
        try {
            JsonIo.toJson((OutputStream) null, map, null);
            fail("Expected IllegalArgumentException for null OutputStream");
        } catch (IllegalArgumentException expected) {
            // Expected exception.
        }
    }
}
