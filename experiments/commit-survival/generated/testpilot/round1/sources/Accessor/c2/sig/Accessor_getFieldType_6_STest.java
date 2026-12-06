package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_STest {

    // Sample class used for reflection in the test
    static class Sample {
        public int intField;
        private String strField;

        public boolean isFlag() { return true; }
        public void setFlag(boolean flag) { /* no‑op */ }
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- Field accessor -----
        Field intFld = Sample.class.getField("intField");
        Accessor intAccessor = new Accessor(intFld);
        assertEquals("Field accessor should return the field's type",
                int.class, intAccessor.getFieldType());

        // ----- Private field accessor (still works) -----
        Field strFld = Sample.class.getDeclaredField("strField");
        Accessor strAccessor = new Accessor(strFld);
        assertEquals("Private field accessor should return the field's type",
                String.class, strAccessor.getFieldType());

        // ----- Getter method accessor -----
        Method getter = Sample.class.getMethod("isFlag");
        Accessor getterAccessor = new Accessor(getter, true); // true = getter
        assertEquals("Getter accessor should return the method's return type",
                boolean.class, getterAccessor.getFieldType());

        // ----- Setter method accessor -----
        Method setter = Sample.class.getMethod("setFlag", boolean.class);
        Accessor setterAccessor = new Accessor(setter, false); // false = setter
        assertEquals("Setter accessor should return the method's single parameter type",
                boolean.class, setterAccessor.getFieldType());
    }
}
