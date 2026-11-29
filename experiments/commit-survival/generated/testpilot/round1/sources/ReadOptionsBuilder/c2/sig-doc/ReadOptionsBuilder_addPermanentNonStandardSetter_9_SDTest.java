package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonReader;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_SDTest {

    /**
     * Simple POJO that has a non‑standard setter for the field {@code value}.
     * The standard JavaBeans setter would be {@code setValue(String)} but we
     * provide an alternative method {@code assign(String)} and register it
     * via {@link ReadOptionsBuilder#addPermanentNonStandardSetter(Class, String, String)}.
     */
    public static class Sample {
        private String value;

        // non‑standard setter
        public void assign(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        // Build a ReadOptions instance that knows about the non‑standard setter.
        ReadOptionsBuilder builder = ReadOptionsBuilder.builder();
        builder.addPermanentNonStandardSetter(Sample.class, "value", "assign");
        ReadOptions options = builder.build();

        // JSON that refers to the field name "value".  The deserializer must use the
        // registered non‑standard setter ("assign") to populate the field.
        String json = "{\"@type\":\"" + Sample.class.getName() + "\",\"value\":\"hello world\"}";

        Object result = JsonReader.read(json, options);
        assertTrue("Deserialized object should be a Sample", result instanceof Sample);

        Sample sample = (Sample) result;
        assertEquals("The non‑standard setter should have been invoked",
                "hello world", sample.getValue());
    }
}
