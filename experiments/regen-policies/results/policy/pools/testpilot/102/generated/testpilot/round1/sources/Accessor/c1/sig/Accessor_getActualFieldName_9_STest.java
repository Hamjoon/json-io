package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_STest {

    // Sample class used for reflection.
    public static class Sample {
        public String publicField;
        private String privateField;

        public String getPublicField() { return publicField; }
        public void setPublicField(String publicField) { this.publicField = publicField; }

        public String getValue() { return privateField; }
        public void setValue(String value) { this.privateField = value; }

        public boolean isActive() { return true; }
        public void setActive(boolean active) { /* no‑op */ }
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // ----- Field accessor -----
        Field field = Sample.class.getDeclaredField("publicField");
        Accessor fieldAccessor = Accessor.getAccessor(field);
        assertEquals("publicField", fieldAccessor.getActualFieldName());

        // ----- Getter method accessor -----
        Method getter = Sample.class.getDeclaredMethod("getValue");
        Accessor getterAccessor = Accessor.getAccessor(getter);
        assertEquals("value", getterAccessor.getActualFieldName());

        // ----- Boolean 'is' getter accessor -----
        Method isGetter = Sample.class.getDeclaredMethod("isActive");
        Accessor isGetterAccessor = Accessor.getAccessor(isGetter);
        assertEquals("active", isGetterAccessor.getActualFieldName());

        // ----- Setter method accessor -----
        Method setter = Sample.class.getDeclaredMethod("setValue", String.class);
        Accessor setterAccessor = Accessor.getAccessor(setter);
        assertEquals("value", setterAccessor.getActualFieldName());
    }
}
