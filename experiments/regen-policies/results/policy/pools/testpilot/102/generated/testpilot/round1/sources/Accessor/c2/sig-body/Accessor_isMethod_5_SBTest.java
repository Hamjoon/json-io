package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_isMethod_5_SBTest {

    @Test
    public void testIsMethod() throws Exception {
        // Dummy class with a field and a method to reflect on
        class Dummy {
            public int field;
            public void method() { }
        }

        // Create an Accessor for the method and verify isMethod() returns true
        Method method = Dummy.class.getDeclaredMethod("method");
        Accessor methodAccessor = new Accessor(method);
        assertTrue("Accessor created from a Method should report isMethod() == true", methodAccessor.isMethod());

        // Create an Accessor for the field and verify isMethod() returns false
        Field field = Dummy.class.getDeclaredField("field");
        Accessor fieldAccessor = new Accessor(field);
        assertFalse("Accessor created from a Field should report isMethod() == false", fieldAccessor.isMethod());
    }
}
