package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import static org.junit.Assert.*;

public class Accessor_getDeclaringClass_7_STest {

    @Test
    public void testGetDeclaringClass() {
        // Base class declares a field that will be accessed via a subclass
        class Base {
            public int baseField;
        }

        // Subclass does not redeclare the field, but inherits it
        class Derived extends Base {
            public String derivedField;
        }

        // Accessor for the inherited field – the declaring class should be Base
        Accessor baseAccessor = Accessor.getAccessor(Derived.class, "baseField");
        assertNotNull("Accessor for inherited field should not be null", baseAccessor);
        assertEquals("Declaring class of inherited field must be Base",
                Base.class, baseAccessor.getDeclaringClass());

        // Accessor for a field declared directly in the subclass – the declaring class should be Derived
        Accessor derivedAccessor = Accessor.getAccessor(Derived.class, "derivedField");
        assertNotNull("Accessor for subclass field should not be null", derivedAccessor);
        assertEquals("Declaring class of subclass field must be Derived",
                Derived.class, derivedAccessor.getDeclaringClass());
    }
}
