package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_35_STest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Default (no call) – should be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse(getAllowNanAndInfinityFlag(defaultOptions));

        // Explicitly enable – should be true
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue(getAllowNanAndInfinityFlag(enabledOptions));

        // Explicitly disable – should be false
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse(getAllowNanAndInfinityFlag(disabledOptions));
    }

    /**
     * Uses reflection to read the private {@code allowNanAndInfinity} flag from a {@link ReadOptions}
     * instance. This avoids a direct dependency on a getter that may not exist in all library versions.
     */
    private static boolean getAllowNanAndInfinityFlag(ReadOptions options) throws Exception {
        Field f = ReadOptions.class.getDeclaredField("allowNanAndInfinity");
        f.setAccessible(true);
        return (boolean) f.get(options);
    }
}
