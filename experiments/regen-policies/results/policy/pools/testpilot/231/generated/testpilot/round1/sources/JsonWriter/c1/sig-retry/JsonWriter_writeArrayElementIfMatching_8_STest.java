package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // JsonWriter requires an OutputStream; we provide a dummy one because the
        // method under test writes to the supplied Writer, not to the stream
        // held by the JsonWriter instance.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // 1. Matching String element
        Writer out = new StringWriter();
        boolean written = jsonWriter.writeArrayElementIfMatching(String.class, "hello", false, out);
        assertTrue("String element should be written", written);
        assertEquals("\"hello\"", out.toString());

        // 2. Matching Integer element
        out = new StringWriter();
        written = jsonWriter.writeArrayElementIfMatching(Integer.class, 42, false, out);
        assertTrue("Integer element should be written", written);
        assertEquals("42", out.toString());

        // 3. Non‑matching element (Object type that JsonWriter does not handle directly)
        out = new StringWriter();
        written = jsonWriter.writeArrayElementIfMatching(Object.class, new Object(), false, out);
        assertFalse("Non‑matching element should not be written", written);
        assertEquals("", out.toString());

        // 4. Matching element with type hint requested (showType = true)
        out = new StringWriter();
        written = jsonWriter.writeArrayElementIfMatching(String.class, "world", true, out);
        assertTrue("String element with type hint should be written", written);
        // When showType is true JsonWriter prefixes the value with the type hint,
        // e.g. {"@type":"java.lang.String","value":"world"}.
        // We only assert that the original value appears in the output.
        assertThat(out.toString(), Matchers.containsString("\"world\""));
    }
}
