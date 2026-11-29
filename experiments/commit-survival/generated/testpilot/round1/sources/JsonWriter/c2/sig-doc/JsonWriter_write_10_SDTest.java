package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SDTest {

    /** Simple POJO used for default serialization testing. */
    static class SimpleBean {
        public int id = 5;
        public String name = "test";
    }

    /** POJO that implements {@link JsonValue} to provide a custom JSON representation. */
    static class CustomJson implements JsonValue {
        private final String custom = "customValue";

        @Override
        public Object toJsonValue() {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("type", "custom");
            map.put("value", custom);
            return map;
        }
    }

    @Test
    public void testWrite() {
        // ----- Default serialization of a regular POJO -----
        SimpleBean bean = new SimpleBean();
        String beanJson = JsonWriter.write(bean);
        // The JSON string should contain the two fields with correct values.
        assertThat(beanJson, Matchers.containsString("\"id\":5"));
        assertThat(beanJson, Matchers.containsString("\"name\":\"test\""));

        // ----- Serialization of an object that implements JsonValue -----
        CustomJson custom = new CustomJson();
        String customJson = JsonWriter.write(custom);
        // The custom JSON representation should be emitted.
        assertThat(customJson, Matchers.containsString("\"type\":\"custom\""));
        assertThat(customJson, Matchers.containsString("\"value\":\"customValue\""));
    }
}
