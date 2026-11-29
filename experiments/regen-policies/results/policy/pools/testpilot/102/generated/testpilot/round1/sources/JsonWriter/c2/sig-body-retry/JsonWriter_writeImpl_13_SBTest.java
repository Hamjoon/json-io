package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws Exception {
        // -----------------------------------------------------------------
        // 1. Security check – prohibited types must be written as the literal
        //    JSON null value.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", baos1.toString(StandardCharsets.UTF_8.name()));

        // -----------------------------------------------------------------
        // 2. Normal primitive/value handling – an Integer should be written
        //    as its JSON numeric representation.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeImpl(123, false);
        assertEquals("123", baos2.toString(StandardCharsets.UTF_8.name()));

        // -----------------------------------------------------------------
        // 3. Simple collection handling – a Map with a single entry should be
        //    rendered as a JSON object.  The exact ordering of keys is not
        //    guaranteed, so we assert on the presence of the expected fragment.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        writer3.writeImpl(map, false);
        String json = baos3.toString(StandardCharsets.UTF_8.name()).trim();

        // The output must start with '{' and contain the key/value pair.
        assertThat(json, Matchers.startsWith("{"));
        assertThat(json, Matchers.containsString("\"a\":\"b\""));
        // It must also end with '}'.
        assertThat(json, Matchers.endsWith("}"));
    }
}
