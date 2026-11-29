package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_getDeclaringClass_7_STest {

    // Simple class with a field and a method to be accessed via Accessor
    private static class Sample {
        public int value;

        public void doSomething() {}
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // ----- Test with a field accessor -----
        Field field = Sample.class.getDeclaredField("value");
        Accessor fieldAccessor = Accessor.getAccessor(field);
        // The declaring class of the field accessor must be Sample.class
        assertSame("Field accessor should report Sample as its declaring class",
                Sample.class, fieldAccessor.getDeclaringClass());

        // ----- Test with a method accessor -----
        Method method = Sample.class.getDeclaredMethod("doSomething");
        Accessor methodAccessor = Accessor.getAccessor(method);
        // The declaring class of the method accessor must also be Sample.class
        assertSame("Method accessor should report Sample as its declaring class",
                Sample.class, methodAccessor.getDeclaringClass());

        // ----- Test inheritance scenario -----
        class SubSample extends Sample { }
        // Accessor created from the field declared in the superclass
        Accessor inheritedFieldAccessor = Accessor.getAccessor(field);
        // Even when accessed via a subclass reference, the declaring class stays the original one
        assertSame("Inherited field accessor must still report Sample as its declaring class",
                Sample.class, inheritedFieldAccessor.getDeclaringClass());
    }
}
