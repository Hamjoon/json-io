package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_STest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build options with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true
        // The getter in ReadOptions is named `returnAsJsonObjects()` (boolean)
        assertTrue("returnAsJsonObjects should be true after invoking the method",
                options.returnAsJsonObjects());

        // Also verify that a newly built options without the call defaults to false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("returnAsJsonObjects should be false by default",
                defaultOptions.returnAsJsonObjects());
    }
}
