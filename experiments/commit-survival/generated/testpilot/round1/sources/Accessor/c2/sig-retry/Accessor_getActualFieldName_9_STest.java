package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_STest {

    // Simple POJO used for reflection in the test
    static class Sample {
        private int myField;
        private String anotherField;

        public int getMyField() {
            return myField;
        }

        public void setMyField(int myField) {
            this.myField = myField;
        }

        public String getAnotherField() {
            return anotherField;
        }

        public void setAnotherField(String anotherField) {
            this.anotherField = anotherField;
        }
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // ----- Test when Accessor wraps a real Field -----
        Field field = Sample.class.getDeclaredField("myField");

        // Accessor has a package‑private constructor that accepts (Method getter, Method setter, Field field)
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class, Method.class, Field.class);
        ctor.setAccessible(true);
        Accessor fieldAccessor = ctor.newInstance(null, null, field);

        assertEquals("myField", fieldAccessor.getActualFieldName());

        // ----- Test when Accessor wraps a getter Method (no backing Field) -----
        Method getter = Sample.class.getDeclaredMethod("getAnotherField");

        // Use the same constructor, supplying the getter and leaving setter/field null
        Accessor methodAccessor = ctor.newInstance(getter, null, null);

        // For a method‑only accessor the implementation falls back to the property name
        // derived from the getter (i.e., "anotherField").
        assertEquals("anotherField", methodAccessor.getActualFieldName());
    }
}
