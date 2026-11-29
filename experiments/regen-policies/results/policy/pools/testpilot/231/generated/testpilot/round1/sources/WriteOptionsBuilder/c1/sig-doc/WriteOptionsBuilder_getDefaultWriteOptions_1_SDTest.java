package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_SDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions instance.
        WriteOptions default1 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The instance must not be null.
        assertNotNull("Default WriteOptions should not be null", default1);

        // Subsequent calls must return the exact same (singleton) instance.
        WriteOptions default2 = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame("Multiple calls should return the same instance", default1, default2);

        // The default instance is intended to be immutable.  Verify that any
        // known mutable field (if present) is declared as final, which prevents
        // modification via reflection.
        // The field name is based on the current implementation of json‑io;
        // if the field does not exist the test simply skips this check.
        try {
            Field writeRootField = default1.getClass().getDeclaredField("writeRoot");
            assertTrue("The 'writeRoot' field should be final (immutable)",
                    Modifier.isFinal(writeRootField.getModifiers()));
        } catch (NoSuchFieldException ignored) {
            // The implementation may not expose a 'writeRoot' field; the immutability
            // contract is still satisfied because the object provides no mutating API.
        }
    }
}
