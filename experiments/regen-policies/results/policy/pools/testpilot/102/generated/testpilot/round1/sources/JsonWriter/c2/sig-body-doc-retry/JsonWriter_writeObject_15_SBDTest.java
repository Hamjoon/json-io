package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBDTest {

    /** Simple POJO used for serialization tests. */
    static class Simple {
        public int x = 5;
    }

    @Test
    public void testWriteObject() throws IOException {
        // -----------------------------------------------------------------
        // 1. Full object output with type information (showType = true,
        //    bodyOnly = false). Expect a JSON object that contains the
        //    "@type" field and the field "x".
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosFull = new ByteArrayOutputStream();
        JsonWriter writerFull = new JsonWriter(baosFull);
        writerFull.writeObject(new Simple(), true, false);
        String jsonFull = baosFull.toString(StandardCharsets.UTF_8.name());

        assertThat(jsonFull, Matchers.allOf(
                Matchers.containsString("\"@type\""),
                Matchers.containsString("\"x\":5")
        ));

        // -----------------------------------------------------------------
        // 2. Body‑only output (bodyOnly = true). No surrounding braces,
        //    no "@type" field, only the field representation.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosBody = new ByteArrayOutputStream();
        JsonWriter writerBody = new JsonWriter(baosBody);
        writerBody.writeObject(new Simple(), true, true);
        String jsonBody = baosBody.toString(StandardCharsets.UTF_8.name()).trim();

        // No opening/closing braces
        assertThat(jsonBody, Matchers.not(Matchers.containsString("{")));
        assertThat(jsonBody, Matchers.not(Matchers.containsString("}")));

        // No type information
        assertThat(jsonBody, Matchers.not(Matchers.containsString("@type")));

        // Field must be present
        assertThat(jsonBody, Matchers.containsString("\"x\":5"));
    }
}
