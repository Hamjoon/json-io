package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SBDTest {

    /**
     * Tests that {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}
     * returns {@code true} and delegates to {@code writeCustom} when the element class is assignable,
     * and returns {@code false} without delegating when it is not assignable.
     */
    @Test
    public void testWriteArrayElementIfMatching() {
        // ---------- Assignable case ----------
        // Create a JsonWriter that records calls to writeCustom
        class RecordingWriter extends JsonWriter {
            boolean writeCustomCalled = false;
            Class<?> receivedClass = null;
            Object receivedObject = null;
            boolean receivedShowType = false;
            Writer receivedWriter = null;

            // JsonWriter does not have a no‑arg constructor, so we delegate to one of its
            // existing constructors (the one that takes an OutputStream). The actual stream
            // is irrelevant for this test because we never use the superclass's writing
            // capabilities – we only exercise writeArrayElementIfMatching().
            RecordingWriter() {
                super(new ByteArrayOutputStream());
            }

            @Override
            protected boolean writeCustom(Class<?> cls, Object o, boolean showType, Writer output) {
                writeCustomCalled = true;
                receivedClass = cls;
                receivedObject = o;
                receivedShowType = showType;
                receivedWriter = output;
                // Simulate successful custom write
                return true;
            }
        }

        RecordingWriter writer = new RecordingWriter();
        Writer out = new StringWriter();

        // Number is assignable from Integer
        boolean result = writer.writeArrayElementIfMatching(Number.class, Integer.valueOf(42), true, out);

        assertTrue("Method should return true when class is assignable", result);
        assertTrue("writeCustom should have been called for assignable type", writer.writeCustomCalled);
        assertEquals("Class passed to writeCustom should be the array component class",
                Number.class, writer.receivedClass);
        assertEquals("Object passed to writeCustom should be the original element",
                Integer.valueOf(42), writer.receivedObject);
        assertTrue("showType flag should be passed through", writer.receivedShowType);
        assertSame("Writer instance should be passed through", out, writer.receivedWriter);

        // ---------- Non‑assignable case ----------
        RecordingWriter writer2 = new RecordingWriter();
        Writer out2 = new StringWriter();

        // String is NOT assignable from Integer
        boolean result2 = writer2.writeArrayElementIfMatching(String.class, Integer.valueOf(7), false, out2);

        assertFalse("Method should return false when class is not assignable", result2);
        assertFalse("writeCustom must NOT be called for non‑assignable type", writer2.writeCustomCalled);
    }
}
