package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDTest {

    /**
     * Simple POJO used for the conversion test.
     */
    public static class Simple {
        public int x;
        public String y;
    }

    @Test
    public void testToJava() {
        // JsonReader needs a JSON source, but the source is irrelevant for this test
        // because we are calling toJava directly with a pre‑constructed root object.
        JsonReader reader = new JsonReader("{}");

        // Build a map that mimics the structure that JsonReader would have parsed
        // from the JSON string {"x":5,"y":"hello"}.
        Map<String, Object> map = new HashMap<>();
        map.put("x", 5);
        map.put("y", "hello");

        // Convert the map to an instance of Simple using the public toJava method.
        Type targetType = Simple.class;
        Object result = reader.toJava(targetType, map);

        // Verify that the conversion produced a Simple instance with the expected field values.
        assertTrue("Result should be an instance of Simple", result instanceof Simple);
        Simple simple = (Simple) result;
        assertEquals("Field x should be set to 5", 5, simple.x);
        assertEquals("Field y should be set to \"hello\"", "hello", simple.y);
    }
}
