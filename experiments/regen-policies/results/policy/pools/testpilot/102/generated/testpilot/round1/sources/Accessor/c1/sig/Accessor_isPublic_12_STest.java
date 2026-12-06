package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_isPublic_12_STest {

    @Test
    public void testIsPublic() throws Exception {
        // Sample class with members of different visibility
        class Sample {
            public int publicField;
            private int privateField;

            public void publicMethod() {}
            private void privateMethod() {}
        }

        // Obtain reflective objects
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");
        Method publicMethod = Sample.class.getDeclaredMethod("publicMethod");
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");

        // Create Accessor instances (json‑io provides static factory methods)
        Accessor publicFieldAccessor = Accessor.get(publicField);
        Accessor privateFieldAccessor = Accessor.get(privateField);
        Accessor publicMethodAccessor = Accessor.get(publicMethod);
        Accessor privateMethodAccessor = Accessor.get(privateMethod);

        // Verify isPublic() behaviour
        assertTrue("Public field should be reported as public", publicFieldAccessor.isPublic());
        assertFalse("Private field should be reported as non‑public", privateFieldAccessor.isPublic());
        assertTrue("Public method should be reported as public", publicMethodAccessor.isPublic());
        assertFalse("Private method should be reported as non‑public", privateMethodAccessor.isPublic());
    }
}
