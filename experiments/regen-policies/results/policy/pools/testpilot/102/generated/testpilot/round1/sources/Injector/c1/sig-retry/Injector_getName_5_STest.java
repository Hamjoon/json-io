package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;

/**
 * Tests for {@link Injector#getName()}.
 */
public class Injector_getName_5_STest {

    // Simple class used only for reflection in the test.
    private static class Dummy {
        public String someField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain a Field instance to serve as the injection target.
        Field field = Dummy.class.getDeclaredField("someField");

        // -----------------------------------------------------------------
        // 1) When the Injector is constructed with an explicit name,
        //    getName() must return that name.
        // -----------------------------------------------------------------
        // The Injector constructor in the current library version takes three
        // arguments: the Member, the explicit name (may be null), and a boolean
        // indicating whether the injection is required.  The required flag is
        // not relevant for the name logic, so we pass false.
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Member.class, String.class, boolean.class);
        ctor.setAccessible(true);
        Injector injectorWithExplicitName = ctor.newInstance(field, "explicitName", false);
        assertEquals("explicitName", injectorWithExplicitName.getName());

        // -----------------------------------------------------------------
        // 2) When the Injector is constructed with a null name,
        //    getName() must fall back to the underlying member's name.
        // -----------------------------------------------------------------
        Injector injectorWithNullName = ctor.newInstance(field, null, false);
        assertEquals("someField", injectorWithNullName.getName());
    }
}
