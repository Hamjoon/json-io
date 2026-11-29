package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code skipNullFields(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the flag is correctly transferred to the resulting
 * {@code WriteOptions} instance for both {@code true} and {@code false} values.
 */
public class WriteOptionsBuilder_skipNullFields_25_SBDTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // ----- case 1: skipNullFields set to true -----
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.newBuilder();
        builderTrue.skipNullFields(true);
        Object optionsTrue = builderTrue.build();               // returns a WriteOptions instance

        Field fieldTrue = optionsTrue.getClass().getDeclaredField("skipNullFields");
        fieldTrue.setAccessible(true);
        assertTrue("skipNullFields should be true when set to true",
                (boolean) fieldTrue.get(optionsTrue));

        // ----- case 2: skipNullFields set to false -----
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.newBuilder();
        builderFalse.skipNullFields(false);
        Object optionsFalse = builderFalse.build();

        Field fieldFalse = optionsFalse.getClass().getDeclaredField("skipNullFields");
        fieldFalse.setAccessible(true);
        assertFalse("skipNullFields should be false when set to false",
                (boolean) fieldFalse.get(optionsFalse));
    }
}
