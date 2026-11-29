package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Tests the protected {@code JsonWriter#processFields(Deque<Object>, Object)} method.
 * The test creates a simple POJO, invokes the method via reflection and verifies that
 * the generated JSON fragment contains the expected field names and values.
 */
public class JsonWriter_processFields_12_STest {

    @Test
    public void testProcessFields() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a simple POJO with both public and private fields.
        // --------------------------------------------------------------------
        class SimplePojo {
            public int    publicInt   = 42;
            private String privateStr = "hello";
        }

        SimplePojo pojo = new SimplePojo();

        // JsonWriter writes to an OutputStream – we use a ByteArrayOutputStream
        // to capture the output.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(out);   // JsonWriter has a public ctor taking an OutputStream

        // The stack argument is used internally by JsonWriter to detect cycles.
        // For this isolated test an empty stack is sufficient.
        Deque<Object> stack = new ArrayDeque<>();

        // --------------------------------------------------------------------
        // Act – invoke the protected method via reflection.
        // --------------------------------------------------------------------
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);
        processFields.invoke(jsonWriter, stack, pojo);

        // --------------------------------------------------------------------
        // Assert – the output must contain the two fields with correct JSON syntax.
        // --------------------------------------------------------------------
        String json = out.toString(StandardCharsets.UTF_8.name());

        // The method does not write surrounding braces; it only writes the
        // name/value pairs. Therefore we only check for the expected fragments.
        assertThat(json, Matchers.containsString("\"publicInt\":42"));
        assertThat(json, Matchers.containsString("\"privateStr\":\"hello\""));
    }
}
