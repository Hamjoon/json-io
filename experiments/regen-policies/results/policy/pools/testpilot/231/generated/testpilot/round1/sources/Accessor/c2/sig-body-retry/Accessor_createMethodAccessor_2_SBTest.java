package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#createMethodAccessor(java.lang.reflect.Field, String, String)}.
 */
public class Accessor_createMethodAccessor_2_SBTest {

    /** Simple bean used for the test. */
    public static class SampleBean {
        public int number = 42;

        public int getNumber() {
            return number;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Obtain the field we want to access via a method.
        Field field = SampleBean.class.getDeclaredField("number");

        // -----------------------------------------------------------------
        // Positive case – the method exists and is public.
        // -----------------------------------------------------------------
        Accessor accessor = Accessor.createMethodAccessor(field, "getNumber", "uniqueNumber");
        assertNotNull("Accessor should be created when the method exists", accessor);

        // Verify that the accessor can actually retrieve the value via the method handle.
        SampleBean bean = new SampleBean();

        // The concrete Accessor implementation may expose the getter as either
        //   - get(Object)
        //   - getValue(Object)
        // Try both reflectively.
        Method getterMethod;
        try {
            getterMethod = accessor.getClass().getMethod("get", Object.class);
        } catch (NoSuchMethodException e) {
            getterMethod = accessor.getClass().getMethod("getValue", Object.class);
        }

        Object result = getterMethod.invoke(accessor, bean);
        assertEquals("Accessor should return the value produced by getNumber()", 42, result);

        // -----------------------------------------------------------------
        // Negative case – the method name is wrong, so creation should fail.
        // -----------------------------------------------------------------
        Accessor badAccessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uniqueNumber");
        assertNull("Accessor should be null when the method cannot be found", badAccessor);
    }
}
