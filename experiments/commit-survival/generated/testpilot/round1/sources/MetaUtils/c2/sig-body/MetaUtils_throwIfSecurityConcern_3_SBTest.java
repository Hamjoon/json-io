package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_throwIfSecurityConcern_3_SBTest {

    @Test
    public void testThrowIfSecurityConcern() {
        // Positive case: securityConcern is assignable from the target class → exception expected
        try {
            MetaUtils.throwIfSecurityConcern(Number.class, Integer.class);
            fail("Expected JsonIoException to be thrown because Integer is a Number");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the expected text and class name
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("For security reasons"),
                            Matchers.containsString(Number.class.getName())
                    ));
        }

        // Negative case: securityConcern is NOT assignable from the target class → no exception
        try {
            MetaUtils.throwIfSecurityConcern(Number.class, String.class);
            // No exception should be thrown; test passes
        } catch (JsonIoException e) {
            fail("Did not expect JsonIoException for unrelated classes");
        }
    }
}
