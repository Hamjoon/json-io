package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws Exception {
        // First scenario – a single call to newLine should produce exactly one newline character.
        StringWriter sw1 = new StringWriter();
        JsonWriter jw1 = new JsonWriter(sw1);
        jw1.newLine();
        assertEquals("\n", sw1.toString());

        // Second scenario – two consecutive calls should produce two newline characters.
        StringWriter sw2 = new StringWriter();
        JsonWriter jw2 = new JsonWriter(sw2);
        jw2.newLine();
        jw2.newLine();
        assertEquals("\n\n", sw2.toString());
    }
}
