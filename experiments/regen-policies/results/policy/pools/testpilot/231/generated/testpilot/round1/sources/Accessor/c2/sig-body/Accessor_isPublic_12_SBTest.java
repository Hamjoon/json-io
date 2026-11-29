package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

public class Accessor_isPublic_12_SBTest {

    @Test
    public void testIsPublic() throws Exception {
        // Access the non‑public constructor of Accessor that sets the isPublic flag.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                String.class,          // name
                Class.class,           // type
                boolean.class,        // isPublic
                boolean.class,        // isStatic
                boolean.class,        // isTransient
                boolean.class,        // isFinal
                boolean.class         // isSynthetic
        );
        ctor.setAccessible(true);

        // Create an Accessor that is marked as public.
        Accessor publicAccessor = ctor.newInstance(
                "someField",
                Object.class,
                true,   // isPublic
                false,  // isStatic
                false,  // isTransient
                false,  // isFinal
                false   // isSynthetic
        );

        // Create an Accessor that is NOT marked as public.
        Accessor nonPublicAccessor = ctor.newInstance(
                "someField",
                Object.class,
                false,  // isPublic
                false,
                false,
                false,
                false
        );

        // Verify the behaviour of isPublic().
        assertTrue("Expected isPublic() to return true when the flag is set", publicAccessor.isPublic());
        assertFalse("Expected isPublic() to return false when the flag is not set", nonPublicAccessor.isPublic());
    }
}
