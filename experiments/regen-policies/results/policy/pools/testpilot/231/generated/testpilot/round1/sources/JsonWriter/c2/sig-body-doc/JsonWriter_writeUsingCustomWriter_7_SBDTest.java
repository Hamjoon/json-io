package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests the {@link JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)} method.
 */
public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    // Simple POJO used for custom‑writer registration
    private static class TestBean {
        // no fields needed
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a JsonWriter and register a custom writer for TestBean
        // --------------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();

        jsonWriter.addCustomWriter(TestBean.class, (obj, showType, output) -> {
            // The custom writer simply writes a fixed JSON fragment.
            output.write("{\"custom\":true}");
        });

        // --------------------------------------------------------------------
        // Act & Assert – case 1: object with a registered custom writer
        // --------------------------------------------------------------------
        Writer outWithCustom = new StringWriter();
        boolean writtenWithCustom = jsonWriter.writeUsingCustomWriter(new TestBean(), true, outWithCustom);

        assertTrue("Custom writer should have been invoked and return true", writtenWithCustom);
        assertEquals("Custom writer should have written the expected JSON",
                "{\"custom\":true}", outWithCustom.toString());

        // --------------------------------------------------------------------
        // Act & Assert – case 2: object without a registered custom writer
        // --------------------------------------------------------------------
        Writer outWithoutCustom = new StringWriter();
        boolean writtenWithoutCustom = jsonWriter.writeUsingCustomWriter("plain string", true, outWithoutCustom);

        assertFalse("No custom writer registered for String, should return false", writtenWithoutCustom);
        assertEquals("Output should remain empty when no custom writer is used",
                "", outWithoutCustom.toString());
    }
}
