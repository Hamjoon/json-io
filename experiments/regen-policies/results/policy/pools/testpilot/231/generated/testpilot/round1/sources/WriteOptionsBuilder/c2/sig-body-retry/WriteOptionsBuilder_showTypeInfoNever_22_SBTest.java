package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoNever()} correctly configures the
 * {@link WriteOptions} instance to never include type information.
 */
public class WriteOptionsBuilder_showTypeInfoNever_22_SBTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type info
        builder.showTypeInfoNever();

        // Build the options object
        WriteOptions options = builder.build();

        // Assert: the showTypeInfo field should be set to NEVER
        assertThat(
                "showTypeInfo should be NEVER after calling showTypeInfoNever()",
                options.getShowTypeInfo(),
                Matchers.is(WriteOptions.ShowType.NEVER)
        );
    }
}
