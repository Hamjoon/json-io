package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonClassWriter;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.IOException;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#objectToJson(Object)}.
 */
public class JsonWriter_write_10_SDUTest {

    /** Simple POJO used for default serialization testing. */
    public static class Simple {
        public int id;
        public String name;

        public Simple(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** POJO used for custom writer testing. */
    public static class MyCustom {
        private final String customField;

        public MyCustom(String customField) {
            this.customField = customField;
        }

        public String getCustomField() {
            return customField;
        }
    }

    @Test
    public void testWrite() throws IOException {
        // ----- Default writer test -------------------------------------------------
        Simple simple = new Simple(42, "answer");
        // JsonWriter provides static helper methods; no need to instantiate it.
        String defaultJson = JsonWriter.objectToJson(simple);

        // The default JsonWriter includes type information by default; we only care that
        // the fields appear correctly in the output.
        assertThat(defaultJson, Matchers.containsString("\"id\":42"));
        assertThat(defaultJson, Matchers.containsString("\"name\":\"answer\""));

        // ----- Custom writer test --------------------------------------------------
        // Register a custom writer that emits a very specific JSON format.
        JsonClassWriter customWriter = new JsonClassWriter() {
            @Override
            public void write(Object obj, boolean showType, java.io.Writer output, Map<String, Object> args) throws IOException {
                MyCustom mc = (MyCustom) obj;
                // Emit a minimal JSON object without any type metadata.
                output.write("{\"customField\":\"" + mc.getCustomField() + "\"}");
            }
        };

        // Register the custom writer with JsonWriter (static registration).
        JsonWriter.addWriter(MyCustom.class, customWriter);

        // Build default WriteOptions – we only need them to invoke the overload that accepts options.
        WriteOptions options = new WriteOptionsBuilder().build();

        MyCustom myCustom = new MyCustom("hello world");
        // Use the overload that takes WriteOptions so the custom writer is honoured.
        String customJson = JsonWriter.objectToJson(myCustom, options);

        // The custom writer should produce exactly the JSON we defined.
        assertEquals("{\"customField\":\"hello world\"}", customJson);
    }
}
