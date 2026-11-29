package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // ---------- case 1 : prettyPrint == true ----------
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1);

        // force pretty printing on
        setPrivateField(writer1, "prettyPrint", true);
        // set an arbitrary tab count
        setPrivateField(writer1, "tabCount", 3);
        // obtain the indentation string used by JsonWriter (normally two spaces)
        String tab = (String) getPrivateField(writer1, "tab");

        // invoke the method under test
        writer1.tabOut();

        // build the expected output: newline + tab repeated tabCount times
        StringBuilder expected1 = new StringBuilder("\n");
        for (int i = 0; i < 3; i++) {
            expected1.append(tab);
        }
        assertEquals("When prettyPrint is true, tabOut should emit a newline followed by the correct indentation",
                expected1.toString(), sw1.toString());

        // ---------- case 2 : prettyPrint == false ----------
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2);

        // ensure pretty printing is disabled
        setPrivateField(writer2, "prettyPrint", false);
        // set a non‑zero tab count to prove that it is ignored
        setPrivateField(writer2, "tabCount", 5);

        writer2.tabOut();

        // with prettyPrint disabled, nothing should be written
        assertEquals("When prettyPrint is false, tabOut should produce no output",
                "", sw2.toString());
    }

    // -----------------------------------------------------------------
    // Helper methods to manipulate private fields via reflection
    // -----------------------------------------------------------------
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
