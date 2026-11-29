package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Injector_getName_5_STest {

    @Test
    public void testGetName() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create an instance of Injector.
        //    Prefer a no‑arg constructor; if none exists, fall back to the
        //    first declared constructor and supply null arguments.
        // --------------------------------------------------------------------
        Injector injector;
        try {
            Constructor<Injector> noArgCtor = Injector.class.getDeclaredConstructor();
            noArgCtor.setAccessible(true);
            injector = noArgCtor.newInstance();
        } catch (NoSuchMethodException e) {
            Constructor<?>[] ctors = Injector.class.getDeclaredConstructors();
            assertTrue("Injector must have at least one constructor", ctors.length > 0);
            Constructor<?> ctor = ctors[0];
            ctor.setAccessible(true);
            Object[] args = new Object[ctor.getParameterCount()]; // all nulls
            injector = (Injector) ctor.newInstance(args);
        }

        // --------------------------------------------------------------------
        // 2. Locate the private field that stores the name.
        //    The field is expected to be called "name". Walk the class hierarchy
        //    in case the field is declared in a superclass.
        // --------------------------------------------------------------------
        Field nameField = null;
        Class<?> search = Injector.class;
        while (search != null) {
            try {
                nameField = search.getDeclaredField("name");
                break;
            } catch (NoSuchFieldException ignored) {
                search = search.getSuperclass();
            }
        }
        assertNotNull("Injector should have a 'name' field", nameField);
        nameField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Set a known value into the field and verify that getName()
        //    returns exactly that value.
        // --------------------------------------------------------------------
        String expectedName = "myInjectorName";
        nameField.set(injector, expectedName);

        assertEquals("Injector.getName() should return the value stored in the private 'name' field",
                     expectedName, injector.getName());
    }
}
