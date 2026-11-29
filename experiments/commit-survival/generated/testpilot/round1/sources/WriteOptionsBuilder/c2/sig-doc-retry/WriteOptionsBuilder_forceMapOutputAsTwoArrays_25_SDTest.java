package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that the {@code forceMapOutputAsTwoArrays} flag is correctly stored in the
 * {@link WriteOptions} instance created by {@link WriteOptionsBuilder}.
 *
 * The original test used a non‑existent static {@code builder()} method.  In the
 * current version of the library a {@code WriteOptionsBuilder} is obtained via its
 * public constructor, so the test has been updated accordingly.
 */
public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // ----- test with true -------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();

        // Use reflection to read the private flag
        Field flagFieldTrue = optionsTrue.getClass()
                                         .getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldTrue.setAccessible(true);
        boolean flagValueTrue = (boolean) flagFieldTrue.get(optionsTrue);

        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", flagValueTrue);

        // ----- test with false ------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field flagFieldFalse = optionsFalse.getClass()
                                           .getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldFalse.setAccessible(true);
        boolean flagValueFalse = (boolean) flagFieldFalse.get(optionsFalse);

        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", flagValueFalse);
    }
}
