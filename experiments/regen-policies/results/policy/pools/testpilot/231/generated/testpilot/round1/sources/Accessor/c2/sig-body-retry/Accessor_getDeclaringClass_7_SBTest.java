package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getDeclaringClass()}.
 */
public class Accessor_getDeclaringClass_7_SBTest {

    // Simple class with its own field
    private static class Simple {
        public int simpleField;
    }

    // Base class with a field that will be inherited
    private static class Base {
        protected String baseField;
    }

    // Subclass that inherits the field from Base
    private static class Sub extends Base {
        // no additional fields
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // ----- Test with a field declared directly in the class -----
        Field simpleField = Simple.class.getDeclaredField("simpleField");
        // Accessor constructor requires additional parameters; we can pass null/false for those not needed in this test
        Accessor simpleAccessor = new Accessor(simpleField, (MethodHandle) null, null, null, false, false);
        assertEquals("Declaring class should be Simple", Simple.class, simpleAccessor.getDeclaringClass());

        // ----- Test with an inherited field (declared in a superclass) -----
        // getField returns public/protected fields, including inherited ones
        Field inheritedField = Sub.class.getField("baseField");
        Accessor inheritedAccessor = new Accessor(inheritedField, (MethodHandle) null, null, null, false, false);
        assertEquals("Declaring class should be Base for inherited field", Base.class, inheritedAccessor.getDeclaringClass());
    }
}
