package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class MetaUtils_setUseUnsafe_1_SBTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Ensure a clean start: disable unsafe mode
        MetaUtils.setUseUnsafe(false);
        Field useUnsafeField = MetaUtils.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        assertFalse("useUnsafe should be false after disabling", (Boolean) useUnsafeField.get(null));

        // Enable unsafe mode
        MetaUtils.setUseUnsafe(true);
        assertTrue("useUnsafe should be true after enabling", (Boolean) useUnsafeField.get(null));

        // Verify that the unsafe instance has been created
        Field unsafeField = MetaUtils.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);
        Object unsafeInstance = unsafeField.get(null);
        assertNotNull("unsafe instance should be non‑null when useUnsafe is true", unsafeInstance);
    }
}
