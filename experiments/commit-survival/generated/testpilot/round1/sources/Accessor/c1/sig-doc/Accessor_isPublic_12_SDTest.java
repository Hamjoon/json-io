package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_isPublic_12_SDTest {

    @Test
    public void testIsPublic() throws Exception {
        // A simple class with a mix of public and private members.
        class Sample {
            public String publicField;
            private String privateField;

            public String getPublicProp() { return publicField; }
            private String getPrivateProp() { return privateField; }
        }

        // Accessors for the fields.
        Accessor publicFieldAcc = Accessor.getAccessor(Sample.class, "publicField");
        Accessor privateFieldAcc = Accessor.getAccessor(Sample.class, "privateField");

        // Accessors for the getter methods (the Accessor API treats property names without the "get" prefix).
        Accessor publicMethodAcc = Accessor.getAccessor(Sample.class, "publicProp");
        Accessor privateMethodAcc = Accessor.getAccessor(Sample.class, "privateProp");

        // Verify that isPublic() correctly reflects the visibility of the underlying member.
        assertTrue("Public field should be reported as public", publicFieldAcc.isPublic());
        assertFalse("Private field should be reported as non‑public", privateFieldAcc.isPublic());

        assertTrue("Public getter should be reported as public", publicMethodAcc.isPublic());
        assertFalse("Private getter should be reported as non‑public", privateMethodAcc.isPublic());
    }
}
