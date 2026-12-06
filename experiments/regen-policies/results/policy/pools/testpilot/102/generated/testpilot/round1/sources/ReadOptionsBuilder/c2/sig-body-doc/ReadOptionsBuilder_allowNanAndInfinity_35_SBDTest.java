package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)} method.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_35_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- case 1: enable NaN/Infinity handling -----
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        Object optionsTrue = builderTrue.build();               // build returns a ReadOptions instance
        Boolean flagTrue = (Boolean) getFieldValue(optionsTrue, "allowNanAndInfinity");
        assertTrue("allowNanAndInfinity should be true when set to true", flagTrue);

        // ----- case 2: disable NaN/Infinity handling -----
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        Object optionsFalse = builderFalse.build();
        Boolean flagFalse = (Boolean) getFieldValue(optionsFalse, "allowNanAndInfinity");
        assertFalse("allowNanAndInfinity should be false when set to false", flagFalse);
    }

    /**
     * Utility method to read a (possibly private) field value via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field's value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getFieldValue(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
