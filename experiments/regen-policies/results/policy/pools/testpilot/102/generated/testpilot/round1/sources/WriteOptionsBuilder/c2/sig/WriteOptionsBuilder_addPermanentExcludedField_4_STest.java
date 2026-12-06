package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String secret = "top‑secret";
        public String visible = "public";
    }

    @Test
    public void testAddPermanentExcludedField() {
        // 1. Verify that, before registration, the accessor for the field exists.
        AccessorFactory factory = AccessorFactory.getInstance();
        Accessor before = factory.getAccessor(Sample.class, "secret");
        assertNotNull("Accessor for 'secret' should exist before exclusion", before);

        // 2. Register the field as a permanent excluded field.
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // 3. After registration, the accessor for the same field must be filtered out (null).
        Accessor after = factory.getAccessor(Sample.class, "secret");
        assertNull("Accessor for 'secret' should be null after permanent exclusion", after);

        // 4. Ensure that other fields are unaffected.
        Accessor other = factory.getAccessor(Sample.class, "visible");
        assertNotNull("Accessor for unrelated field 'visible' must remain", other);
    }
}
