package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the protected {@code JsonWriter#processFields(Deque<Object>, Object)} method.
 */
public class JsonWriter_processFields_12_STest {

    /** Simple POJO used for the test. */
    public static class Simple {
        public int a = 5;
        private String b = "hello";

        public String getB() {
            return b;
        }
    }

    @Test
    public void testProcessFields() throws Exception {
        // Arrange – create a JsonWriter instance and a simple object to serialize.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);               // use the constructor that takes an OutputStream
        Deque<Object> stack = new ArrayDeque<>();             // empty processing stack
        Simple obj = new Simple();

        // Act – invoke the protected method via reflection.
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);
        processFields.invoke(writer, stack, obj);

        // Assert – the writer's output should contain the expected field/value pairs.
        // JsonWriter's toString() returns the JSON built so far.
        String json = writer.toString();

        // The JSON produced by processFields for the Simple object must contain both fields.
        assertThat(json, containsString("\"a\":5"));
        assertThat(json, containsString("\"b\":\"hello\""));
    }
}
