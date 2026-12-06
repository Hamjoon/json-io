package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_23_STest {

    @Test
    public void testLruSize() {
        // Create a builder and set the LRU size
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.lruSize(77);

        // Verify that the method returns the same builder instance (fluent API)
        assertSame("lruSize should return the same builder instance for chaining", builder, returned);

        // Build the WriteOptions object
        WriteOptions options = builder.build();

        // The WriteOptions class does not expose a public getter for lruSize,
        // so we obtain the value via reflection.
        try {
            java.lang.reflect.Field lruField = options.getClass().getDeclaredField("lruSize");
            lruField.setAccessible(true);
            int actualSize = (int) lruField.get(options);
            assertEquals("The LRU size set via the builder should be reflected in the built options", 77, actualSize);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access lruSize field on WriteOptions: " + e);
        }
    }
}
