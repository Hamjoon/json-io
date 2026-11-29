package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method should decrement the internal indentation counter but never let it become negative.
 */
public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a JsonWriter that writes to a StringWriter.
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out);

        // Use reflection to access the private 'tab' field that holds the current indentation level.
        Field tabField = JsonWriter.class.getDeclaredField("tab");
        tabField.setAccessible(true);

        // Initial indentation should be zero.
        assertEquals("Initial tab count should be 0", 0, tabField.getInt(writer));

        // Increase indentation once using the public tabOut() method.
        writer.tabOut();
        assertEquals("Tab count should be 1 after one tabOut()", 1, tabField.getInt(writer));

        // Decrease indentation using tabIn() – should go back to zero.
        writer.tabIn();
        assertEquals("Tab count should be 0 after tabIn()", 0, tabField.getInt(writer));

        // Calling tabIn() when already at zero must not make the count negative.
        writer.tabIn();
        assertEquals("Tab count must never become negative", 0, tabField.getInt(writer));
    }
}
