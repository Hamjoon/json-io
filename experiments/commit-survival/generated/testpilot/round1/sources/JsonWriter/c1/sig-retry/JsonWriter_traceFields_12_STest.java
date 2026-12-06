package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Deque;
import java.util.ArrayDeque;
import java.io.ByteArrayOutputStream;

/**
 * Tests the protected {@code traceFields(Deque<Object>, Object)} method of {@link JsonWriter}.
 * The test uses a concrete subclass that exposes the method as {@code public} so it can be
 * invoked from the test code.
 */
public class JsonWriter_traceFields_12_STest {

    /** Simple POJO used for the test. */
    public static class Simple {
        public String name;
        public int count;
        public Nested nested;
    }

    /** Nested POJO referenced from {@link Simple}. */
    public static class Nested {
        public String data;
    }

    /** Helper subclass that makes the protected method accessible. */
    private static class TestableJsonWriter extends JsonWriter {
        /** Construct a JsonWriter with a dummy output stream. */
        public TestableJsonWriter() {
            super(new ByteArrayOutputStream());
        }

        public void callTraceFields(Deque<Object> stack, Object obj) {
            // invoke the protected method from the superclass
            super.traceFields(stack, obj);
        }
    }

    @Test
    public void testTraceFields() {
        // Arrange – create the writer, a stack and a test object graph
        TestableJsonWriter writer = new TestableJsonWriter();
        Deque<Object> stack = new ArrayDeque<>();

        Simple root = new Simple();
        root.name = "rootName";
        root.count = 123;
        root.nested = new Nested();
        root.nested.data = "nestedData";

        // Act – trace the fields of the root object
        writer.callTraceFields(stack, root);

        // Assert – the stack must contain the non‑primitive field (the nested object)
        assertThat("Stack should contain the nested object discovered via field tracing",
                stack, Matchers.hasItem(root.nested));

        // Primitive / immutable fields must not be added to the stack
        assertFalse("String field should not be added to the stack", stack.contains(root.name));
        assertFalse("int field (autoboxed) should not be added to the stack", stack.contains(root.count));

        // The stack should contain at most the objects discovered (no extra entries)
        // In the current implementation only the nested object is added, so size should be 1.
        assertEquals("Unexpected number of entries in the stack after tracing", 1, stack.size());
    }
}
