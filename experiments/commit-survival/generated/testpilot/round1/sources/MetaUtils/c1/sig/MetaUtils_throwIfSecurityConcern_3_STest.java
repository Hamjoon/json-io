package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_throwIfSecurityConcern_3_STest {

    @Test
    public void testThrowIfSecurityConcern() {
        // ----- Setup test hierarchy -----
        class SuperClass {}
        class SubClass extends SuperClass {}

        // ----- Positive case: should throw when c is a subclass of the security concern -----
        try {
            MetaUtils.throwIfSecurityConcern(SuperClass.class, SubClass.class);
            fail("Expected IllegalArgumentException to be thrown because SubClass is assignable to SuperClass");
        } catch (IllegalArgumentException e) {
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
