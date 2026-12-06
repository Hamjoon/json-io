package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_STest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as a "not‑custom" reader
        builder.addNotCustomReaderClass(String.class);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must contain the class we added
        assertNotNull("ReadOptions should not be null", options);
        // The method name in the current library version is getNotCustomReaderClassSet()
        assertNotNull("Not‑custom reader class set should not be null",
                options.getNotCustomReaderClassSet());
        assertTrue("String.class should be present in the not‑custom reader class set",
                options.getNotCustomReaderClassSet().contains(String.class));
    }
}
