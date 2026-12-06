package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;

public class Injector_getDisplayName_7_SBTest {

    @Test
    public void testGetDisplayName() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create an Injector instance using any available constructor.
        //    Most constructors in the library accept several arguments; we
        //    simply pass null for each parameter because the test only cares
        //    about the displayName field.
        // --------------------------------------------------------------------
        Constructor<?>[] ctors = Injector.class.getDeclaredConstructors();
        assertTrue("Injector must have at least one constructor", ctors.length > 0);
        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);
        Object[] args = new Object[ctor.getParameterCount()];
        Arrays.fill(args, null);
        Injector injector = (Injector) ctor.newInstance(args);

        // --------------------------------------------------------------------
        // 2. Verify the default (null) state of displayName.
        // --------------------------------------------------------------------
        assertNull("displayName should be null before we set it", injector.getDisplayName());

        // --------------------------------------------------------------------
        // 3. Inject a test value into the private 'displayName' field via reflection.
        // --------------------------------------------------------------------
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        String expected = "MyTestDisplayName";
        displayNameField.set(injector, expected);

        // --------------------------------------------------------------------
        // 4. Call getDisplayName() and assert that it returns the value we set.
        // --------------------------------------------------------------------
        String actual = injector.getDisplayName();
        assertEquals("getDisplayName should return the value stored in the private field",
                     expected, actual);
    }
}
