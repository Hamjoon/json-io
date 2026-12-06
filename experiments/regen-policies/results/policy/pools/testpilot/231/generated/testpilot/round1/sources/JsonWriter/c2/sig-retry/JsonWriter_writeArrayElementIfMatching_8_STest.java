package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

import java.io.StringWriter;
import java.io.Writer;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // JsonWriter requires an OutputStream; we provide a dummy one.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // 1. Matching class (Integer) – should write the value and return true.
        Writer out1 = new StringWriter();
        boolean result1 = jsonWriter.writeArrayElementIfMatching(Integer.class, 42, false, out1);
        assertTrue("Expected true when class matches Integer", result1);
        assertEquals("42", out1.toString());

        // 2. Non‑matching class (String) – should not write anything and return false.
        Writer out2 = new StringWriter();
        boolean result2 = jsonWriter.writeArrayElementIfMatching(String.class, 42, false, out2);
        assertFalse("Expected false when class does not match String", result2);
        assertEquals("Writer should remain empty for non‑matching type", "", out2.toString());

        // 3. Primitive component class (int) – should accept an Integer wrapper and write the value.
        Writer out3 = new StringWriter();
        boolean result3 = jsonWriter.writeArrayElementIfMatching(int.class, 7, false, out3);
        assertTrue("Expected true when primitive int class matches Integer wrapper", result3);
        assertEquals("7", out3.toString());

        // 4. showType flag – when true, the output should contain type information.
        Writer out4 = new StringWriter();
        boolean result4 = jsonWriter.writeArrayElementIfMatching(Integer.class, 5, true, out4);
        assertTrue("Expected true when class matches and showType is true", result4);
        // The exact format may vary, but it must contain the fully‑qualified class name.
        assertThat("Output should contain type information when showType is true",
                out4.toString(), containsString("java.lang.Integer"));
    }
}
