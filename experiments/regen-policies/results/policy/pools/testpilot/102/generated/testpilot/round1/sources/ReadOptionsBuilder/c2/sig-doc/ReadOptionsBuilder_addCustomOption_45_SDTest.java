package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addCustomOption_45_SDTest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a builder and define a custom option
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String key = "myCustomKey";
        Integer value = 42;

        // Act: add the custom option and build the ReadOptions instance
        builder.addCustomOption(key, value);
        ReadOptions options = builder.build();

        // Assert: the custom option is present and correctly stored
        assertNotNull("ReadOptions should not be null", options);
        assertThat("Custom option value should match the one added",
                options.getCustomOption(key), equalTo(value));

        // Also verify that a non‑existent key returns null
        assertNull("Non‑existent custom option should return null",
                options.getCustomOption("unknownKey"));
    }
}
