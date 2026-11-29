package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SDUTest {

    @Test
    public void testToJson() {
        // ----- 1. Prepare a simple object to serialize -----
        Map<String, Object> first = new HashMap<>();
        first.put("name", "Alice");
        first.put("age", 30);

        // ----- 2. Build WriteOptions: pretty‑print and keep the stream open -----
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)      // make output human readable
                .closeStream(false)    // do NOT close the stream after writing
                .build();

        // ----- 3. Serialize the first object into a ByteArrayOutputStream -----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, first, options);

        // ----- 4. Verify that JSON was written and is pretty‑printed -----
        String json1 = baos.toString();
        assertTrue("JSON should contain the field \"name\"", json1.contains("\"name\""));
        assertTrue("Pretty‑print should contain line breaks", json1.contains("\n"));
        // The JSON should start with a '{' and end with a '}' (ignoring possible whitespace)
        assertTrue(json1.trim().startsWith("{"));
        assertTrue(json1.trim().endsWith("}"));

        // ----- 5. Serialize a second object using the same stream (stream must stay open) -----
        Map<String, Object> second = new HashMap<>();
        second.put("city", "Paris");
        second.put("population", 2148000);
        JsonIo.toJson(baos, second, options);

        // ----- 6. Verify that the stream now contains both JSON payloads -----
        String combined = baos.toString();
        // The combined output should contain both distinct JSON objects
        assertTrue("Combined output should contain first object's field", combined.contains("\"name\""));
        assertTrue("Combined output should contain second object's field", combined.contains("\"city\""));
        // Ensure that the second object's JSON appears after the first object's JSON
        int firstEnd = combined.indexOf('}') + 1; // end of first JSON object
        int secondStart = combined.indexOf('{', firstEnd);
        assertTrue("Second JSON object should start after the first one", secondStart > firstEnd);

        // ----- 7. Verify that the stream is still open by writing raw bytes directly -----
        try {
            baos.write("\nRAW".getBytes());
        } catch (Exception e) {
            fail("Stream should remain open after toJson when closeStream=false");
        }
        assertTrue("Raw data should be appended", baos.toString().endsWith("RAW"));

        // ----- 8. Verify that passing a null OutputStream throws IllegalArgumentException -----
        try {
            JsonIo.toJson((OutputStream) null, first, options);
            fail("Expected IllegalArgumentException when OutputStream is null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
