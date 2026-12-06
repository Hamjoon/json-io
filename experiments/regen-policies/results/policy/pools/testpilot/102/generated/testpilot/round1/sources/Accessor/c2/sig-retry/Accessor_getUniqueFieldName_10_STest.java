package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 *
 * The test creates a simple POJO with two fields (one public, one private) and obtains
 * {@link Accessor} instances for each field via {@code AccessorFactory.getAccessor(Class, String)}.
 * It then verifies that {@code getUniqueFieldName()} returns the exact field name that
 * was requested, which is the contract of the method in the current library version.
 */
public class Accessor_getUniqueFieldName_10_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Simple class with two fields of different visibility
        class Sample {
            public int publicField;
            private String privateField;
        }

        // Obtain an Accessor for the public field
        Accessor publicAccessor = AccessorFactory.getAccessor(Sample.class, "publicField");
        assertNotNull("Accessor for publicField should not be null", publicAccessor);
        assertEquals("publicField", publicAccessor.getUniqueFieldName());

        // Obtain an Accessor for the private field
        Accessor privateAccessor = AccessorFactory.getAccessor(Sample.class, "privateField");
        assertNotNull("Accessor for privateField should not be null", privateAccessor);
        assertEquals("privateField", privateAccessor.getUniqueFieldName());

        // Ensure that two Accessor instances for the same field produce the same unique name
        Accessor anotherPublicAccessor = AccessorFactory.getAccessor(Sample.class, "publicField");
        assertEquals(publicAccessor.getUniqueFieldName(),
                     anotherPublicAccessor.getUniqueFieldName());
    }
}
