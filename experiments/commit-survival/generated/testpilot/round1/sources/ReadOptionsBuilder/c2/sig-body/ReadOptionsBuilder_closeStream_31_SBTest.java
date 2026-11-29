package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_closeStream_31_SBTest {

    @Test
    public void testCloseStream() {
        // Verify fluent return
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Verify that true is stored
        ReadOptions optsTrue = builder.build();
        assertNotNull("ReadOptions should not be null", optsTrue);
        assertTrue("closeStream flag should be true after setting true",
                getCloseStreamField(optsTrue));

        // Verify that false can be set as well
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        builder2.closeStream(false);
        ReadOptions optsFalse = builder2.build();
        assertNotNull("ReadOptions should not be null", optsFalse);
        assertFalse("closeStream flag should be false after setting false",
                getCloseStreamField(optsFalse));
    }

    /**
     * Helper that uses reflection to read the private/protected {@code closeStream}
     * field from a {@link ReadOptions} instance.
     */
    private static boolean getCloseStreamField(ReadOptions options) {
        try {
            Field f = options.getClass().getDeclaredField("closeStream");
            f.setAccessible(true);
            return (Boolean) f.get(options);
        } catch (Exception e) {
            throw new AssertionError("Unable to access closeStream field via reflection", e);
        }
    }
}
