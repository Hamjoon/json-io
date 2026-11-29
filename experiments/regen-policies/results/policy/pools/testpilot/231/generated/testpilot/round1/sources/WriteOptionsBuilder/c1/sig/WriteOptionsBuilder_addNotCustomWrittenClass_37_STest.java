package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_37_STest {

    @Test
    public void testAddNotCustomWrittenClass() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class that should be treated as “not custom written”
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert – the builder should be returned (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance",
                builder, returned);

        // Build the options and verify the class is present in the not‑custom‑written set
        WriteOptions options = builder.build();

        assertNotNull("WriteOptions should not be null", options);
        assertTrue("The not‑custom‑written class set must contain String.class",
                options.getNotCustomWrittenClasses().contains(String.class));
    }
}
