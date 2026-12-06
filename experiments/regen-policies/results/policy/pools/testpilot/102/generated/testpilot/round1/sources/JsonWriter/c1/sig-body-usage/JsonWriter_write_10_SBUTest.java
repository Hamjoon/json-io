package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBUTest {

    @Test
    public void testWrite() {
        // First object – a map with two entries
        JsonWriter writer = new JsonWriter();
        Map<String, Object> first = new LinkedHashMap<>();
        first.put("num", 42);
        first.put("str", "hello");

        // Write the first object and capture the JSON output
        writer.write(first);
        String jsonFirst = writer.toString();

        // Verify that both fields are present and correctly rendered
        assertThat(jsonFirst, Matchers.containsString("\"num\":42"));
        assertThat(jsonFirst, Matchers.containsString("\"str\":\"hello\""));

        // Second object – a different map to ensure writer state is cleared between writes
        Map<String, Object> second = new LinkedHashMap<>();
        second.put("flag", true);

        // Write the second object using the same writer instance
        writer.write(second);
        String jsonSecond = writer.toString();

        // Verify that the new field is present and the old fields are no longer present
        assertThat(jsonSecond, Matchers.containsString("\"flag\":true"));
        assertThat(jsonSecond, Matchers.not(Matchers.containsString("num")));
        assertThat(jsonSecond, Matchers.not(Matchers.containsString("str")));
    }
}
