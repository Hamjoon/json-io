package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_STest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Build a ReadOptions instance with the floatPointDouble flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointDouble()
                .build();   // <-- corrected method name

        // Verify that the internal flag "floatPointDouble" is true
        Field doubleFlag = ReadOptions.class.getDeclaredField("floatPointDouble");
        doubleFlag.setAccessible(true);
        assertTrue("floatPointDouble flag should be true", (Boolean) doubleFlag.get(options));

        // Verify that the complementary flag "floatPointFloat" (if present) is false
        // This ensures the builder does not leave both flags enabled.
        try {
            Field floatFlag = ReadOptions.class.getDeclaredField("floatPointFloat");
            floatFlag.setAccessible(true);
            assertFalse("floatPointFloat flag should be false when floatPointDouble is set",
                    (Boolean) floatFlag.get(options));
        } catch (NoSuchFieldException ignored) {
            // The ReadOptions class may not have a floatPointFloat field; in that case the test
            // only needs to confirm that floatPointDouble is correctly set.
        }
    }
}
