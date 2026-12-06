package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBTest {

    /** Simple POJO used for serialization. */
    public static class Simple {
        public int x = 5;
    }

    @Test
    public void testWriteObject_bodyOnly_withoutBraces_andWithField() throws IOException {
        // Arrange – a writer that writes into a ByteArrayOutputStream so we can inspect the result
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        Simple bean = new Simple();

        // Act – write only the body (no surrounding braces) and do not request type information
        writer.writeObject(bean, false, true);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert – the output must contain the field and its value,
        // and must not be wrapped in the outer '{' '}' characters.
        assertThat("JSON body should contain the field \"x\" with value 5",
                json, Matchers.containsString("\"x\":5"));
        assertFalse("JSON body should not start with '{' when bodyOnly is true", json.startsWith("{"));
        assertFalse("JSON body should not end with '}' when bodyOnly is true", json.endsWith("}"));
    }
}
