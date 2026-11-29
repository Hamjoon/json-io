package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.junit.Assert.*;

public class Accessor_isPublic_12_SBTest {

    /**
     * Helper that finds a constructor of {@link Accessor} whose first two parameters are
     * {@code String} and {@code Class} and whose remaining parameters are all {@code boolean}.
     * The exact number of boolean parameters may vary between library versions (some versions
     * include a synthetic‑flag, others do not).  The method returns the first matching
     * constructor it finds.
     */
    private static Constructor<Accessor> findSuitableConstructor() throws Exception {
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length >= 3 && p[0] == String.class && p[1] == Class.class) {
                boolean allBooleans = true;
                for (int i = 2; i < p.length; i++) {
                    if (p[i] != boolean.class) {
                        allBooleans = false;
                        break;
                    }
                }
                if (allBooleans) {
                    @SuppressWarnings("unchecked")
                    Constructor<Accessor> ctor = (Constructor<Accessor>) c;
                    ctor.setAccessible(true);
                    return ctor;
                }
            }
        }
        throw new NoSuchMethodException("No suitable Accessor constructor found");
    }

    @Test
    public void testIsPublic() throws Exception {
        // Locate the appropriate (possibly version‑dependent) constructor.
        Constructor<Accessor> ctor = findSuitableConstructor();

        // Build the argument list.  The first two arguments are always name and type.
        // The remaining arguments are the boolean flags in the order used by the
        // library: isPublic, isStatic, isTransient, isFinal, (optional) isSynthetic.
        Object[] baseArgs = new Object[]{
                "someField",          // name
                Object.class,        // type
                true,   // isPublic
                false,  // isStatic
                false,  // isTransient
                false,  // isFinal
                false   // isSynthetic (may be ignored if ctor expects only 6 args)
        };

        // Trim the argument array to match the constructor's parameter count.
        Object[] publicArgs = Arrays.copyOf(baseArgs, ctor.getParameterCount());
        Object[] nonPublicArgs = Arrays.copyOf(baseArgs, ctor.getParameterCount());
        nonPublicArgs[2] = false; // set isPublic flag to false

        // Instantiate the two Accessor objects.
        Accessor publicAccessor = ctor.newInstance(publicArgs);
        Accessor nonPublicAccessor = ctor.newInstance(nonPublicArgs);

        // Verify the behaviour of isPublic().
        assertTrue("Expected isPublic() to return true when the flag is set", publicAccessor.isPublic());
        assertFalse("Expected isPublic() to return false when the flag is not set", nonPublicAccessor.isPublic());
    }
}
