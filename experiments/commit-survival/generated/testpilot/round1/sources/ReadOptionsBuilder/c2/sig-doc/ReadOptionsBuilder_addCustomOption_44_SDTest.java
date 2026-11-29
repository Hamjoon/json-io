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
        // Arrange – create a builder and define a custom option
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String customKey = "myCustomOption";
        Integer customValue = 12345;

        // Act – add the custom option and build the ReadOptions instance
        builder.addCustomOption(customKey, customValue);
        ReadOptions readOptions = builder.build();

        // Assert – the ReadOptions instance is not null
        assertNotNull("ReadOptions should be built", readOptions);

        // The custom option map should contain exactly one entry
        assertThat("Custom options map size", readOptions.getCustomOptions().size(), Matchers.is(1));

        // The stored value for the key must be the same object we supplied
        assertEquals("Custom option value must match the one added",
                     customValue, readOptions.getCustomOption(customKey));
    }
}
