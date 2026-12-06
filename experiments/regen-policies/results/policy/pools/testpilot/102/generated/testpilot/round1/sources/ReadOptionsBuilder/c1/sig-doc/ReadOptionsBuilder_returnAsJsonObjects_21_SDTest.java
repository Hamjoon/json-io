package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJsonObjects flag
        builder.returnAsJsonObjects();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the flag should be true
        assertTrue("The returnAsJsonObjects flag must be true after invoking returnAsJsonObjects()", 
                   options.isReturnAsJsonObjects());
    }
}
