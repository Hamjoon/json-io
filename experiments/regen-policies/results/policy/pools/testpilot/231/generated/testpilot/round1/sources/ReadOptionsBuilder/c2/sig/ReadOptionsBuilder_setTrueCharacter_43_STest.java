package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Create a builder and set a custom true character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character customTrueChar = 'Y';

        // Verify fluent API returns the same builder instance
        assertSame("setTrueCharacter should return the same builder for chaining",
                builder, builder.setTrueCharacter(customTrueChar));

        // Build the options and verify the true character was stored correctly
        ReadOptions options = builder.build();
        Field trueCharField = options.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        assertEquals("The true character should be the one that was set",
                customTrueChar, trueCharField.get(options));

        // Now set the true character to null and verify the field becomes null
        builder.setTrueCharacter(null);
        ReadOptions optionsWithNull = builder.build();
        Field trueCharFieldNull = optionsWithNull.getClass().getDeclaredField("trueChar");
        trueCharFieldNull.setAccessible(true);
        assertNull("Setting the true character to null should result in a null field",
                trueCharFieldNull.get(optionsWithNull));
    }
}
