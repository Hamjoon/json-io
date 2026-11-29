package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#lruSize(int)}.
 *
 * The builder stores the supplied value in its internal {@code options} object.
 * This test accesses that internal state via reflection to verify that the
 * method correctly records the value.
 */
public class ReadOptionsBuilder_lruSize_34_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange
        final int expectedLruSize = 57;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        builder.lruSize(expectedLruSize);

        // The builder keeps a private field named "options" that holds a ReadOptions instance.
        // Use reflection to obtain that field and then read its "lruSize" field.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObject = optionsField.get(builder);

        // The ReadOptions class has a field called "lruSize". Access it reflectively.
        Field lruSizeField = optionsObject.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(optionsObject);

        // Assert
        assertEquals("The lruSize set via the builder should be stored in the options object",
                     expectedLruSize, actualLruSize);
    }
}
