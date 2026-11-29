package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true
        assertTrue("The returnAsJsonObjects flag should be true after calling returnAsJsonObjects()", 
                options.isReturnJsonObjects());

        // Verify that the default (when the flag is not set) is false
        ReadOptions defaultOptions = new ReadOptionsBuilder()
                .build();
        assertFalse("The returnAsJsonObjects flag should be false by default", 
                defaultOptions.isReturnJsonObjects());
    }
}
