package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code closeStream(boolean)} method of {@link ReadOptionsBuilder}.
 * The test verifies that the flag set via the builder is correctly transferred
 * to the resulting {@link ReadOptions} instance.
 */
public class ReadOptionsBuilder_closeStream_31_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // ----- case 1: closeStream set to true (default behaviour) -----
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder().closeStream(true);
        ReadOptions optionsTrue = builderTrue.build();
        boolean flagTrue = extractCloseStreamFlag(optionsTrue);
        assertTrue("closeStream flag should be true when set to true", flagTrue);

        // ----- case 2: closeStream set to false -----
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder().closeStream(false);
        ReadOptions optionsFalse = builderFalse.build();
        boolean flagFalse = extractCloseStreamFlag(optionsFalse);
        assertFalse("closeStream flag should be false when set to false", flagFalse);
    }

    /**
     * Uses reflection to read the private {@code closeStream} field from a {@link ReadOptions}
     * instance. This avoids a direct dependency on a public accessor that may not exist.
     *
     * @param options the ReadOptions instance created by the builder
     * @return the value of the internal {@code closeStream} flag
     * @throws Exception if the field cannot be accessed
     */
    private static boolean extractCloseStreamFlag(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("closeStream");
        field.setAccessible(true);
        return (Boolean) field.get(options);
    }
}
