package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeObject_15_SBTest {

    // Simple POJO used for serialization
    public static class Simple {
        public int x = 5;
    }

    @Test
    public void testWriteObject() throws Exception {
        // -------------------------------------------------
        // 1) Normal mode: show type, not body‑only
        // -------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);               // default options
        Simple simple = new Simple();

        writer1.writeObject(simple, true, false);
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());

        // The output must contain the type marker and the field.
        assertThat(json1, allOf(
                containsString("\"@type\""),
                containsString(simple.getClass().getName()),
                containsString("\"x\":5")
        ));

        // -------------------------------------------------
        // 2) Body‑only mode: no surrounding braces, no type
        // -------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(simple, false, true);
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());

        // Body‑only should not contain the opening/closing braces.
        assertThat(json2, not(containsString("{")));
        assertThat(json2, not(containsString("}")));
        // It must still contain the field representation.
        assertThat(json2, containsString("\"x\":5"));
        // And it must not contain a type marker.
        assertThat(json2, not(containsString("@type")));
    }
}
