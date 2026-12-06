package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#throwIfSecurityConcern(Class, Class)}.
 */
public class MetaUtils_throwIfSecurityConcern_3_STest {

    @Test
    public void testThrowIfSecurityConcern() {
        // A non‑security‑concern class should pass without exception.
        MetaUtils.throwIfSecurityConcern(String.class, Object.class);

        // A known security‑concern class (e.g., java.lang.Runtime) must cause an exception.
        // The security‑concern check is performed on the *target* class (the second argument),
        // so we pass Runtime as the second parameter.
        try {
            MetaUtils.throwIfSecurityConcern(Object.class, Runtime.class);
            fail("Expected IllegalArgumentException for a security‑concern class");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the offending class.
            assertThat(e.getMessage(), Matchers.containsString(Runtime.class.getName()));
        }
    }
}
