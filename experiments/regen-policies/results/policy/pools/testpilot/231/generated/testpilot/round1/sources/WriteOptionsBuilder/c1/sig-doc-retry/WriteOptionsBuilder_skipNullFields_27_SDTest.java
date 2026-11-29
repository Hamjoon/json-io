package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the {@code skipNullFields(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the flag set on the builder is correctly reflected in the
 * resulting {@link WriteOptions} instance for both {@code true} and {@code false}
 * values.
 *
 * The original test used a non‑existent static {@code builder()} method.  In the
 * current version of the library a {@link WriteOptionsBuilder} is instantiated
 * directly via its public constructor.  The test has been updated accordingly
 * and now also tolerates either {@code isSkipNullFields()} or {@code getSkipNullFields()}
 * as the accessor name.
 */
public class WriteOptionsBuilder_skipNullFields_27_SDTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // ----- case: skipNullFields set to true -----
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .skipNullFields(true)
                .build();

        // Use reflection to avoid compile‑time coupling to the exact getter name.
        Method getterTrue = getSkipNullFieldsGetter(optionsTrue);
        Boolean resultTrue = (Boolean) getterTrue.invoke(optionsTrue);
        assertTrue("skipNullFields should be true when set to true", resultTrue);

        // ----- case: skipNullFields set to false -----
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .skipNullFields(false)
                .build();

        Method getterFalse = getSkipNullFieldsGetter(optionsFalse);
        Boolean resultFalse = (Boolean) getterFalse.invoke(optionsFalse);
        assertFalse("skipNullFields should be false when set to false", resultFalse);
    }

    /**
     * Returns the {@code Method} that provides the value of the {@code skipNullFields}
     * flag.  The library has used both {@code isSkipNullFields()} and
     * {@code getSkipNullFields()} in different releases, so this helper tries both.
     */
    private static Method getSkipNullFieldsGetter(Object options) throws NoSuchMethodException {
        try {
            return options.getClass().getMethod("isSkipNullFields");
        } catch (NoSuchMethodException e) {
            // Fall back to the alternative naming convention.
            return options.getClass().getMethod("getSkipNullFields");
        }
    }
}
