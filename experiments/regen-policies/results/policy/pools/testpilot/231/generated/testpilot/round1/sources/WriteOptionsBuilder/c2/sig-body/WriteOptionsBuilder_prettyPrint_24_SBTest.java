package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_24_SBTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Create a new builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify fluent return (the same instance is returned)
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame("prettyPrint should return the same builder instance", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a boolean field named 'prettyPrint'
        Field prettyPrintField = options.getClass().getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);

        // After setting true, the internal flag must be true
        assertTrue("prettyPrint flag should be true after calling prettyPrint(true)",
                (Boolean) prettyPrintField.get(options));

        // Now set it to false and verify the change
        builder.prettyPrint(false);
        assertFalse("prettyPrint flag should be false after calling prettyPrint(false)",
                (Boolean) prettyPrintField.get(options));
    }
}
