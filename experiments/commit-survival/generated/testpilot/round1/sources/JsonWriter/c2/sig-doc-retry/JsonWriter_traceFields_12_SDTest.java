package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.*;

public class JsonWriter_traceFields_12_SDTest {

    // Simple POJOs used for the test
    public static class A {
        public B b;
        public A(B b) { this.b = b; }
    }

    public static class B {
        public int value;
        public B(int value) { this.value = value; }
    }

    /**
     * Tests that {@code JsonWriter#traceFields(Deque<Object>, Object)} correctly discovers
     * a non‑null field of the supplied root object and pushes that field value onto the
     * supplied stack. The method is protected, so we invoke it via reflection.
     */
    @Test
    public void testTraceFields() throws Exception {
        // Arrange – create a simple object graph A -> B
        B b = new B(42);
        A a = new A(b);

        // Use a concrete (anonymous) subclass of JsonWriter so we can instantiate it.
        // JsonWriter does not have a no‑arg constructor; it requires an OutputStream.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out) {};

        // Obtain the protected method via reflection and make it accessible.
        Method traceFields = JsonWriter.class.getDeclaredMethod(
                "traceFields", Deque.class, Object.class);
        traceFields.setAccessible(true);

        // The stack that will be populated by traceFields.
        Deque<Object> stack = new ArrayDeque<>();

        // Act – invoke the method with the root object.
        traceFields.invoke(writer, stack, a);

        // Assert – the stack should now contain the B instance (the only non‑null field of A).
        assertEquals("Stack should contain exactly one element after tracing fields", 1, stack.size());
        Object traced = stack.peek(); // top of the stack
        assertSame("The traced object should be the B instance referenced by A", b, traced);
    }
}
