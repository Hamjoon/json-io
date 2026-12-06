package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_44_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String key = "customKey";
        String firstValue = "firstValue";

        // Act
        ReadOptionsBuilder returned = builder.addCustomOption(key, firstValue);

        // Assert fluent API
        assertSame("addCustomOption should return the same builder instance", builder, returned);

        // Build and verify the custom option is stored
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("Custom option value should match the one added",
                firstValue, options.getCustomOption(key));

        // Add a second value for the same key to ensure it overwrites
        String secondValue = "secondValue";
        builder.addCustomOption(key, secondValue);
        ReadOptions optionsAfterOverwrite = builder.build();
        assertEquals("Custom option should be overwritten with the new value",
                secondValue, optionsAfterOverwrite.getCustomOption(key));
    }
}
