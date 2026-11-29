package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#lruSize(int)}.
 */
public class ReadOptionsBuilder_lruSize_34_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        int expectedLruSize = 256;

        // Act
        ReadOptionsBuilder returned = builder.lruSize(expectedLruSize);

        // Assert that the fluent API returns the same builder instance
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Use reflection to read the 'lruSize' field from the options object
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(options);

        // Verify that the lruSize was correctly set
        assertEquals("The lruSize should be set to the value passed to the builder", expectedLruSize, actualLruSize);
    }
}
