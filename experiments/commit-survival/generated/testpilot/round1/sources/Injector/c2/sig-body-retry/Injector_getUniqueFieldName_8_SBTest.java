package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getUniqueFieldName()} method.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    /**
     * Simple dummy class used only to obtain a {@link Field} and a {@link MethodHandle}
     * required by the {@link Injector} constructor.
     */
    private static class Dummy {
        public String dummyField;
    }

    @Test
    public void testGetUniqueFieldName() {
        try {
            // Obtain a Field instance from the dummy class
            Field field = Dummy.class.getDeclaredField("dummyField");

            // Obtain a MethodHandle that can read the dummy field (any valid handle will do)
            MethodHandle handle = MethodHandles.lookup().unreflectGetter(field);

            // Construct the Injector with the required arguments.
            // The two String arguments are arbitrary identifiers used by Injector internally.
            Injector injector = new Injector(field, handle, "dummyField", "dummyAlias");

            // Retrieve the unique field name
            String uniqueName = injector.getUniqueFieldName();

            // The name must never be null
            assertNotNull("Unique field name should not be null", uniqueName);

            // The name must not be an empty string
            assertThat("Unique field name should not be empty", uniqueName,
                    Matchers.not(Matchers.isEmptyOrNullString()));

            // The name should be a valid Java identifier (covers the typical format used by Injector)
            assertThat("Unique field name should be a valid Java identifier",
                    uniqueName,
                    Matchers.matchesPattern("[a-zA-Z_$][a-zA-Z\\d_$]*"));
        } catch (JsonIoException e) {
            fail("Unexpected JsonIoException while constructing Injector: " + e.getMessage());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection setup failed: " + e.getMessage());
        }
    }
}
