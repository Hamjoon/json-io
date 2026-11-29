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
public class JsonWriter_processFields_12_SDTest {

    /** Simple bean used for field‑processing verification. */
    public static class SimpleBean {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testProcessFields() throws Exception {
        // Arrange – a JsonWriter that writes into a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter);

        // The Deque used by the writer to track recursion depth (empty for this test)
        Deque<Object> stack = new ArrayDeque<>();

        // The object whose fields will be processed
        SimpleBean bean = new SimpleBean();

        // Use reflection to make the protected method accessible
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);

        // Act – invoke the method under test
        processFields.invoke(writer, stack, bean);

        // Assert – the output must contain the serialized fields of SimpleBean
        String json = stringWriter.toString();
        assertThat(json, containsString("\"x\":5"));
        assertThat(json, containsString("\"y\":\"test\""));
    }
}
