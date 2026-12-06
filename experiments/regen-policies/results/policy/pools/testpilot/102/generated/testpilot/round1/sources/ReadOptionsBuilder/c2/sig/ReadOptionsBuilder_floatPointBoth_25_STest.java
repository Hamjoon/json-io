package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_STest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable both float‑point handling options
        builder.floatPointBoth();
        Object readOptions = builder.build();   // the concrete type is ReadOptions (package‑private)

        // Assert – both internal flags must be true
        Class<?> roClass = readOptions.getClass();

        Field floatFlagField = roClass.getDeclaredField("floatPointFloat");
        floatFlagField.setAccessible(true);
        boolean floatFlag = (boolean) floatFlagField.get(readOptions);

        Field doubleFlagField = roClass.getDeclaredField("floatPointDouble");
        doubleFlagField.setAccessible(true);
        boolean doubleFlag = (boolean) doubleFlagField.get(readOptions);

        assertTrue("floatPointFloat should be true after calling floatPointBoth()", floatFlag);
        assertTrue("floatPointDouble should be true after calling floatPointBoth()", doubleFlag);
    }
}
