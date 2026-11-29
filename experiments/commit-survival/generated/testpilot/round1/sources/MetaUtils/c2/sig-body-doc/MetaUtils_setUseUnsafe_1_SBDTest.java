package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link MetaUtils#setUseUnsafe(boolean)}.
 */
public class MetaUtils_setUseUnsafe_1_SBDTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static fields that control the unsafe behaviour.
        Field useUnsafeField = MetaUtils.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        Field unsafeField = MetaUtils.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Ensure that disabling unsafe results in a false flag.
        // -----------------------------------------------------------------
        MetaUtils.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after disabling", (Boolean) useUnsafeField.get(null));

        // -----------------------------------------------------------------
        // 2. Enable unsafe and verify the relationship between the two fields.
        // -----------------------------------------------------------------
        MetaUtils.setUseUnsafe(true);
        boolean useUnsafe = (Boolean) useUnsafeField.get(null);
        Object unsafeInstance = unsafeField.get(null);

        // If the Unsafe instance could be created, useUnsafe must be true.
        // If creation failed (unsafeInstance == null), the method should have reset useUnsafe to false.
        if (unsafeInstance != null) {
            assertTrue("useUnsafe should be true when Unsafe instance is available", useUnsafe);
        } else {
            assertFalse("useUnsafe should be false when Unsafe instance could not be created", useUnsafe);
        }

        // -----------------------------------------------------------------
        // 3. Turn it off again and confirm the flag is cleared.
        // -----------------------------------------------------------------
        MetaUtils.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after second disabling", (Boolean) useUnsafeField.get(null));
    }
}
