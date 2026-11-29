package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.*;

public class JsonWriter_traceFields_12_SDTest {

    /** Simple POJO used for the test. */
    static class Simple {
        int x = 5;
        String y = "test";
    }

    /**
     * Subclass of {@link JsonWriter} that exposes the protected {@code traceFields}
     * method for testing purposes.
     */
    static class TestWriter extends JsonWriter {
        TestWriter() {
            // JsonWriter does not have a no‑arg constructor; it requires an OutputStream.
            // A ByteArrayOutputStream is sufficient for the purposes of this test.
            super(new ByteArrayOutputStream());
        }

        void callTraceFields(Deque<Object> stack, Object obj) {
            super.traceFields(stack, obj);
        }
    }

    @Test
    public void testTraceFields() {
        // Arrange
        Deque<Object> stack = new ArrayDeque<>();
        Simple bean = new Simple();
        TestWriter writer = new TestWriter();

        // Act
        writer.callTraceFields(stack, bean);

        // Assert – the stack should contain the values of the two fields of Simple
        assertEquals("Stack should contain exactly two elements (the field values).",
                     2, stack.size());

        // The primitive int field is boxed to Integer when added to the stack.
        assertTrue("Stack should contain the integer value of field x.",
                   stack.contains(Integer.valueOf(5)));
        assertTrue("Stack should contain the string value of field y.",
                   stack.contains("test"));
    }
}
