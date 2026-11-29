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

        // Remember the original value so we can restore it after the test.
        boolean originalValue = (boolean) unsafeField.get(null);

        try {
            // Flip the flag using the public API.
            boolean newValue = !originalValue;
            MetaUtils.setUseUnsafe(newValue);

            // Verify that the internal state matches the value we set.
            boolean afterSet = (boolean) unsafeField.get(null);
            assertEquals("MetaUtils should reflect the value passed to setUseUnsafe", newValue, afterSet);
        } finally {
            // Restore the original state to avoid side‑effects for other tests.
            MetaUtils.setUseUnsafe(originalValue);
            // Ensure restoration succeeded.
            assertEquals("MetaUtils should be restored to its original state", originalValue,
                    (boolean) unsafeField.get(null));
        }
    }
}
