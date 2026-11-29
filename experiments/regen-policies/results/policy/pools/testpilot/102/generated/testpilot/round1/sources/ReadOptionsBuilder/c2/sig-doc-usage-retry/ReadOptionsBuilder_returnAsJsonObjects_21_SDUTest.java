package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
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
        assertTrue("returnAsJsonObjects should be true after calling returnAsJsonObjects()", 
                options.isReturnAsJsonObjects());

        // Verify that a newly built ReadOptions without the flag leaves it false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("returnAsJsonObjects should be false by default", 
                defaultOptions.isReturnAsJsonObjects());
    }
}
