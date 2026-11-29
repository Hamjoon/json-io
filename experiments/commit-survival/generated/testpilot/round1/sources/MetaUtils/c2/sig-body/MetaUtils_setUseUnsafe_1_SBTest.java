package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link MetaUtils#setUseUnsafe(boolean)}.
 * <p>
 * The test verifies that the internal static flag {@code useUnsafe} is updated
 * correctly when the method is called with {@code true} and {@code false}.
 * It uses reflection to read the private static field.
 * </p>
 */
public class MetaUtils_setUseUnsafe_1_SBTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Obtain the private static field that stores the flag.
        Field useUnsafeField = MetaUtils.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);

        // Ensure a known starting state.
        MetaUtils.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after initial setUseUnsafe(false)",
                (boolean) useUnsafeField.get(null));

        // Set to true and verify.
        MetaUtils.setUseUnsafe(true);
        assertTrue("useUnsafe should be true after setUseUnsafe(true)",
                (boolean) useUnsafeField.get(null));

        // Set back to false and verify again.
        MetaUtils.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after setUseUnsafe(false)",
                (boolean) useUnsafeField.get(null));
    }
}
