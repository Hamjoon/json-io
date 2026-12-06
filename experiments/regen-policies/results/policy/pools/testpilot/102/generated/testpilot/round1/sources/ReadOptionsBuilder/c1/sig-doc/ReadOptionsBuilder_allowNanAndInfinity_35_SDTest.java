package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- true case -------------------------------------------------------
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        ReadOptions optionsTrue = builderTrue.build();

        Field fieldTrue = ReadOptions.class.getDeclaredField("allowNanAndInfinity");
        fieldTrue.setAccessible(true);
        boolean resultTrue = (Boolean) fieldTrue.get(optionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", resultTrue);

        // ----- false case ------------------------------------------------------
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        ReadOptions optionsFalse = builderFalse.build();

        Field fieldFalse = ReadOptions.class.getDeclaredField("allowNanAndInfinity");
        fieldFalse.setAccessible(true);
        boolean resultFalse = (Boolean) fieldFalse.get(optionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", resultFalse);
    }
}
