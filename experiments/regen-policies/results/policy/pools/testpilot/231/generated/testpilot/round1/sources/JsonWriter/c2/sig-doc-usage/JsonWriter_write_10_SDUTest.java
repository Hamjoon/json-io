package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.JsonClassWriter;
import com.cedarsoftware.io.reflect.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.IOException;
import java.io.Writer;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#write(Object)}.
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
        JsonWriter defaultWriter = new JsonWriter();               // uses default options
        String defaultJson = defaultWriter.write(simple);

        // The default JsonWriter includes type information by default; we only care that
        // the fields appear correctly in the output.
        assertThat(defaultJson, Matchers.containsString("\"id\":42"));
        assertThat(defaultJson, Matchers.containsString("\"name\":\"answer\""));

        // ----- Custom writer test --------------------------------------------------
        // Register a custom writer that emits a very specific JSON format.
        JsonClassWriter customWriter = new JsonClassWriter() {
            @Override
            public void write(Object obj, boolean showType, Writer output, Map args) throws IOException {
                MyCustom mc = (MyCustom) obj;
                // Emit a minimal JSON object without any type metadata.
                output.write("{\"customField\":\"" + mc.getCustomField() + "\"}");
            }
        };

        WriteOptions options = new WriteOptionsBuilder()
                .addWriter(MyCustom.class, customWriter)
                .build();

        JsonWriter writerWithCustom = new JsonWriter(options);
        MyCustom myCustom = new MyCustom("hello world");
        String customJson = writerWithCustom.write(myCustom);

        // The custom writer should produce exactly the JSON we defined.
        assertEquals("{\"customField\":\"hello world\"}", customJson);
    }
}
