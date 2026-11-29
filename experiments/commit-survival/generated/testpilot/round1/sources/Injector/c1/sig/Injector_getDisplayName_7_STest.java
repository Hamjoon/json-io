// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.reflect;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test class for {@link Injector#getDisplayName()}.
 */
public class Injector_getDisplayName_7_STest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Arrange: create a simple class with a public field to be injected.
        class Sample {
            public String sampleField;
        }

        // Obtain the Field object for the public field.
        Field field = Sample.class.getDeclaredField("sampleField");

        // Act: create an Injector for the field and retrieve its display name.
        Injector injector = new Injector(field);
        String displayName = injector.getDisplayName();

        // Assert: the display name should not be null and should end with the field name.
        assertNotNull("Display name should not be null", displayName);
        assertThat("Display name should contain the field name",
                displayName, Matchers.endsWith(".sampleField"));
    }
}
