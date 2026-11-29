package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SBDTest {

    /**
     * Tests {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)} for both
     * the assignable‑type path (where a custom writer is invoked) and the non‑assignable path
     * (where the method should return {@code false} and not write anything).
     */
    @Test
    public void testWriteArrayElementIfMatching() throws IOException {
        // --------------------------------------------------------------------
        // Helper JsonWriter that overrides writeCustom to produce a known output.
        // --------------------------------------------------------------------
        class TestWriter extends JsonWriter {
            // records whether writeCustom was invoked
            final StringBuilder callLog = new StringBuilder();

            // JsonWriter does not have a no‑arg constructor, so we must supply an
            // OutputStream (the actual stream is irrelevant for the test).
            TestWriter() {
                super(new ByteArrayOutputStream());
            }

            @Override
            protected boolean writeCustom(Class<?> arrayComponentClass,
                                          Object o,
                                          boolean showType,
                                          Writer output) throws IOException {
                // write a deterministic token so we can assert on it
                output.write("\"custom\"");
                callLog.append("called");
                return true;
            }
        }

        TestWriter writer = new TestWriter();

        // --------------------------------------------------------------
        // 1. Assignable case – Number.class is assignable from Integer.
        // --------------------------------------------------------------
        StringWriter outAssignable = new StringWriter();
        boolean resultAssignable = writer.writeArrayElementIfMatching(
                Number.class,               // array component type
                Integer.valueOf(42),        // object to write
                false,                      // showType flag (irrelevant for this test)
                outAssignable);             // destination writer

        assertTrue("Method should return true when the component class matches and custom writer runs",
                resultAssignable);
        assertEquals("Custom writer output should be written to the provided Writer",
                "\"custom\"", outAssignable.toString());
        assertEquals("writeCustom should have been invoked exactly once",
                "called", writer.callLog.toString());

        // --------------------------------------------------------------
        // 2. Non‑assignable case – String.class is NOT assignable from Integer.
        // --------------------------------------------------------------
        StringWriter outNonAssignable = new StringWriter();
        boolean resultNonAssignable = writer.writeArrayElementIfMatching(
                String.class,               // array component type that does NOT match
                Integer.valueOf(42),        // same object instance
                false,
                outNonAssignable);

        assertFalse("Method should return false when the component class does not match",
                resultNonAssignable);
        assertEquals("No output should be written when the component class does not match",
                "", outNonAssignable.toString());
        // callLog should remain unchanged because writeCustom must not be called.
        assertEquals("writeCustom must not be invoked for non‑assignable types",
                "called", writer.callLog.toString());
    }
}
