package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a JsonWriter with pretty‑print enabled and set a known depth
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosPretty = new ByteArrayOutputStream();
        JsonWriter writerPretty = new JsonWriter(baosPretty, true); // pretty‑print = true

        // Force the internal depth to a known value (e.g., 3)
        setPrivateInt(writerPretty, "depth", 3);

        // Determine the indentation string used by JsonWriter (normally two spaces)
        String indent = getIndentString(writerPretty);

        // -----------------------------------------------------------------
        // 2. Invoke tabOut() and verify the output contains a newline followed
        //    by the correct number of indentation strings
        // -----------------------------------------------------------------
        writerPretty.tabOut(); // method under test

        String actualPretty = baosPretty.toString(StandardCharsets.UTF_8.name());

        StringBuilder expectedPretty = new StringBuilder();
        expectedPretty.append('\n');
        for (int i = 0; i < 3; i++) {
            expectedPretty.append(indent);
        }
        assertEquals(
                "tabOut should emit a newline and the proper indentation when pretty‑print is on",
                expectedPretty.toString(),
                actualPretty
        );

        // -----------------------------------------------------------------
        // 3. Repeat the test with pretty‑print disabled – output must be empty
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosCompact = new ByteArrayOutputStream();
        JsonWriter writerCompact = new JsonWriter(baosCompact, false); // pretty‑print = false
        setPrivateInt(writerCompact, "depth", 3); // depth should be ignored

        writerCompact.tabOut(); // should produce no output

        String actualCompact = baosCompact.toString(StandardCharsets.UTF_8.name());
        assertEquals(
                "tabOut should produce no output when pretty‑print is off",
                "",
                actualCompact
        );
    }

    // -----------------------------------------------------------------
    // Helper: set a private int field (e.g., depth) via reflection
    // -----------------------------------------------------------------
    private static void setPrivateInt(Object target, String fieldName, int value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setInt(target, value);
    }

    // -----------------------------------------------------------------
    // Helper: obtain the indentation string used by JsonWriter.
    // It may be a static field named "tab" or an instance field named "tab".
    // If not found, fall back to two spaces (the default in the library).
    // -----------------------------------------------------------------
    private static String getIndentString(JsonWriter writer) {
        try {
            Field f = JsonWriter.class.getDeclaredField("tab");
            f.setAccessible(true);
            Object val = Modifier.isStatic(f.getModifiers()) ? f.get(null) : f.get(writer);
            if (val instanceof String) {
                return (String) val;
            }
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // field not present or cannot be accessed – fall back
        }
        // Default used by the library when the field cannot be read
        return "  ";
    }
}
