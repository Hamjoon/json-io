package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_STest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddNotCustomWrittenClass() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify fluent API – the method should return the same builder instance
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Dummy.class);
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Build the options and verify that the class was recorded
        WriteOptions options = builder.build();
        assertTrue("Options should recognise Dummy as a not‑custom‑written class",
                options.isNotCustomWrittenClass(Dummy.class));

        // Add a second class and verify that both are present
        builder.addNotCustomWrittenClass(String.class);
        WriteOptions optionsAfterSecondAdd = builder.build();

        assertTrue("String should be recognised as not‑custom‑written",
                optionsAfterSecondAdd.isNotCustomWrittenClass(String.class));
        assertTrue("Dummy should still be recognised as not‑custom‑written",
                optionsAfterSecondAdd.isNotCustomWrittenClass(Dummy.class));
    }
}
