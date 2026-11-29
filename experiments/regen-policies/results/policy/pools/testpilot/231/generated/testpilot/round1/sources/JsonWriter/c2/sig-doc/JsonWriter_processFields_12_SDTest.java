package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        // Arrange – create a JsonWriter instance (it needs a Writer, we give a dummy StringWriter)
        JsonWriter writer = new JsonWriter(new StringWriter());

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

        // Assert – after processing, the stack should contain the values of the two fields
        // (the order is the declaration order: number then text).
        assertEquals("Stack should contain exactly two elements", 2, stack.size());
        assertThat("Stack contents should be the field values in declaration order",
                stack, Matchers.contains(42, "hello"));
    }
}
