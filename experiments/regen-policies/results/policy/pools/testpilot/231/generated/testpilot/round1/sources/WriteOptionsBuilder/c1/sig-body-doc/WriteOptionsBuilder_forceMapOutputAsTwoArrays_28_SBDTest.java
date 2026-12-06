package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#forceMapOutputAsTwoArrays(boolean)}.
 */
public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_SBDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Test with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field field = WriteOptions.class.getDeclaredField("forceMapOutputAsTwoArrays");
        field.setAccessible(true);
        boolean valueTrue = field.getBoolean(optionsTrue);
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", valueTrue);

        // Test with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();

        boolean valueFalse = field.getBoolean(optionsFalse);
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", valueFalse);
    }
}
