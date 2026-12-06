package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable the return‑as‑java‑objects mode and build the options
        builder.returnAsJavaObjects();
        ReadOptions options = builder.build();

        // Assert – the flag that controls this behaviour must be true
        // and the mutually exclusive flags must be false (defensive check)
        assertTrue("returnAsJavaObjects flag should be true", options.isReturnAsJavaObjects());

        // The other return‑mode flags are mutually exclusive; they should be false
        assertFalse("returnAsMaps flag should be false when returnAsJavaObjects is true",
                options.isReturnAsMaps());
        assertFalse("returnAsJsonObjects flag should be false when returnAsJavaObjects is true",
                options.isReturnAsJsonObjects());
    }
}
