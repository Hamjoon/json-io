package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_throwIfSecurityConcern_3_SBTest {

    // Simple class hierarchy for testing
    static class SuperClass {}
    static class SubClass extends SuperClass {}
    static class Unrelated {}

    @Test
    public void testThrowIfSecurityConcern() {
        // Case 1: securityConcern is assignable from the target class -> expect exception
        try {
            MetaUtils.throwIfSecurityConcern(SuperClass.class, SubClass.class);
            fail("Expected JsonIoException to be thrown because SubClass is assignable to SuperClass");
        } catch (JsonIoException e) {
            String expectedMessage = "For security reasons, json-io does not allow instantiation of: " + SuperClass.class.getName();
            assertEquals("Exception message should match expected security message", expectedMessage, e.getMessage());
        }

        // Case 2: securityConcern is NOT assignable from the target class -> no exception
        try {
            MetaUtils.throwIfSecurityConcern(SuperClass.class, Unrelated.class);
            // No exception expected, test passes
        } catch (JsonIoException e) {
            fail("Did not expect JsonIoException when securityConcern is not assignable from the target class");
        }

        // Additional sanity check: when both parameters are the same class, exception should be thrown
        try {
            MetaUtils.throwIfSecurityConcern(SubClass.class, SubClass.class);
            fail("Expected JsonIoException when securityConcern and target class are identical");
        } catch (JsonIoException e) {
            String expectedMessage = "For security reasons, json-io does not allow instantiation of: " + SubClass.class.getName();
            assertEquals("Exception message should match expected security message for identical classes", expectedMessage, e.getMessage());
        }
    }
}
