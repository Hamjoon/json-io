package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Arrange
        Injector injector = new Injector();

        // Act
        String first = injector.getUniqueFieldName();
        String second = injector.getUniqueFieldName();

        // Assert – the two names must be different
        assertNotNull("First generated name should not be null", first);
        assertNotNull("Second generated name should not be null", second);
        assertNotEquals("Two consecutive calls must produce different names", first, second);

        // Assert – the names follow the expected pattern (e.g., field0, field1, …)
        // The exact prefix is not part of the contract, but the library uses "field" as a base.
        // Using a regex that accepts any non‑empty alphanumeric identifier ending with a number.
        assertThat("First name should match the expected pattern",
                first, Matchers.matchesPattern("[A-Za-z_][A-Za-z0-9_]*\\d+"));
        assertThat("Second name should match the expected pattern",
                second, Matchers.matchesPattern("[A-Za-z_][A-Za-z0-9_]*\\d+"));
    }
}
