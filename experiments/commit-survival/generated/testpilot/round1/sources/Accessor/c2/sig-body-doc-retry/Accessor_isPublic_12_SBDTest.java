package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Test that the {@link Accessor#isPublic()} method correctly reflects the value
 * supplied to the {@link Accessor} constructor.
 */
public class Accessor_isPublic_12_SBDTest {

    /**
     * Simple concrete subclass that forwards the required constructor arguments
     * to the {@link Accessor} super‑class.  The only thing we vary is the
     * {@code isPublic} flag.
     */
    private static class DummyAccessor extends Accessor {
        DummyAccessor(boolean pub) {
            // The Accessor constructor signature is:
            // Accessor(Field field,
            //          MethodHandle getter,
            //          String name,
            //          String type,
            //          boolean isPublic,
            //          boolean isStatic)
            // For the purpose of this test the field, getter, name, type and
            // isStatic values are irrelevant, so we pass harmless placeholders.
            super(null,
                  dummyMethodHandle(),
                  "dummy",
                  "java.lang.Object",
                  pub,
                  false);
        }

        /** @return a harmless MethodHandle that can be used for the constructor. */
        private static MethodHandle dummyMethodHandle() {
            try {
                // Object::toString is always present and accessible.
                return MethodHandles.lookup()
                                   .findVirtual(Object.class, "toString",
                                                MethodType.methodType(String.class));
            } catch (Throwable e) {
                // Should never happen; re‑throw as an unchecked exception.
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testIsPublic() {
        // Accessor marked as public
        Accessor publicAccessor = new DummyAccessor(true);
        // Accessor marked as non‑public
        Accessor nonPublicAccessor = new DummyAccessor(false);

        // Verify the behaviour of isPublic()
        assertTrue("Expected accessor to be public", publicAccessor.isPublic());
        assertFalse("Expected accessor to be non‑public", nonPublicAccessor.isPublic());
    }
}
