package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the protected {@code JsonWriter#processFields(Deque<Object>, Object)} method.
 */
public class JsonWriter_processFields_12_STest {

    // Simple POJO used for the test
    public static class TestBean {
        public int x = 42;
        public String y = "hello";
        // static and transient fields should be ignored by the writer
        public static int ignoredStatic = 99;
        public transient String ignoredTransient = "skip";
    }

    @Test
    public void testProcessFields() throws Exception {
        // Arrange – create a JsonWriter that writes into a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter);

        // The object whose fields we want to process
        TestBean bean = new TestBean();

        // The stack that JsonWriter uses to detect cycles – push the bean as JsonWriter would do
        Deque<Object> stack = new ArrayDeque<>();
        stack.push(bean);

        // Use reflection to make the protected method accessible
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);

        // Act – invoke the method directly
        processFields.invoke(writer, stack, bean);

        // Assert – the generated JSON fragment must contain the two public fields
        String json = stringWriter.toString();

        // The writer does not add surrounding braces when processFields is called directly,
        // but it must emit the field name/value pairs correctly.
        assertThat(json, containsString("\"x\":42"));
        assertThat(json, containsString("\"y\":\"hello\""));

        // Ensure that static and transient fields are not emitted
        assertThat(json, org.hamcrest.Matchers.not(containsString("ignoredStatic")));
        assertThat(json, org.hamcrest.Matchers.not(containsString("ignoredTransient")));
    }
}
