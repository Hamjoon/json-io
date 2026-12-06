package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonWriter#tabOut()} method.
 * The method delegates to {@code tab(out, -1)} which should emit a line‑break
 * followed by the appropriate indentation for the new depth.
 */
public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: depth = 1  →  tabOut should emit only a newline
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);

        writer1.tabIn();   // depth becomes 1
        writer1.tabOut();  // depth becomes 0, should write "\n"

        assertEquals("\n", baos1.toString(StandardCharsets.UTF_8.name()));

        // -----------------------------------------------------------------
        // Scenario 2: depth = 2  →  tabOut should emit a newline + one tab
        // (JsonWriter uses four spaces as a tab)
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);

        writer2.tabIn();   // depth = 1
        writer2.tabIn();   // depth = 2
        writer2.tabOut();  // depth = 1, should write "\n    "

        String expected = "\n    ";   // newline + one tab (four spaces)
        assertEquals(expected, baos2.toString(StandardCharsets.UTF_8.name()));
    }
}
