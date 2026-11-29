package com.cedarsoftware.io;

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

        // The WriteOptions class does not expose a public getter for the prettyPrint flag.
        // Find the private boolean field that holds the pretty‑print setting via reflection.
        Field prettyPrintField = findPrettyPrintField();
        prettyPrintField.setAccessible(true);

        boolean prettyTrue = (boolean) prettyPrintField.get(optsTrue);
        boolean prettyFalse = (boolean) prettyPrintField.get(optsFalse);

        assertTrue("prettyPrint should be true when set to true", prettyTrue);
        assertFalse("prettyPrint should be false when set to false", prettyFalse);
    }

    /**
     * Locate the boolean field inside {@link WriteOptions} that stores the pretty‑print flag.
     * The field name may change between library versions, so we look for a boolean field
     * whose name contains the word "pretty" (case‑insensitive).
     *
     * @return the reflective {@link Field} representing the pretty‑print flag
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field findPrettyPrintField() throws NoSuchFieldException {
        for (Field f : WriteOptions.class.getDeclaredFields()) {
            if (f.getType() == boolean.class &&
                f.getName().toLowerCase().contains("pretty")) {
                return f;
            }
        }
        // If we get here the expected field does not exist – fail fast.
        throw new NoSuchFieldException("Unable to locate prettyPrint field in WriteOptions");
    }
}
