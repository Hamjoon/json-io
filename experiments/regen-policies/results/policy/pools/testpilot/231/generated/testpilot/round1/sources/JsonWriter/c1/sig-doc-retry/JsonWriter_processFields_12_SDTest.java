package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.*;

public class JsonWriter_processFields_12_SDTest {

    /** Simple bean used for the test – two fields of different types. */
    public static class TestBean {
        private int id;
        private String name;

        public TestBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /**
     * Sub‑class of {@link JsonWriter} that exposes the protected {@code processFields}
     * method so it can be invoked from the test.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter() {
            // JsonWriter expects an OutputStream; use a dummy ByteArrayOutputStream.
            super(new ByteArrayOutputStream());
        }

        /** Delegates to the protected method in the superclass. */
        void callProcessFields(Deque<Object> stack, Object obj) {
            super.processFields(stack, obj);
        }
    }

    @Test
    public void testProcessFields() {
        // Arrange – create a bean and the objects needed for the call.
        TestBean bean = new TestBean(42, "foobar");
        Deque<Object> stack = new ArrayDeque<>();
        TestJsonWriter writer = new TestJsonWriter();

        // Act – invoke the protected method via the subclass helper.
        writer.callProcessFields(stack, bean);

        // Assert – the stack should now contain the two field values of the bean.
        assertEquals("Two field values should have been pushed onto the stack", 2, stack.size());

        // The order of insertion is the declaration order (id then name) in the current
        // implementation of JsonWriter, but we verify both values are present.
        assertTrue("Stack should contain the int field value", stack.contains(42));
        assertTrue("Stack should contain the String field value", stack.contains("foobar"));
    }
}
