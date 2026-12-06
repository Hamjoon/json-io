package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Accessor_isPublic_12_SBTest {

    @Test
    public void testIsPublic() throws Exception {
        // Create two concrete instances of the (likely abstract) Accessor class
        Accessor accessorTrue = new Accessor() {};
        Accessor accessorFalse = new Accessor() {};

        // Access the private boolean field named "isPublic"
        Field isPublicField = Accessor.class.getDeclaredField("isPublic");
        isPublicField.setAccessible(true);

        // Set the field to true and verify the getter returns true
        isPublicField.setBoolean(accessorTrue, true);
        assertTrue("Accessor should report public when isPublic field is true", accessorTrue.isPublic());

        // Set the field to false and verify the getter returns false
        isPublicField.setBoolean(accessorFalse, false);
        assertFalse("Accessor should report non‑public when isPublic field is false", accessorFalse.isPublic());
    }
}
