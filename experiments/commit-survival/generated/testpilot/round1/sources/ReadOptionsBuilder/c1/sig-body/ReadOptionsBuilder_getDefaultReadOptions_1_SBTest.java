package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options twice
        ReadOptions first = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions second = ReadOptionsBuilder.getDefaultReadOptions();

        // The default options object must never be null
        assertNotNull("Default ReadOptions should not be null", first);

        // The builder is expected to return the same singleton instance each time
        assertSame("Subsequent calls to getDefaultReadOptions() should return the same instance",
                first, second);

        // Verify a few known default properties (they are expected to be the library defaults)
        // These checks are defensive – they will fail if the library changes its defaults.
        assertNull("Default arrayFactory should be null", first.getArrayFactory());
        assertNull("Default enumClassFactory should be null", first.getEnumClassFactory());
        assertNull("Default throwableFactory should be null", first.getThrowableFactory());
        assertNull("Default fieldFilter should be null", first.getFieldFilter());
        assertNull("Default injectorFactory should be null", first.getInjectorFactory());
    }
}
