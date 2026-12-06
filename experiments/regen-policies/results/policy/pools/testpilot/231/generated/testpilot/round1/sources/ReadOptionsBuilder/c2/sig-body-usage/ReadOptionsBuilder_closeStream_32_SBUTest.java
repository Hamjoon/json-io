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
        // ----- test true -----
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.closeStream(true).build();

        // Use reflection to read the (possibly package‑private) closeStream field
        Field closeStreamFieldTrue = optionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamFieldTrue.setAccessible(true);
        boolean closeStreamValueTrue = (Boolean) closeStreamFieldTrue.get(optionsTrue);
        assertTrue("closeStream should be true after calling closeStream(true)", closeStreamValueTrue);

        // ----- test false -----
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.closeStream(false).build();

        Field closeStreamFieldFalse = optionsFalse.getClass().getDeclaredField("closeStream");
        closeStreamFieldFalse.setAccessible(true);
        boolean closeStreamValueFalse = (Boolean) closeStreamFieldFalse.get(optionsFalse);
        assertFalse("closeStream should be false after calling closeStream(false)", closeStreamValueFalse);
    }
}
