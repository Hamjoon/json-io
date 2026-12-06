package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_SBDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Test with true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field fieldTrue = optionsTrue.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        fieldTrue.setAccessible(true);
        boolean valueTrue = (Boolean) fieldTrue.get(optionsTrue);
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", valueTrue);

        // Test with false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field fieldFalse = optionsFalse.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        fieldFalse.setAccessible(true);
        boolean valueFalse = (Boolean) fieldFalse.get(optionsFalse);
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", valueFalse);
    }
}
