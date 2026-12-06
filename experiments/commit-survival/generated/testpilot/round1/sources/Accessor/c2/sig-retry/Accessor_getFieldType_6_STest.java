package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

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

    /**
     * Helper that creates an {@link Accessor} for a field using the current
     * constructor signature of {@link Accessor}.
     */
    private static Accessor fieldAccessor(Field field) throws IllegalAccessException {
        // The Accessor constructor expects:
        // (Field field, MethodHandle handle, String name, String propertyName,
        //  boolean isGetter, boolean isSetter)
        return new Accessor(
                field,
                null,
                field.getName(),
                field.getName(),
                false,
                false);
    }

    /**
     * Helper that creates an {@link Accessor} for a method (getter or setter)
     * using the current constructor signature of {@link Accessor}.
     *
     * @param method   the method to wrap
     * @param isGetter true if the method is a getter, false if it is a setter
     */
    private static Accessor methodAccessor(Method method, boolean isGetter) throws IllegalAccessException {
        MethodHandle handle = MethodHandles.lookup().unreflect(method);
        return new Accessor(
                null,
                handle,
                method.getName(),
                method.getName(),
                isGetter,
                !isGetter);
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- Field accessor -----
        Field intFld = Sample.class.getField("intField");
        Accessor intAccessor = fieldAccessor(intFld);
        assertEquals("Field accessor should return the field's type",
                int.class, intAccessor.getFieldType());

        // ----- Private field accessor (still works) -----
        Field strFld = Sample.class.getDeclaredField("strField");
        Accessor strAccessor = fieldAccessor(strFld);
        assertEquals("Private field accessor should return the field's type",
                String.class, strAccessor.getFieldType());

        // ----- Getter method accessor -----
        Method getter = Sample.class.getMethod("isFlag");
        Accessor getterAccessor = methodAccessor(getter, true); // true = getter
        assertEquals("Getter accessor should return the method's return type",
                boolean.class, getterAccessor.getFieldType());

        // ----- Setter method accessor -----
        Method setter = Sample.class.getMethod("setFlag", boolean.class);
        Accessor setterAccessor = methodAccessor(setter, false); // false = setter
        assertEquals("Setter accessor should return the method's single parameter type",
                boolean.class, setterAccessor.getFieldType());
    }
}
