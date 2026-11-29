package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_42_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character to a non‑default value and capture the returned builder
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');

        // Assert: the builder is returned (fluent API)
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to read the private 'trueChar' field (no public getter is guaranteed)
        Field trueCharField = options.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character trueChar = (Character) trueCharField.get(options);

        // Verify that the true character was correctly set
        assertEquals("The true character should be set to the value supplied", Character.valueOf('Y'), trueChar);
    }
}
