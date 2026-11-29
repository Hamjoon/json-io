package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SBDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // When closeStream is true (the default), the built WriteOptions should reflect that.
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        Object optionsTrue = builderTrue.closeStream(true).build();
        boolean flagTrue = getCloseStreamFlag(optionsTrue);
        assertTrue("closeStream should be true when set to true", flagTrue);

        // When closeStream is false, the built WriteOptions should reflect that.
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        Object optionsFalse = builderFalse.closeStream(false).build();
        boolean flagFalse = getCloseStreamFlag(optionsFalse);
        assertFalse("closeStream should be false when set to false", flagFalse);
    }

    /**
     * Uses reflection to read the private {@code closeStream} field from a WriteOptions instance.
     *
     * @param writeOptions the WriteOptions object returned by the builder
     * @return the value of the {@code closeStream} flag
     * @throws Exception if the field cannot be accessed
     */
    private boolean getCloseStreamFlag(Object writeOptions) throws Exception {
        Field field = writeOptions.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        return (Boolean) field.get(writeOptions);
    }
}
