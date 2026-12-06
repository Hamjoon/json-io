package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_STest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // When the flag is set to true the built WriteOptions must contain true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optsTrue = builderTrue.forceMapOutputAsTwoArrays(true).build();
        assertTrue("forceMapOutputAsTwoArrays should be true", (Boolean) getField(optsTrue, "forceMapOutputAsTwoArrays"));

        // When the flag is set to false the built WriteOptions must contain false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optsFalse = builderFalse.forceMapOutputAsTwoArrays(false).build();
        assertFalse("forceMapOutputAsTwoArrays should be false", (Boolean) getField(optsFalse, "forceMapOutputAsTwoArrays"));
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
