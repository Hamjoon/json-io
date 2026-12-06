package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_STest {

    /**
     * A simple dummy class used only to obtain a {@link Field} and a {@link MethodHandle}
     * required by the {@link Injector} constructor. The actual field value is irrelevant
     * for the {@code getUniqueFieldName()} method.
     */
    private static class Dummy {
        public int dummy;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Arrange – obtain a real Field and a MethodHandle for that field.
        Field field = Dummy.class.getDeclaredField("dummy");
        MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);

        // The prefix and suffix strings are not used by getUniqueFieldName(),
        // but the constructor requires them. Any non‑null values are acceptable.
        Injector injector = new Injector(field, setter, "prefix", "suffix");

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
