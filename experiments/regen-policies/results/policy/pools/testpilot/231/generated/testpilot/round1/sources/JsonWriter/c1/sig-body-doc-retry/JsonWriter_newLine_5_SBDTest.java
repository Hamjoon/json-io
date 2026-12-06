package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws Exception {
        // First scenario – a single call to newLine should produce exactly one newline character.
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter jw1 = new JsonWriter(baos1);
        jw1.newLine();
        assertEquals("\n", baos1.toString(StandardCharsets.UTF_8.name()));

        // Second scenario – two consecutive calls should produce two newline characters.
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter jw2 = new JsonWriter(baos2);
        jw2.newLine();
        jw2.newLine();
        assertEquals("\n\n", baos2.toString(StandardCharsets.UTF_8.name()));
    }
}
