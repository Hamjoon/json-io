package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SDTest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add several classes to the not‑custom‑reader list
        builder.addNotCustomReaderClass(String.class)
               .addNotCustomReaderClass(Integer.class)
               .addNotCustomReaderClass(java.util.Date.class);

        // Build the immutable options object
        ReadOptions options = builder.build();

        // Assert: the internal collection contains exactly the classes we added
        assertNotNull("ReadOptions should not be null", options);
        assertTrue("String.class should be registered as not‑custom reader",
                options.getNotCustomReaderClasses().contains(String.class));
        assertTrue("Integer.class should be registered as not‑custom reader",
                options.getNotCustomReaderClasses().contains(Integer.class));
        assertTrue("Date.class should be registered as not‑custom reader",
                options.getNotCustomReaderClasses().contains(java.util.Date.class));

        // Also verify that no unexpected classes are present
        assertEquals("Only three classes should be registered",
                3, options.getNotCustomReaderClasses().size());
    }
}
