package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link MetaUtils#throwIfSecurityConcern(Class, Class)}.
 *
 * The original test used local (non‑static) classes which caused
 * {@code JsonIoException} because json‑io cannot instantiate such classes.
 * By moving the test classes to static nested classes we avoid that problem.
 */
public class MetaUtils_throwIfSecurityConcern_3_STest {

    /** Simple security‑concern class used for the test. */
    public static class SuperClass {}

    /** Subclass of {@link SuperClass} – should trigger the security check. */
    public static class SubClass extends SuperClass {}

    @Test
    public void testThrowIfSecurityConcern() {
        // ----- Positive case: should throw when c is a subclass of the security concern -----
        try {
            MetaUtils.throwIfSecurityConcern(SuperClass.class, SubClass.class);
            fail("Expected an exception because SubClass is assignable to SuperClass");
        } catch (JsonIoException | IllegalArgumentException e) {
            // Verify that the exception message mentions the security concern
            assertThat(e.getMessage(), Matchers.containsString("Security concern"));
        }

        // ----- Negative case: should NOT throw when c is NOT assignable to the security concern -----
        try {
            MetaUtils.throwIfSecurityConcern(SuperClass.class, Object.class);
            // No exception expected – test passes
        } catch (Exception e) {
            fail("Did not expect any exception, but got: " + e);
        }
    }
}
