package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.*;

public class JsonWriter_processFields_12_SDTest {

    /** Simple POJO used for the test. */
    public static class TestBean {
        public int intValue = 42;
        public String stringValue = "testString";
    }

    /**
     * Sub‑class of {@link JsonWriter} that makes the protected {@code processFields}
     * method visible for testing.
     */
    public static class TestableJsonWriter extends JsonWriter {
        /** Construct a writer with a dummy output stream – the stream is never used in this test. */
        public TestableJsonWriter() {
            super(new ByteArrayOutputStream());
        }

        /** Expose the protected {@code processFields} method for the test. */
        public void invokeProcessFields(Deque<Object> stack, Object obj) {
            super.processFields(stack, obj);
        }
    }

    @Test
    public void testProcessFields() {
        // Arrange – create writer, stack and a bean instance.
        TestableJsonWriter writer = new TestableJsonWriter();
        Deque<Object> stack = new ArrayDeque<>();
        TestBean bean = new TestBean();

        // Act – invoke the method under test.
        writer.invokeProcessFields(stack, bean);

        // Assert – the stack should now contain the values of the bean's fields.
        // The exact order is not guaranteed (it depends on reflection order),
        // therefore we only verify that both expected values are present.
        assertEquals("Two field values should have been pushed onto the stack", 2, stack.size());

        List<Object> collected = new ArrayList<>(stack);
        assertTrue("Stack should contain the int field value", collected.contains(bean.intValue));
        assertTrue("Stack should contain the String field value", collected.contains(bean.stringValue));
    }
}
