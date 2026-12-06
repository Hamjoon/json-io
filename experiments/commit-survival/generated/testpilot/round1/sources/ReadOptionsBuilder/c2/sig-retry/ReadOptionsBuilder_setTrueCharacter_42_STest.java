package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_STest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character to a non‑default value and capture the returned builder
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');

        // Assert: the builder is returned (fluent API)
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use the public accessor to verify the true character was correctly set
        char trueChar = options.getTrueChar();

        // Verify that the true character was correctly set
        assertEquals("The true character should be set to the value supplied", 'Y', trueChar);
    }
}
