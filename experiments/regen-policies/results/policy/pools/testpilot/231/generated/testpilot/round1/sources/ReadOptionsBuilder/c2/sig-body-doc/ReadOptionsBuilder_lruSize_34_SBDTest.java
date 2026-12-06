package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        int expectedSize = 73;

        // Act
        ReadOptionsBuilder returned = builder.lruSize(expectedSize);

        // Assert that the builder returns itself for chaining
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to read the 'lruSize' field from the options object
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);

        // Verify that the lruSize was correctly set
        assertEquals("lruSize should be set to the value passed to the builder", expectedSize, actualSize);
    }
}
