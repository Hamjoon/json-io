package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_24_SDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Turn pretty‑print on and verify the internal flag
        builder.prettyPrint(true);
        Field prettyField = WriteOptionsBuilder.class.getDeclaredField("prettyPrint");
        prettyField.setAccessible(true);
        assertTrue("prettyPrint should be true after calling prettyPrint(true)", prettyField.getBoolean(builder));

        // Turn pretty‑print off and verify the internal flag again
        builder.prettyPrint(false);
        assertFalse("prettyPrint should be false after calling prettyPrint(false)", prettyField.getBoolean(builder));
    }
}
