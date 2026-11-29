package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_31_SUTest {

    @Test
    public void testCloseStream() throws Exception {
        // ----- case 1: closeStream set to true -----
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.closeStream(true);
        Object optionsTrue = builderTrue.build();

        // Use reflection to read the private 'closeStream' flag from the built ReadOptions instance
        Field closeStreamFieldTrue = optionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamFieldTrue.setAccessible(true);
        Boolean flagTrue = (Boolean) closeStreamFieldTrue.get(optionsTrue);
        assertTrue("closeStream should be true when builder.closeStream(true) is called", flagTrue);

        // ----- case 2: closeStream set to false -----
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.closeStream(false);
        Object optionsFalse = builderFalse.build();

        Field closeStreamFieldFalse = optionsFalse.getClass().getDeclaredField("closeStream");
        closeStreamFieldFalse.setAccessible(true);
        Boolean flagFalse = (Boolean) closeStreamFieldFalse.get(optionsFalse);
        assertFalse("closeStream should be false when builder.closeStream(false) is called", flagFalse);
    }
}
