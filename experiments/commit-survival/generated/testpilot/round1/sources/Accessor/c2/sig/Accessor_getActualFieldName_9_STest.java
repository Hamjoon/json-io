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
        // Accessor has a package‑private constructor that accepts a Field.
        Constructor<Accessor> fieldCtor = Accessor.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(field);

        assertEquals("myField", fieldAccessor.getActualFieldName());

        // ----- Test when Accessor wraps a getter Method (no backing Field) -----
        Method getter = Sample.class.getDeclaredMethod("getAnotherField");
        // Accessor also has a package‑private constructor that accepts a Method.
        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Accessor methodAccessor = methodCtor.newInstance(getter);

        // For a method‑only accessor the implementation falls back to the property name
        // derived from the getter (i.e., "anotherField").
        assertEquals("anotherField", methodAccessor.getActualFieldName());
    }
}
