package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws IOException {
        // Arrange: create a JsonWriter with pretty‑print enabled
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter, true);

        // Force a known indentation depth
        Accessor.set(jsonWriter, "tabCount", 3);

        // Act: call the method under test
        jsonWriter.tabOut();

        // Assert: a newline followed by three tab characters should have been written
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs",
                     expected, stringWriter.toString());
    }
}
