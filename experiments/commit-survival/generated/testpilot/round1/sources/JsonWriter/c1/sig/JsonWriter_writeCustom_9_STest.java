package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Method;

public class JsonWriter_writeCustom_9_STest {

    @Test
    public void testWriteCustom() throws Exception {
        // Arrange – create a JsonWriter instance and obtain the protected method via reflection
        JsonWriter jsonWriter = new JsonWriter();
        Method writeCustom = JsonWriter.class.getDeclaredMethod(
                "writeCustom",
                Class.class,
                Object.class,
                boolean.class,
                Writer.class);
        writeCustom.setAccessible(true);

        // ---- Positive case: object with @JsonValue method ----
        class Custom {
            @JsonValue
            public String toJson() {
                return "custom";
            }
        }

        StringWriter outCustom = new StringWriter();
        boolean handledCustom = (Boolean) writeCustom.invoke(
                jsonWriter,
                Custom.class,
                new Custom(),
                false,
                outCustom);

        // Assert that the custom handler was used and the output is the JSON string representation
        assertTrue("writeCustom should return true for @JsonValue annotated objects", handledCustom);
        assertEquals("The writer should output the JSON string returned by the @JsonValue method",
                "\"custom\"", outCustom.toString());

        // ---- Negative case: object without @JsonValue method ----
        StringWriter outPlain = new StringWriter();
        boolean handledPlain = (Boolean) writeCustom.invoke(
                jsonWriter,
                Object.class,
                new Object(),
                false,
                outPlain);

        // Assert that the method reports it did not handle the object and writes nothing
        assertFalse("writeCustom should return false for objects without @JsonValue", handledPlain);
        assertEquals("No output should be written for non‑custom objects", "", outPlain.toString());
    }
}
