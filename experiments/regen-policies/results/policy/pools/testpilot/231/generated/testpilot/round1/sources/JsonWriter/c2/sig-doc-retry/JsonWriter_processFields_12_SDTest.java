package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Test for the protected {@code JsonWriter#processFields(Deque<Object>, Object)} method.
 */
public class JsonWriter_processFields_12_SDTest {

    /** Simple bean with two fields – one public, one private – to be processed by JsonWriter. */
    public static class SimpleBean {
        public int number;
        private String text;

        public SimpleBean(int number, String text) {
            this.number = number;
            this.text = text;
        }
    }

    @Test
    public void testProcessFields() throws Exception {
        // Arrange – create a JsonWriter instance (it needs an OutputStream, we give a dummy ByteArrayOutputStream)
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // The method we want to test is protected, so obtain it via reflection and make it accessible.
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);

        // The object graph we will feed to the method.
        SimpleBean bean = new SimpleBean(42, "hello");

        // The stack that JsonWriter uses to keep track of objects to be written.
        Deque<Object> stack = new ArrayDeque<>();

        // Act – invoke the protected method.
        processFields.invoke(writer, stack, bean);

        // Assert – after processing, the stack should contain the values of the two fields.
        // JsonWriter pushes field values onto the stack, so the iteration order is reverse
        // of the declaration order (last field pushed appears first).
        assertEquals("Stack should contain exactly two elements", 2, stack.size());
        assertThat("Stack contents should be the field values in reverse declaration order",
                stack, Matchers.contains("hello", 42));
    }
}
