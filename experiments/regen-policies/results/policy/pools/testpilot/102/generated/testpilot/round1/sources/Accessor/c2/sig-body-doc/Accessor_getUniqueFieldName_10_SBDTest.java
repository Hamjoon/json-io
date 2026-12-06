package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 * The test creates a parent class and a child class that both declare a field
 * with the same name. According to the contract, the field declared in the
 * parent class must be qualified with the short name of its declaring class,
 * while the field declared in the child class keeps the simple name.
 */
public class Accessor_getUniqueFieldName_10_SBDTest {

    // Simple class hierarchy with duplicate field names
    static class Parent {
        public int duplicate;
    }

    static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two Field objects (one from each class)
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Accessor's constructor is not public in the library, so use reflection to instantiate it.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, Method.class, Method.class);
        ctor.setAccessible(true);

        // Create Accessor instances for both fields (no getter/setter needed for this test)
        Accessor parentAccessor = ctor.newInstance(parentField, null, null);
        Accessor childAccessor  = ctor.newInstance(childField,  null, null);

        // Verify the unique field names
        // Child's field should keep the simple name
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // Parent's field should be qualified with the short name of its declaring class
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());
    }
}
