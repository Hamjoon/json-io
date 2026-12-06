package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_44_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a builder and define a custom key/value pair
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String customKey = "myCustomOption";
        Integer customValue = 42;

        // Act: add the custom option and build the ReadOptions instance
        builder.addCustomOption(customKey, customValue);
        ReadOptions readOptions = builder.build();

        // Assert: the custom option is present and correctly stored
        assertNotNull("ReadOptions should not be null", readOptions);
        Object retrieved = readOptions.getCustomOption(customKey);
        assertNotNull("Custom option should be retrievable", retrieved);
        assertEquals("Custom option value should match the one added", customValue, retrieved);
    }
}
