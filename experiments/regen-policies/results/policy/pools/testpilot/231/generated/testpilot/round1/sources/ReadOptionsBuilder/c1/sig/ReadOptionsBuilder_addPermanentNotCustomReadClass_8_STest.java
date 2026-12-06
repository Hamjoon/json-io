package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_STest {

    // A simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomReadClass() {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add the Dummy class as a permanent not‑custom‑read class and build the options
        builder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions options = builder.build();

        // Assert: the options must contain the Dummy class in its permanent‑not‑custom‑read set
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("Permanent not‑custom‑read class set should be initialized", 
                      options.getPermanentNotCustomReadClasses());
        assertTrue("Dummy class should be registered as permanent not‑custom‑read",
                   options.getPermanentNotCustomReadClasses().contains(Dummy.class));
    }
}
