package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_33_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // set to true and verify
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("Method should return the same builder instance", builder, returned);
        assertTrue("closeStream flag should be true after setting true", getCloseStreamFlag(builder));

        // set to false and verify
        builder.closeStream(false);
        assertFalse("closeStream flag should be false after setting false", getCloseStreamFlag(builder));
    }

    /**
     * Uses reflection to read the private {@code closeStream} flag inside the
     * {@code WriteOptions} instance held by the {@code WriteOptionsBuilder}.
     */
    private static boolean getCloseStreamFlag(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'closeStream' field of the WriteOptions object
        Field closeField = options.getClass().getDeclaredField("closeStream");
        closeField.setAccessible(true);
        return (boolean) closeField.get(options);
    }
}
