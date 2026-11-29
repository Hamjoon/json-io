package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_21_SUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // true case
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        // false case
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        // The WriteOptions class does not expose a public getter for the prettyPrint flag,
        // so we use reflection to read the private field.
        Field prettyPrintField = WriteOptions.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);

        boolean prettyTrue = (boolean) prettyPrintField.get(optsTrue);
        boolean prettyFalse = (boolean) prettyPrintField.get(optsFalse);

        assertTrue("prettyPrint should be true when set to true", prettyTrue);
        assertFalse("prettyPrint should be false when set to false", prettyFalse);
    }
}
