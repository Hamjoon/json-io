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

    @Test
    public void testGetName() throws Exception {
        // A simple class used only to obtain a reflective Member (a Field in this case)
        class Dummy {
            public int value;
        }

        // Obtain the Field object for Dummy.value
        Field field = Dummy.class.getField("value");

        Injector injector;

        // Try the constructor that accepts (Member, String). If it does not exist,
        // fall back to the constructor that only accepts (Member).
        try {
            Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Member.class, String.class);
            injector = ctor.newInstance(field, "customName");
            // When a custom name is supplied the getter should return that name.
            assertEquals("customName", injector.getName());
        } catch (NoSuchMethodException e) {
            // Constructor with only Member – the name should be derived from the Member itself.
            Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Member.class);
            injector = ctor.newInstance(field);
            assertEquals("value", injector.getName());
        }
    }
}
