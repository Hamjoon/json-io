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
        // Arrange – create a fresh Injector instance
        Injector injector = new Injector();

        // Act – obtain two field names
        String name1 = injector.getUniqueFieldName();
        String name2 = injector.getUniqueFieldName();

        // Assert – basic sanity checks
        assertNotNull("First generated name should not be null", name1);
        assertNotNull("Second generated name should not be null", name2);
        assertThat("First generated name should not be empty", name1, Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat("Second generated name should not be empty", name2, Matchers.not(Matchers.isEmptyOrNullString()));

        // The two names must be distinct
        assertNotEquals("Two successive calls must produce different names", name1, name2);

        // The names should end with a numeric suffix (the unique part)
        // This pattern is tolerant of any prefix that the implementation may use.
        assertThat("First name should end with a numeric suffix", name1, Matchers.matchesPattern(".*\\d+$"));
        assertThat("Second name should end with a numeric suffix", name2, Matchers.matchesPattern(".*\\d+$"));
    }
}
