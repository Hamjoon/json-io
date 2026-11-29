package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_processFields_12_STest {

    // Simple POJO used for the test
    public static class Simple {
        public int a = 5;
        public String b = "test";
    }

    @Test
    public void testProcessFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Create an instance of JsonWriter (use the most accessible ctor)
        // ------------------------------------------------------------
        JsonWriter writer;
        try {
            // try a no‑arg constructor first
            writer = JsonWriter.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // fall back to the first declared constructor (most libraries expose one)
            Method[] ctors = JsonWriter.class.getDeclaredMethods();
            writer = (JsonWriter) JsonWriter.class.getDeclaredConstructors()[0].newInstance();
        }

        // ------------------------------------------------------------
        // 2. Obtain the protected processFields method via reflection
        // ------------------------------------------------------------
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);

        // ------------------------------------------------------------
        // 3. Prepare the stack and the test object
        // ------------------------------------------------------------
        Deque<Object> stack = new ArrayDeque<>();
        Simple testObj = new Simple();

        // ------------------------------------------------------------
        // 4. Invoke the method
        // ------------------------------------------------------------
        processFields.invoke(writer, stack, testObj);

        // ------------------------------------------------------------
        // 5. Verify that the internal output buffer now contains the
        //    expected JSON fragments for the two fields.
        // ------------------------------------------------------------
        // The JsonWriter implementation stores its output in a private
        // StringBuilder named "out".  Access it via reflection.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        StringBuilder out = (StringBuilder) outField.get(writer);
        String json = out.toString();

        // The JSON produced by processFields for a simple POJO should
        // contain the field names and values (order is not guaranteed).
        assertThat(json, anyOf(
                containsString("\"a\":5"),
                containsString("\"a\" : 5")
        ));
        assertThat(json, anyOf(
                containsString("\"b\":\"test\""),
                containsString("\"b\" : \"test\"")
        ));

        // ------------------------------------------------------------
        // 6. Verify that the stack is unchanged after processing.
        // ------------------------------------------------------------
        assertTrue("Stack should be empty after processing", stack.isEmpty());
    }
}
