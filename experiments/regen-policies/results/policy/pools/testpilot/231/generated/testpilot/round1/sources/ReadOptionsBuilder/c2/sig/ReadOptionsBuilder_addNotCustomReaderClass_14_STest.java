package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_STest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as a non‑custom reader
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);

        // Assert: the builder returns itself for fluent chaining
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the internal set contains the added class
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertTrue("The not‑custom reader class set should contain String.class",
                options.getNotCustomReaderClasses().contains(String.class));
    }
}
