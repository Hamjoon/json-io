package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.StringWriter;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_STest {

    /**
     * Verify that {@link JsonWriter#writeUsingCustomWriter(Object, boolean, java.io.Writer)}
     * detects a custom writer via a method annotated with {@link JsonValue},
     * writes the JSON produced by that method, and returns {@code true}.
     */
    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange – a simple POJO that supplies its own JSON representation via @JsonValue
        class WithJsonValue {
            @JsonValue
            public Map<String, String> toJson() {
                return Collections.singletonMap("msg", "hello");
            }
        }

        WithJsonValue instance = new WithJsonValue();
        StringWriter writer = new StringWriter();

        // Act – invoke the method under test
        boolean usedCustomWriter = JsonWriter.writeUsingCustomWriter(instance, false, writer);

        // Assert – the method should report that it used a custom writer
        assertTrue("Expected writeUsingCustomWriter to return true for @JsonValue objects", usedCustomWriter);

        // The output should be the JSON produced by the @JsonValue method, without type information
        String expectedJson = "{\"msg\":\"hello\"}";
        assertEquals("The JSON output does not match the value returned by the @JsonValue method",
                expectedJson, writer.toString());
    }
}
