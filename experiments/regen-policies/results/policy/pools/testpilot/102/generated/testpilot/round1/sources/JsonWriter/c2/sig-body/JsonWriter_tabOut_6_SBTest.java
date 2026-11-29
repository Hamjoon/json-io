package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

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
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1);

        writer1.tabIn();   // depth becomes 1
        writer1.tabOut();  // depth becomes 0, should write "\n"

        assertEquals("\n", sw1.toString());

        // -----------------------------------------------------------------
        // Scenario 2: depth = 2  →  tabOut should emit a newline + one tab
        // (JsonWriter uses four spaces as a tab)
        // -----------------------------------------------------------------
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2);

        writer2.tabIn();   // depth = 1
        writer2.tabIn();   // depth = 2
        writer2.tabOut();  // depth = 1, should write "\n    "

        String expected = "\n    ";   // newline + one tab (four spaces)
        assertEquals(expected, sw2.toString());
    }
}
