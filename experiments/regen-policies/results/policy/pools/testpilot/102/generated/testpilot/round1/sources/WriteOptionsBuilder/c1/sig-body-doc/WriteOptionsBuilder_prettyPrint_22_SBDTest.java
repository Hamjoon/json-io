package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_22_SBDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Create a new builder and enable pretty‑print
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.prettyPrint(true);

        // The method should return the same builder instance (fluent API)
        assertSame("prettyPrint should return the same builder for chaining", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Verify that the 'prettyPrint' flag inside the options object is true
        Field prettyPrintField = options.getClass().getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        boolean prettyEnabled = (boolean) prettyPrintField.get(options);
        assertTrue("prettyPrint flag should be true after calling prettyPrint(true)", prettyEnabled);

        // Now turn pretty‑print off and verify the flag changes to false
        builder.prettyPrint(false);
        boolean prettyDisabled = (boolean) prettyPrintField.get(options);
        assertFalse("prettyPrint flag should be false after calling prettyPrint(false)", prettyDisabled);
    }
}
