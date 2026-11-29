package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Injector#getUniqueFieldName()} method.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() {
        try {
            // Create an Injector instance (the default constructor is sufficient for this test)
            Injector injector = new Injector();

            // Retrieve the unique field name
            String uniqueName = injector.getUniqueFieldName();

            // The name must never be null
            assertNotNull("Unique field name should not be null", uniqueName);

            // The name must not be an empty string
            assertThat("Unique field name should not be empty", uniqueName, Matchers.not(Matchers.isEmptyOrNullString()));

            // The name should be a valid Java identifier (covers the typical format used by Injector)
            assertThat("Unique field name should be a valid Java identifier",
                    uniqueName,
                    Matchers.matchesPattern("[a-zA-Z_$][a-zA-Z\\d_$]*"));
        } catch (JsonIoException e) {
            fail("Unexpected JsonIoException while constructing Injector: " + e.getMessage());
        }
    }
}
