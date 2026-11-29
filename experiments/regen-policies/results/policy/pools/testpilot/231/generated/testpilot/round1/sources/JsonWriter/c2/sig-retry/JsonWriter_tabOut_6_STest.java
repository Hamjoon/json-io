package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Arrange: create a JsonWriter with pretty‑print enabled
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos, true);

        // Force a known indentation depth (tabCount = 3)
        Field tabCountField = JsonWriter.class.getDeclaredField("tabCount");
        tabCountField.setAccessible(true);
        tabCountField.setInt(jsonWriter, 3);

        // Act: call the method under test
        jsonWriter.tabOut();

        // Assert: a newline followed by three tab characters should have been written
        String actual = baos.toString(StandardCharsets.UTF_8.name());
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs",
                     expected, actual);
    }
}
