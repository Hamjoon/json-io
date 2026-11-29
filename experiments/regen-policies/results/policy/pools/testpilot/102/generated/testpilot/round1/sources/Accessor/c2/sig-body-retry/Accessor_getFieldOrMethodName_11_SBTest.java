package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Member;

/**
 * Tests the {@link Accessor#getFieldOrMethodName()} method.
 */
public class Accessor_getFieldOrMethodName_11_SBTest {

    // Simple class used to obtain a Field and a Method via reflection.
    private static class Dummy {
        public int myField;
        public void myMethod() {}
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain reflective objects.
        Field field = Dummy.class.getDeclaredField("myField");
        Method method = Dummy.class.getDeclaredMethod("myMethod");

        // Locate a constructor that can accept either a Field or a Method.
        // The Accessor class in the current version provides a constructor that
        // takes a java.lang.reflect.Member (the common super‑type of Field and Method).
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Member.class);
        ctor.setAccessible(true);

        // Create Accessor for the field and verify the name.
        Accessor fieldAccessor = ctor.newInstance(field);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // Create Accessor for the method and verify the name.
        Accessor methodAccessor = ctor.newInstance(method);
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
