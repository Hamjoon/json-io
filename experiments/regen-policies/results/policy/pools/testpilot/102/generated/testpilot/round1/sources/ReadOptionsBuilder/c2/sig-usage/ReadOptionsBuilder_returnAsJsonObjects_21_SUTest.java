package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true
        assertTrue("The returnAsJsonObjects flag should be true after invoking the builder method",
                options.isReturnAsJsonObjects());

        // Verify that the default (when not set) would be false – this also guards against
        // accidental side‑effects from other builder methods.
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("The returnAsJsonObjects flag should be false by default",
                defaultOptions.isReturnAsJsonObjects());
    }
}
