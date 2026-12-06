package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test when closeStream is set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.closeStream(true);
        Object optionsTrue = builderTrue.build(); // build returns a ReadOptions instance

        Field closeStreamFieldTrue = optionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamFieldTrue.setAccessible(true);
        boolean actualTrue = (Boolean) closeStreamFieldTrue.get(optionsTrue);
        assertTrue("closeStream should be true when set to true", actualTrue);

        // Test when closeStream is set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.closeStream(false);
        Object optionsFalse = builderFalse.build();

        Field closeStreamFieldFalse = optionsFalse.getClass().getDeclaredField("closeStream");
        closeStreamFieldFalse.setAccessible(true);
        boolean actualFalse = (Boolean) closeStreamFieldFalse.get(optionsFalse);
        assertFalse("closeStream should be false when set to false", actualFalse);
    }
}
