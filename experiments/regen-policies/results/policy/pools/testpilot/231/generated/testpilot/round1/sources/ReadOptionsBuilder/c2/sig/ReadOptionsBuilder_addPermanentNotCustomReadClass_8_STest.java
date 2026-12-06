package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_STest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomReadClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add Dummy to the permanent‑not‑custom‑read list and build the options
        builder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions options = builder.build();

        // Assert – the class must appear in the permanent‑not‑custom‑read set
        assertNotNull("ReadOptions should not be null", options);
        assertTrue("Dummy class should be registered as permanent not‑custom read",
                options.getPermanentNotCustomReadClasses().contains(Dummy.class));

        // It must NOT be present in the permanent‑custom‑read set
        assertFalse("Dummy class must not be in permanent custom read set",
                options.getPermanentCustomReadClasses().contains(Dummy.class));

        // Adding the same class again must not create duplicates (size stays the same)
        int sizeBefore = options.getPermanentNotCustomReadClasses().size();
        builder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions optionsAfter = builder.build();
        int sizeAfter = optionsAfter.getPermanentNotCustomReadClasses().size();
        assertEquals("Adding the same class twice should not increase the set size",
                sizeBefore, sizeAfter);
    }
}
