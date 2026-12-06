package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_getDeclaringClass_7_STest {

    // Simple inheritance hierarchy used for the test
    static class Base {
        private int baseField;
    }

    static class Derived extends Base {
        private int derivedField;
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // Accessor for a field declared directly in Derived
        Accessor derivedAccessor = Accessor.getAccessor(Derived.class, "derivedField");
        assertNotNull("Accessor for derivedField should not be null", derivedAccessor);
        assertEquals("Declaring class for derivedField should be Derived",
                Derived.class, derivedAccessor.getDeclaringClass());

        // Accessor for a field inherited from Base
        Accessor baseAccessor = Accessor.getAccessor(Derived.class, "baseField");
        assertNotNull("Accessor for baseField should not be null", baseAccessor);
        assertEquals("Declaring class for baseField should be Base",
                Base.class, baseAccessor.getDeclaringClass());
    }
}
