package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_STest {

    /**
     * Verify that {@code WriteOptionsBuilder#addNonStandardGetter(Class<?>,String,String)}
     * registers a custom accessor that is later returned by the {@link AccessorFactory}
     * contained in the built {@link WriteOptions}. The accessor must invoke the
     * non‑standard getter method supplied to the builder.
     */
    @Test
    public void testAddNonStandardGetter() {
        // ----- arrange -------------------------------------------------------
        // a simple POJO with a non‑standard getter method
        class Sample {
            private final String hidden = "secret";

            // non‑standard getter (not getHidden, not isHidden)
            public String retrieveHidden() {
                return hidden;
            }
        }

        // build WriteOptions with a custom getter mapping: field "hidden" -> method "retrieveHidden"
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(Sample.class, "hidden", "retrieveHidden");
        WriteOptions options = builder.build();

        // ----- act -----------------------------------------------------------
        // AccessorFactory is a singleton; obtain it directly
        AccessorFactory accessorFactory = AccessorFactory.getInstance();
        Accessor accessor = accessorFactory.getAccessor(Sample.class, "hidden");

        // ----- assert ---------------------------------------------------------
        assertNotNull("Accessor for the custom field should not be null", accessor);
        Sample sample = new Sample();
        Object value = accessor.get(sample);
        assertEquals("Accessor should invoke the non‑standard getter and return the hidden value",
                "secret", value);
    }
}
