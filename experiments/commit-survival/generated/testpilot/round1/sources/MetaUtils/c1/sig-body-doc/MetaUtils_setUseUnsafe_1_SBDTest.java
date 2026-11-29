package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class MetaUtils_setUseUnsafe_1_SBDTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Ensure we start from a known state
        MetaUtils.setUseUnsafe(false);

        // Access the private static fields via reflection
        Field useUnsafeField = MetaUtils.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        Field unsafeField = MetaUtils.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);

        // Verify that the flag is false and the unsafe instance is null after disabling
        assertFalse("useUnsafe should be false after disabling", (Boolean) useUnsafeField.get(null));
        assertNull("unsafe should be null after disabling", unsafeField.get(null));

        // Enable unsafe mode
        MetaUtils.setUseUnsafe(true);

        // Verify that the flag is true
        assertTrue("useUnsafe should be true after enabling", (Boolean) useUnsafeField.get(null));

        // Verify that an Unsafe instance has been created
        Object unsafeInstance = unsafeField.get(null);
        assertNotNull("unsafe instance should be created when enabled", unsafeInstance);
    }
}
