package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_closeStream_31_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test with closeStream set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.closeStream(true).build();

        Field closeStreamFieldTrue = optionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamFieldTrue.setAccessible(true);
        assertTrue("closeStream should be true when set via builder", (Boolean) closeStreamFieldTrue.get(optionsTrue));

        // Test with closeStream set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.closeStream(false).build();

        Field closeStreamFieldFalse = optionsFalse.getClass().getDeclaredField("closeStream");
        closeStreamFieldFalse.setAccessible(true);
        assertFalse("closeStream should be false when set via builder", (Boolean) closeStreamFieldFalse.get(optionsFalse));
    }
}
