package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_32_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test that setting closeStream to true is reflected in the built ReadOptions
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.closeStream(true);
        Object readOptionsTrue = builderTrue.build(); // build() returns a ReadOptions instance

        Field closeStreamFieldTrue = readOptionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamFieldTrue.setAccessible(true);
        boolean closeStreamValueTrue = (Boolean) closeStreamFieldTrue.get(readOptionsTrue);
        assertTrue("closeStream should be true when set to true", closeStreamValueTrue);

        // Test that setting closeStream to false is reflected in the built ReadOptions
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.closeStream(false);
        Object readOptionsFalse = builderFalse.build(); // build() returns a ReadOptions instance

        Field closeStreamFieldFalse = readOptionsFalse.getClass().getDeclaredField("closeStream");
        closeStreamFieldFalse.setAccessible(true);
        boolean closeStreamValueFalse = (Boolean) closeStreamFieldFalse.get(readOptionsFalse);
        assertFalse("closeStream should be false when set to false", closeStreamValueFalse);
    }
}
