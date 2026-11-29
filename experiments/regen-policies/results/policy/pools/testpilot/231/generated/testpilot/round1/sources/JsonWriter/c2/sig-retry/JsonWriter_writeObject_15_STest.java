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
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_STest {

    @Test
    public void testWriteObject() throws Exception {
        // Prepare a simple map that will be serialized.
        Map<String, String> map = new LinkedHashMap<>();
        map.put("key", "value");

        // -----------------------------------------------------------------
        // 1) Serialize without type information (showType = false)
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosNoType = new ByteArrayOutputStream();
        JsonWriter writerNoType = new JsonWriter(baosNoType);
        writerNoType.writeObject(map, false, false);
        String jsonNoType = baosNoType.toString(StandardCharsets.UTF_8.name());

        // The JSON must contain the key/value pair.
        assertThat(jsonNoType, Matchers.containsString("\"key\":\"value\""));
        // It must NOT contain the fully‑qualified class name when showType is false.
        assertThat(jsonNoType, Matchers.not(Matchers.containsString("java.util.LinkedHashMap")));

        // -----------------------------------------------------------------
        // 2) Serialize with type information (showType = true)
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosWithType = new ByteArrayOutputStream();
        JsonWriter writerWithType = new JsonWriter(baosWithType);
        writerWithType.writeObject(map, true, false);
        String jsonWithType = baosWithType.toString(StandardCharsets.UTF_8.name());

        // The JSON must still contain the key/value pair.
        assertThat(jsonWithType, Matchers.containsString("\"key\":\"value\""));
        // When showType is true the output must contain the class name.
        assertThat(jsonWithType, Matchers.containsString("java.util.LinkedHashMap"));
    }
}
