package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#createMethodAccessor(java.lang.reflect.Field, String, String)}.
 */
public class Accessor_createMethodAccessor_2_SBTest {

    /** Simple bean used for the test. */
    public static class SampleBean {
        private int number;

        public SampleBean(int number) {
            this.number = number;
        }

        public int getNumber() {
            return number;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Obtain the field that the accessor will be based on.
        Field field = SampleBean.class.getDeclaredField("number");
        field.setAccessible(true);

        // -----------------------------------------------------------------
        // Positive case – the method exists, so an Accessor should be created.
        // -----------------------------------------------------------------
        Accessor accessor = Accessor.createMethodAccessor(field, "getNumber", "uniqueNumber");
        assertNotNull("Accessor should be created when the method exists", accessor);

        // Verify that the accessor can read the value via the generated method handle.
        SampleBean bean = new SampleBean(42);
        Object value = accessor.get(bean);          // <-- use the correct accessor method
        assertTrue("Returned value should be a Number", value instanceof Number);
        assertEquals("Accessor should return the correct field value", 42, ((Number) value).intValue());

        // -----------------------------------------------------------------
        // Negative case – the method name is wrong, so null should be returned.
        // -----------------------------------------------------------------
        Accessor badAccessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uniqueNumber");
        assertNull("Accessor should be null when the method cannot be found", badAccessor);
    }
}
