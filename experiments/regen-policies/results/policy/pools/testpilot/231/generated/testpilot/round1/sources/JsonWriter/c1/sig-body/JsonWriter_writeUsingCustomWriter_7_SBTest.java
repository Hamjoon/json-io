package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    // Simple POJO used for the custom‑writer test
    public static class TestObj {
        public int id = 42;
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange ------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();          // instance under test
        StringWriter out = new StringWriter();            // capture output
        TestObj obj = new TestObj();                       // object to write

        // Capture the showType flag that the writer receives
        final boolean[] capturedShowType = new boolean[1];

        // Register a custom writer for TestObj that writes a known JSON fragment
        CustomWriter custom = new CustomWriter() {
            @Override
            public boolean write(Object o, boolean showType, Writer output) throws IOException {
                capturedShowType[0] = showType;
                output.write("{\"custom\":true}");
                return true;                               // indicate success
            }
        };
        JsonWriter.addCustomWriter(TestObj.class, custom);

        try {
            // Act ----------------------------------------------------------------
            boolean result = jsonWriter.writeUsingCustomWriter(obj, true, out);

            // Assert -------------------------------------------------------------
            assertTrue("The custom writer should report success", result);
            assertEquals("The output should be exactly what the custom writer wrote",
                         "{\"custom\":true}", out.toString());
            assertTrue("The showType flag should be propagated to the custom writer",
                       capturedShowType[0]);
        } finally {
            // Clean‑up: remove the custom writer so other tests are not affected
            JsonWriter.removeCustomWriter(TestObj.class);
        }
    }
}
