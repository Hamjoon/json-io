package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link MetaUtils#setUseUnsafe(boolean)}.
 */
public class MetaUtils_setUseUnsafe_1_STest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static field that stores the unsafe flag.
        Field unsafeField = MetaUtils.class.getDeclaredField("useUnsafe");
        unsafeField.setAccessible(true);

        // Ensure the default state is false (or whatever the library defines).
        // Reset to false before starting the test to avoid interference from other tests.
        unsafeField.setBoolean(null, false);
        assertFalse("Initial unsafe flag should be false", unsafeField.getBoolean(null));

        // Set to true and verify.
        MetaUtils.setUseUnsafe(true);
        assertTrue("Unsafe flag should be true after setUseUnsafe(true)", unsafeField.getBoolean(null));

        // Set back to false and verify.
        MetaUtils.setUseUnsafe(false);
        assertFalse("Unsafe flag should be false after setUseUnsafe(false)", unsafeField.getBoolean(null));
    }
}
