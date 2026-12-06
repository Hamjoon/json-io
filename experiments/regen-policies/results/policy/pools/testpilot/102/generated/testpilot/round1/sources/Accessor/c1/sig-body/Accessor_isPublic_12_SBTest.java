package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Accessor_isPublic_12_SBTest {

    @Test
    public void testIsPublic() throws Exception {
        // A simple class with fields of different visibility
        class Sample {
            public int   publicField;
            private int  privateField;
        }

        // Obtain the Field objects via reflection
        Field publicField  = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");

        // Accessor does not expose a public constructor; use reflection to instantiate it
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);

        Accessor publicAccessor  = ctor.newInstance(publicField);
        Accessor privateAccessor = ctor.newInstance(privateField);

        // Verify that isPublic() reflects the actual field modifiers
        assertTrue("Public field should be reported as public", publicAccessor.isPublic());
        assertFalse("Private field should be reported as non‑public", privateAccessor.isPublic());
    }
}
