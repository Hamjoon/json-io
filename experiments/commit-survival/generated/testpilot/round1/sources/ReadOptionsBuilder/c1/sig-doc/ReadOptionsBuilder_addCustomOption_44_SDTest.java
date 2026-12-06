package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomOption(String, Object)}.
 */
public class ReadOptionsBuilder_addCustomOption_44_SDTest {

    @Test
    public void testAddCustomOption() {
        // Arrange – create a builder and define two custom options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String key1 = "customInt";
        Integer value1 = 42;
        String key2 = "customString";
        String value2 = "hello";

        // Act – add the custom options (chaining) and build the ReadOptions instance
        ReadOptions options = builder
                .addCustomOption(key1, value1)
                .addCustomOption(key2, value2)
                .build();

        // Assert – the options object is not null
        assertNotNull("ReadOptions should not be null after build()", options);

        // The individual custom options are retrievable via the public accessor
        assertEquals("Custom option value for key1 is incorrect", value1, options.getCustomOption(key1));
        assertEquals("Custom option value for key2 is incorrect", value2, options.getCustomOption(key2));

        // The internal map of custom options contains exactly the keys we added
        assertThat("Custom options map should contain both keys",
                options.getCustomOptions().keySet(),
                Matchers.containsInAnyOrder(key1, key2));
    }
}
