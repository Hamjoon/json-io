package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a JsonWriter and force a known indentation level
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // The JsonWriter keeps its current indentation in a private field named "tab".
        // It is a StringBuilder in the current implementation of json‑io.
        Field tabField = JsonWriter.class.getDeclaredField("tab");
        tabField.setAccessible(true);
        Object tabObj = tabField.get(writer);

        // Initialise the indentation to a single level (four spaces)
        if (tabObj instanceof StringBuilder) {
            StringBuilder sb = (StringBuilder) tabObj;
            sb.setLength(0);
            sb.append("    ");               // one indentation level
        } else if (tabObj instanceof String) {
            // Fallback for older versions where the field might be a String
            tabField.set(writer, "    ");
        } else {
            fail("Unexpected type for JsonWriter.tab field: " + (tabObj == null ? "null" : tabObj.getClass()));
        }

        // Act – invoke the method under test
        writer.tabIn();   // should reduce the indentation by one level

        // Assert – the indentation should now be empty (no spaces)
        Object after = tabField.get(writer);
        if (after instanceof StringBuilder) {
            assertEquals("Indentation was not reduced correctly", 0, ((StringBuilder) after).length());
        } else if (after instanceof String) {
            assertEquals("Indentation was not reduced correctly", "", (String) after);
        } else {
            fail("Unexpected type for JsonWriter.tab field after tabIn: " + (after == null ? "null" : after.getClass()));
        }
    }
}
