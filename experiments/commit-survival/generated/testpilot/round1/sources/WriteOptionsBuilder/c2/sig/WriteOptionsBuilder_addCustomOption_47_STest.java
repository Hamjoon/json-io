package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – add a custom option and capture the returned builder (should be the same instance)
        WriteOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");

        // Assert – the builder should be returned for fluent chaining
        assertSame("addCustomOption should return the same builder instance", builder, returned);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the custom option is present and correctly stored
        assertNotNull("WriteOptions should not be null after build()", options);
        assertEquals("Custom option value should match the one supplied",
                     "myValue", options.getCustomOption("myKey"));

        // Verify that a non‑existent key yields null (ensuring the map behaves as expected)
        assertNull("Unknown custom option keys should return null", options.getCustomOption("unknown"));
    }
}
