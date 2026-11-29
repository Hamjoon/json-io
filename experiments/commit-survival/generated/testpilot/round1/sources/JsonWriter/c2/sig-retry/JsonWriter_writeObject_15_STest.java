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
public class JsonWriter_writeObject_15_STest {

    @Test
    public void testWriteObject() throws Exception {
        // Prepare a simple map to be serialized
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // 1) showType = true, bodyOnly = false  -> type information should be present
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeObject(map, true, false);
        String jsonWithType = baos1.toString(StandardCharsets.UTF_8.name());

        // The JSON must contain the @type attribute and the map entries
        assertThat(jsonWithType, Matchers.containsString("@type"));
        assertThat(jsonWithType, Matchers.containsString("\"one\":1"));
        assertThat(jsonWithType, Matchers.containsString("\"two\":2"));

        // 2) showType = false, bodyOnly = false -> no @type attribute
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(map, false, false);
        String jsonWithoutType = baos2.toString(StandardCharsets.UTF_8.name());

        assertThat(jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        assertThat(jsonWithoutType, Matchers.containsString("\"one\":1"));
        assertThat(jsonWithoutType, Matchers.containsString("\"two\":2"));

        // 3) showType = true, bodyOnly = true -> body only, no @type wrapper
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        writer3.writeObject(map, true, true);
        String jsonBodyOnly = baos3.toString(StandardCharsets.UTF_8.name());

        // When bodyOnly is true the output should be a plain JSON object without @type
        assertThat(jsonBodyOnly, Matchers.not(Matchers.containsString("@type")));
        assertThat(jsonBodyOnly, Matchers.containsString("\"one\":1"));
        assertThat(jsonBodyOnly, Matchers.containsString("\"two\":2"));
    }
}
