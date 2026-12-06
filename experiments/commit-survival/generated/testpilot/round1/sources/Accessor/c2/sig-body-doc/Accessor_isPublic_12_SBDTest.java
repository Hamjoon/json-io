package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_isPublic_12_SBDTest {

    @Test
    public void testIsPublic() throws Exception {
        // Create a concrete subclass of Accessor that allows us to set the
        // protected 'isPublic' flag directly via the constructor.
        class DummyAccessor extends Accessor {
            DummyAccessor(boolean pub) {
                // The field 'isPublic' is defined in Accessor (protected or package‑private).
                // Direct assignment works for both visibility levels inside the same package.
                this.isPublic = pub;
            }
        }

        // Instance where the accessor is marked as public
        Accessor publicAccessor = new DummyAccessor(true);
        // Instance where the accessor is not public
        Accessor nonPublicAccessor = new DummyAccessor(false);

        // Verify the behaviour of isPublic()
        assertTrue("Expected accessor to be public", publicAccessor.isPublic());
        assertFalse("Expected accessor to be non‑public", nonPublicAccessor.isPublic());
    }
}
