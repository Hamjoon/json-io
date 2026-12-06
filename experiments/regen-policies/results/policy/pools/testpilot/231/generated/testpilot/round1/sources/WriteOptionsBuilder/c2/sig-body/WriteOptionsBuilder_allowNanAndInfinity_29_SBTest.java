package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SBTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Arrange: create a builder and enable the nan/infinity option
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.allowNanAndInfinity(true);

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the internal flag must be true
        Field flagField = WriteOptions.class.getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(options);
        assertTrue("allowNanAndInfinity should be true after calling allowNanAndInfinity(true)", flagValue);
    }
}
