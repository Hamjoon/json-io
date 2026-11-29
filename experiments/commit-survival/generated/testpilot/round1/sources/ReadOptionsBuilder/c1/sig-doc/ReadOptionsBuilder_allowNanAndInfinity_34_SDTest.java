package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Test with true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        Object optionsTrue = builderTrue.build();

        Field fieldTrue = optionsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        fieldTrue.setAccessible(true);
        boolean valueTrue = (Boolean) fieldTrue.get(optionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", valueTrue);

        // Test with false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        Object optionsFalse = builderFalse.build();

        Field fieldFalse = optionsFalse.getClass().getDeclaredField("allowNanAndInfinity");
        fieldFalse.setAccessible(true);
        boolean valueFalse = (Boolean) fieldFalse.get(optionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", valueFalse);
    }
}
