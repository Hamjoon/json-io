package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SBDTest {

    @Test
    public void testUnknownTypeClass() throws Exception {
        // Verify that a non‑null class is stored correctly
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> expected = LinkedHashMap.class;
        builder.unknownTypeClass(expected);
        Object options = builder.build();                     // returns a ReadOptions instance

        Field unknownField = options.getClass().getDeclaredField("unknownTypeClass");
        unknownField.setAccessible(true);
        Object actual = unknownField.get(options);
        assertSame("unknownTypeClass should be set to the class supplied", expected, actual);

        // Verify that a null value clears the setting
        ReadOptionsBuilder builderNull = new ReadOptionsBuilder();
        builderNull.unknownTypeClass(null);
        Object optionsNull = builderNull.build();

        Field unknownFieldNull = optionsNull.getClass().getDeclaredField("unknownTypeClass");
        unknownFieldNull.setAccessible(true);
        Object actualNull = unknownFieldNull.get(optionsNull);
        assertNull("unknownTypeClass should be null when set to null", actualNull);
    }
}
