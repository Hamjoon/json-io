package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_SBTest {

    // Simple class used for reflection in the test
    public static class Sample {
        public int value = 42;
        public int getValue() { return value; }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Obtain the public field 'value' from Sample
        Field field = Sample.class.getField("value");

        // Positive case: method exists, accessor should be created
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "value$0");
        assertNotNull("Accessor should be created when method exists", accessor);

        // Negative case: method does not exist, accessor should be null
        Accessor missing = Accessor.createMethodAccessor(field, "nonExistentMethod", "value$0");
        assertNull("Accessor should be null when method cannot be found", missing);
    }
}
