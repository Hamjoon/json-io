package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class MetaUtils_setUseUnsafe_1_SDTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static field that stores the unsafe flag
        Field unsafeField = MetaUtils.class.getDeclaredField("useUnsafe");
        unsafeField.setAccessible(true);

        // Ensure the default state is false (the library starts with unsafe disabled)
        boolean defaultState = (Boolean) unsafeField.get(null);
        assertFalse("Default unsafe flag should be false", defaultState);

        // Turn unsafe on and verify
        MetaUtils.setUseUnsafe(true);
        boolean afterEnable = (Boolean) unsafeField.get(null);
        assertTrue("Unsafe flag should be true after enabling", afterEnable);

        // Turn unsafe off again and verify
        MetaUtils.setUseUnsafe(false);
        boolean afterDisable = (Boolean) unsafeField.get(null);
        assertFalse("Unsafe flag should be false after disabling", afterDisable);
    }
}
