package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.StringWriter;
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
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1);
        writer1.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", sw1.toString());

        // -----------------------------------------------------------------
        // 2. Normal primitive/value handling – an Integer should be written
        //    as its JSON numeric representation.
        // -----------------------------------------------------------------
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2);
        writer2.writeImpl(123, false);
        assertEquals("123", sw2.toString());

        // -----------------------------------------------------------------
        // 3. Simple collection handling – a Map with a single entry should be
        //    rendered as a JSON object.  The exact ordering of keys is not
        //    guaranteed, so we assert on the presence of the expected fragment.
        // -----------------------------------------------------------------
        StringWriter sw3 = new StringWriter();
        JsonWriter writer3 = new JsonWriter(sw3);
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        writer3.writeImpl(map, false);
        String json = sw3.toString().trim();

        // The output must start with '{' and contain the key/value pair.
        assertThat(json, Matchers.startsWith("{"));
        assertThat(json, Matchers.containsString("\"a\":\"b\""));
        // It must also end with '}'.
        assertThat(json, Matchers.endsWith("}"));
    }
}
