package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBUTest {

    @Test
    public void testWrite() throws Exception {
        // First object – a map with two entries
        Map<String, Object> first = new LinkedHashMap<>();
        first.put("num", 42);
        first.put("str", "hello");

        // Write the first object and capture the JSON output
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(out1);
        writer1.write(first);
        String jsonFirst = out1.toString(StandardCharsets.UTF_8.name());

        // Verify that both fields are present and correctly rendered
        assertThat(jsonFirst, Matchers.containsString("\"num\":42"));
        assertThat(jsonFirst, Matchers.containsString("\"str\":\"hello\""));

        // Second object – a different map to ensure writer state is cleared between writes
        Map<String, Object> second = new LinkedHashMap<>();
        second.put("flag", true);

        // Write the second object using a fresh writer instance
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(out2);
        writer2.write(second);
        String jsonSecond = out2.toString(StandardCharsets.UTF_8.name());

        // Verify that the new field is present and the old fields are no longer present
        assertThat(jsonSecond, Matchers.containsString("\"flag\":true"));
        assertThat(jsonSecond, Matchers.not(Matchers.containsString("num")));
        assertThat(jsonSecond, Matchers.not(Matchers.containsString("str")));
    }
}
