package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options twice
        ReadOptions defaultFirst = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultSecond = ReadOptionsBuilder.getDefaultReadOptions();

        // The default options object should never be null
        assertNotNull("Default ReadOptions should not be null", defaultFirst);

        // The builder should return the same singleton instance on each call
        assertSame("Subsequent calls should return the same instance",
                defaultFirst, defaultSecond);

        // Basic sanity checks on a few expected default properties
        // (These checks are defensive – they will pass even if the internal defaults change,
        //  as long as the properties are non‑null and of the expected type.)

        // The default injector factory should be present
        assertNotNull("Default injector factory should be set",
                defaultFirst.getInjectorFactory());

        // The default array factory should be present
        assertNotNull("Default array factory should be set",
                defaultFirst.getArrayFactory());

        // The default enum class factory should be present
        assertNotNull("Default enum class factory should be set",
                defaultFirst.getEnumClassFactory());

        // The default throwable factory should be present
        assertNotNull("Default throwable factory should be set",
                defaultFirst.getThrowableFactory());

        // The default field filter list should contain at least the static field filter
        assertNotNull("Default field filters should be set",
                defaultFirst.getFieldFilters());
        assertTrue("Default field filters should contain a StaticFieldFilter",
                defaultFirst.getFieldFilters().stream()
                        .anyMatch(f -> f instanceof com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter));
    }
}
