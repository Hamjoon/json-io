package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_22_SDUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // ---- prettyPrint set to true ----
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        // Try to use the public accessor if it exists
        Boolean prettyTrue;
        try {
            // Json-io's WriteOptions has a public isPrettyPrint() method
            prettyTrue = (Boolean) optionsTrue.getClass()
                    .getMethod("isPrettyPrint")
                    .invoke(optionsTrue);
        } catch (NoSuchMethodException e) {
            // Fall back to reflection on the private field
            Field f = optionsTrue.getClass().getDeclaredField("prettyPrint");
            f.setAccessible(true);
            prettyTrue = (Boolean) f.get(optionsTrue);
        }
        assertTrue("prettyPrint should be true when set to true", prettyTrue);

        // ---- prettyPrint set to false ----
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        Boolean prettyFalse;
        try {
            prettyFalse = (Boolean) optionsFalse.getClass()
                    .getMethod("isPrettyPrint")
                    .invoke(optionsFalse);
        } catch (NoSuchMethodException e) {
            Field f = optionsFalse.getClass().getDeclaredField("prettyPrint");
            f.setAccessible(true);
            prettyFalse = (Boolean) f.get(optionsFalse);
        }
        assertFalse("prettyPrint should be false when set to false", prettyFalse);
    }
}
