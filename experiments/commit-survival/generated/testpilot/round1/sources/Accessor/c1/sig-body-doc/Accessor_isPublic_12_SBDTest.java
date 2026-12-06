package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_isPublic_12_SBDTest {

    @Test
    public void testIsPublic() throws Exception {
        // Sample class with a mix of public and private members
        class Sample {
            public int publicField;
            private String privateField;

            public void publicMethod() {}
            private void privateMethod() {}
        }

        // ----- Public field -----
        Field publicField = Sample.class.getDeclaredField("publicField");
        Accessor publicFieldAccessor = new Accessor(publicField);
        assertTrue("Public field should be reported as public", publicFieldAccessor.isPublic());

        // ----- Private field -----
        Field privateField = Sample.class.getDeclaredField("privateField");
        Accessor privateFieldAccessor = new Accessor(privateField);
        assertFalse("Private field should be reported as non‑public", privateFieldAccessor.isPublic());

        // ----- Public method -----
        Method publicMethod = Sample.class.getDeclaredMethod("publicMethod");
        Accessor publicMethodAccessor = new Accessor(publicMethod);
        assertTrue("Public method should be reported as public", publicMethodAccessor.isPublic());

        // ----- Private method -----
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");
        Accessor privateMethodAccessor = new Accessor(privateMethod);
        assertFalse("Private method should be reported as non‑public", privateMethodAccessor.isPublic());
    }
}
