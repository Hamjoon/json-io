package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 * The test creates a parent class and a child class that both declare a field with the same name.
 * According to the contract, the field declared in the parent class should be qualified with the
 * short name of its declaring class, while the field declared in the child class should retain the
 * simple name.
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
        // Obtain the Field objects for both the parent and child declarations
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Find a constructor of Accessor that can accept a Field (and possibly other parameters)
        Constructor<?> accessorCtor = null;
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                accessorCtor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable Accessor constructor", accessorCtor);
        accessorCtor.setAccessible(true);

        // Create Accessor instances for the parent and child fields.
        // If the constructor expects more than one argument, fill the remaining with nulls.
        Object[] parentArgs = new Object[accessorCtor.getParameterCount()];
        Object[] childArgs  = new Object[accessorCtor.getParameterCount()];
        parentArgs[0] = parentField;
        childArgs[0]  = childField;
        // remaining arguments stay null

        Accessor parentAccessor = (Accessor) accessorCtor.newInstance(parentArgs);
        Accessor childAccessor  = (Accessor) accessorCtor.newInstance(childArgs);

        // Verify the unique field names
        String parentUnique = parentAccessor.getUniqueFieldName();
        String childUnique  = childAccessor.getUniqueFieldName();

        // The child field should keep the simple name
        assertThat("Child field unique name should be the simple field name",
                childUnique, Matchers.is("duplicate"));

        // The parent field should be qualified with the short declaring class name
        assertThat("Parent field unique name should be qualified with declaring class short name",
                parentUnique, Matchers.is("Parent.duplicate"));
    }
}
