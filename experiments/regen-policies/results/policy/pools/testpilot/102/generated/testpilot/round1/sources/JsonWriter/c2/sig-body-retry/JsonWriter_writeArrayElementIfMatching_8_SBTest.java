package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SBTest {

    /**
     * Verifies that the method returns {@code false} when the element type is not assignable,
     * and returns {@code true} (and delegates to {@code writeCustom}) when it is assignable.
     */
    @Test
    public void testWriteArrayElementIfMatching() throws IOException {
        // Arrange – a JsonWriter that records calls to writeCustom and writes a known token.
        class TestJsonWriter extends JsonWriter {
            int writeCustomCalls = 0;

            TestJsonWriter() {
                // JsonWriter does not have a no‑arg constructor; supply a dummy OutputStream.
                super(new ByteArrayOutputStream());
            }

            @Override
            protected boolean writeCustom(Class<?> arrayComponentClass,
                                          Object o,
                                          boolean showType,
                                          Writer output) throws IOException {
                writeCustomCalls++;
                output.write("custom");
                return true;
            }
        }

        TestJsonWriter writer = new TestJsonWriter();
        StringWriter out = new StringWriter();

        // Act – element not assignable to the component class.
        boolean resultNotAssignable = writer.writeArrayElementIfMatching(Number.class,
                                                                        "not a number",
                                                                        false,
                                                                        out);

        // Assert – should be false, no call to writeCustom, and no output written.
        assertFalse("Method should return false when the object is not assignable", resultNotAssignable);
        assertEquals("writeCustom should not be invoked for non‑assignable element", 0, writer.writeCustomCalls);
        assertEquals("No output should be produced for non‑assignable element", "", out.toString());

        // Act – element assignable to the component class.
        boolean resultAssignable = writer.writeArrayElementIfMatching(Number.class,
                                                                     Integer.valueOf(42),
                                                                     false,
                                                                     out);

        // Assert – should be true, writeCustom invoked once, and output contains the token.
        assertTrue("Method should return true when the object is assignable", resultAssignable);
        assertEquals("writeCustom should be invoked exactly once for assignable element", 1, writer.writeCustomCalls);
        assertEquals("Output should contain the string written by writeCustom", "custom", out.toString());
    }
}
