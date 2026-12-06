package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_STest {

    // a dummy field used only to satisfy the Injector constructor requirements
    @SuppressWarnings("unused")
    private static int dummyField;

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Arrange – obtain a Field instance for the dummy field
        Field field = Injector_getUniqueFieldName_8_STest.class.getDeclaredField("dummyField");

        // The Injector class does not expose a no‑arg constructor.  Use the
        // (Field, String, String, boolean) constructor which is public.
        // The two String arguments are arbitrary prefixes/suffixes; the boolean
        // flag is set to false (its exact meaning is irrelevant for this test).
        Injector injector = new Injector(field, "prefix", "suffix", false);

        // Act – obtain two field names
        String name1 = injector.getUniqueFieldName();
        String name2 = injector.getUniqueFieldName();

        // Assert – basic sanity checks
        assertNotNull("First generated name should not be null", name1);
        assertNotNull("Second generated name should not be null", name2);
        assertThat("First generated name should not be empty", name1,
                Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat("Second generated name should not be empty", name2,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // The two names must be distinct
        assertNotEquals("Two successive calls must produce different names", name1, name2);

        // The names should end with a numeric suffix (the unique part)
        // This pattern is tolerant of any prefix that the implementation may use.
        assertThat("First name should end with a numeric suffix", name1,
                Matchers.matchesPattern(".*\\d+$"));
        assertThat("Second name should end with a numeric suffix", name2,
                Matchers.matchesPattern(".*\\d+$"));
    }
}
