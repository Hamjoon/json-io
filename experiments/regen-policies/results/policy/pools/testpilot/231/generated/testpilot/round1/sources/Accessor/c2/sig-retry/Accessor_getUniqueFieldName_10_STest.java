package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_STest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a class hierarchy where a subclass hides a field
        // -----------------------------------------------------------------
        class Base {
            public int value;
        }
        class Derived extends Base {
            public int value; // hides Base.value
        }

        Field baseField = Base.class.getDeclaredField("value");
        Field derivedField = Derived.class.getDeclaredField("value");

        // -----------------------------------------------------------------
        // Act – obtain Accessor instances for each field
        // -----------------------------------------------------------------
        // The Accessor class in this version does not expose a static
        // getAccessor(Field) method, but it provides a public constructor
        // that accepts a java.lang.reflect.Field.
        Accessor baseAccessor = new Accessor(baseField);
        Accessor derivedAccessor = new Accessor(derivedField);

        String baseUnique = baseAccessor.getUniqueFieldName();
        String derivedUnique = derivedAccessor.getUniqueFieldName();

        // -----------------------------------------------------------------
        // Assert – the unique names must be different and must contain the
        // declaring class name so that they are truly unique.
        // -----------------------------------------------------------------
        assertNotEquals("Unique field names for hidden fields must differ",
                baseUnique, derivedUnique);

        // each name should contain its declaring class simple name and end with the field name
        assertThat("Base unique name should contain 'Base' and end with 'value'",
                baseUnique, Matchers.allOf(
                        Matchers.containsString("Base"),
                        Matchers.endsWith("value")
                ));

        assertThat("Derived unique name should contain 'Derived' and end with 'value'",
                derivedUnique, Matchers.allOf(
                        Matchers.containsString("Derived"),
                        Matchers.endsWith("value")
                ));

        // calling the method again must return the same string (idempotent)
        assertEquals("Subsequent calls must return the same unique name",
                baseUnique, baseAccessor.getUniqueFieldName());
        assertEquals("Subsequent calls must return the same unique name",
                derivedUnique, derivedAccessor.getUniqueFieldName());
    }
}
