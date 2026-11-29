package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Builder with closeStream set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        Object readOptionsTrue = builderTrue.closeStream(true).build();

        // Builder with closeStream set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        Object readOptionsFalse = builderFalse.closeStream(false).build();

        // Use reflection to inspect the private 'closeStream' field inside ReadOptions
        Field closeStreamField = readOptionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        boolean valueTrue = (Boolean) closeStreamField.get(readOptionsTrue);
        boolean valueFalse = (Boolean) closeStreamField.get(readOptionsFalse);

        assertTrue("closeStream should be true when set to true", valueTrue);
        assertFalse("closeStream should be false when set to false", valueFalse);
    }
}
