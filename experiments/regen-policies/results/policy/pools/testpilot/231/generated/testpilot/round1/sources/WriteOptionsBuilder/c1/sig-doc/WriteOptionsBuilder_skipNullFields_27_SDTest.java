package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the {@code skipNullFields(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the flag set on the builder is correctly reflected in the
 * resulting {@link WriteOptions} instance for both {@code true} and {@code false}
 * values.
 */
public class WriteOptionsBuilder_skipNullFields_27_SDTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // ----- case: skipNullFields set to true -----
        WriteOptions optionsTrue = WriteOptionsBuilder.builder()
                .skipNullFields(true)
                .build();

        // Use reflection to avoid compile‑time coupling to the exact getter name.
        Method getterTrue = optionsTrue.getClass().getMethod("isSkipNullFields");
        Boolean resultTrue = (Boolean) getterTrue.invoke(optionsTrue);
        assertTrue("skipNullFields should be true when set to true", resultTrue);

        // ----- case: skipNullFields set to false -----
        WriteOptions optionsFalse = WriteOptionsBuilder.builder()
                .skipNullFields(false)
                .build();

        Method getterFalse = optionsFalse.getClass().getMethod("isSkipNullFields");
        Boolean resultFalse = (Boolean) getterFalse.invoke(optionsFalse);
        assertFalse("skipNullFields should be false when set to false", resultFalse);
    }
}
