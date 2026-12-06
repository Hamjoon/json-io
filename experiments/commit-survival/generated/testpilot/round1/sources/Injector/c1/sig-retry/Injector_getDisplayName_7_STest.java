package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.invoke.MethodHandle;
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

        // The Injector constructor requires a MethodHandle and two String arguments.
        // For this test they are not needed, so we pass null/empty values.
        MethodHandle dummyHandle = null;
        String dummyName = "";
        String dummyType = "";

        // Act: create an Injector for the field and retrieve its display name.
        Injector injector = new Injector(field, dummyHandle, dummyName, dummyType);
        String displayName = injector.getDisplayName();

        // Assert: the display name should not be null and should end with the field name.
        assertNotNull("Display name should not be null", displayName);
        assertThat("Display name should contain the field name",
                displayName, Matchers.endsWith(".sampleField"));
    }
}
