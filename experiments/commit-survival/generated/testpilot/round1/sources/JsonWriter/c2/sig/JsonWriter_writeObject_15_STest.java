package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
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
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1);
        writer1.writeObject(map, true, false);
        String jsonWithType = sw1.toString();

        // The JSON must contain the @type attribute and the map entries
        assertThat(jsonWithType, Matchers.containsString("@type"));
        assertThat(jsonWithType, Matchers.containsString("\"one\":1"));
        assertThat(jsonWithType, Matchers.containsString("\"two\":2"));

        // 2) showType = false, bodyOnly = false -> no @type attribute
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2);
        writer2.writeObject(map, false, false);
        String jsonWithoutType = sw2.toString();

        assertThat(jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        assertThat(jsonWithoutType, Matchers.containsString("\"one\":1"));
        assertThat(jsonWithoutType, Matchers.containsString("\"two\":2"));

        // 3) showType = true, bodyOnly = true -> body only, no @type wrapper
        StringWriter sw3 = new StringWriter();
        JsonWriter writer3 = new JsonWriter(sw3);
        writer3.writeObject(map, true, true);
        String jsonBodyOnly = sw3.toString();

        // When bodyOnly is true the output should be a plain JSON object without @type
        assertThat(jsonBodyOnly, Matchers.not(Matchers.containsString("@type")));
        assertThat(jsonBodyOnly, Matchers.containsString("\"one\":1"));
        assertThat(jsonBodyOnly, Matchers.containsString("\"two\":2"));
    }
}
