package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the allowNanAndInfinity flag and build the options object
        Object readOptions = builder.allowNanAndInfinity(true).build();

        // Assert: the internal flag should be true
        Field flagField = readOptions.getClass().getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(readOptions);
        assertTrue("allowNanAndInfinity should be true after calling allowNanAndInfinity(true)", flagValue);
    }
}
