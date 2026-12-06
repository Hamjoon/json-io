package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_SDTest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a builder and define a custom option
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String key = "customKey";
        String expectedValue = "customValue";

        // Act: add the custom option and build the ReadOptions instance
        builder.addCustomOption(key, expectedValue);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the custom option with the correct value
        assertNotNull("ReadOptions should not be null after build()", options);
        Object actualValue = options.getCustomOption(key);
        assertEquals("Custom option value should match the one added via the builder",
                     expectedValue, actualValue);
    }
}
