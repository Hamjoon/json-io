package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBTest {

    @Test
    public void testWriteObject() throws Exception {
        // Prepare a simple map to be serialized
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // -----------------------------------------------------------------
        // 1) Normal mode (bodyOnly = false) with type information shown
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosFull = new ByteArrayOutputStream();
        JsonWriter writerFull = new JsonWriter(baosFull);
        // bodyOnly = false, showTypeInfo = true
        writerFull.writeObject(map, false, true);
        String jsonFull = baosFull.toString(StandardCharsets.UTF_8.name());

        // The output must start with an opening brace and contain the class name
        assertThat(jsonFull.trim().charAt(0), Matchers.is('{'));
        assertThat(jsonFull, Matchers.containsString("java.util.HashMap"));
        // json‑io uses the "$type" field to embed the class name
        assertThat(jsonFull, Matchers.containsString("\"$type\""));
        // The map entries must be present
        assertThat(jsonFull, Matchers.containsString("\"a\":1"));
        assertThat(jsonFull, Matchers.containsString("\"b\":2"));

        // -----------------------------------------------------------------
        // 2) Body‑only mode (bodyOnly = true) with type information shown
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosBody = new ByteArrayOutputStream();
        JsonWriter writerBody = new JsonWriter(baosBody);
        // bodyOnly = true, showTypeInfo = true
        writerBody.writeObject(map, true, true);
        String jsonBody = baosBody.toString(StandardCharsets.UTF_8.name());

        // No surrounding braces should be written
        assertThat(jsonBody.trim().charAt(0), Matchers.not('{'));
        // Type information must still be present
        assertThat(jsonBody, Matchers.containsString("java.util.HashMap"));
        assertThat(jsonBody, Matchers.containsString("\"$type\""));
        // The map entries must still be present
        assertThat(jsonBody, Matchers.containsString("\"a\":1"));
        assertThat(jsonBody, Matchers.containsString("\"b\":2"));
    }
}
