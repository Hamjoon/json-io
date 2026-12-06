package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_STest {

    // Simple POJO with a @JsonValue method that returns a plain String.
    public static class SimpleCustom {
        @JsonValue
        public String asJson() {
            return "hello";
        }
    }

    // Subclass JsonWriter to expose the protected writeCustom method for testing.
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            super();
        }

        public boolean callWriteCustom(Class<?> arrayComponentClass, Object o, boolean showType, StringWriter output) throws IOException {
            // The original method expects a java.io.Writer; StringWriter is a subclass.
            return super.writeCustom(arrayComponentClass, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // Arrange
        SimpleCustom customObj = new SimpleCustom();
        TestableJsonWriter writer = new TestableJsonWriter();
        StringWriter out = new StringWriter();

        // Act
        boolean handled = writer.callWriteCustom(SimpleCustom.class, customObj, false, out);
        String json = out.toString();

        // Assert
        assertTrue("writeCustom should report that it handled the object", handled);
        // The @JsonValue method returns the plain string "hello", which should be written as a JSON string.
        assertEquals("\"hello\"", json);
    }
}
