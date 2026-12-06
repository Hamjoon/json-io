package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class Injector_getName_5_SUTest {

    // Simple class used for reflection in the test
    public static class Dummy {
        public int myField;

        public void setMyField(int value) {
            this.myField = value;
        }
    }

    @Test
    public void testGetName() throws Exception {
        // ----- Test field based Injector -----
        Field field = Dummy.class.getDeclaredField("myField");
        // Injector has a constructor that accepts a Field (may be non‑public)
        Constructor<Injector> fieldCtor = Injector.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Injector fieldInjector = fieldCtor.newInstance(field);
        assertEquals("myField", fieldInjector.getName());

        // ----- Test method based Injector -----
        Method method = Dummy.class.getDeclaredMethod("setMyField", int.class);
        // Injector has a constructor that accepts a Method (may be non‑public)
        Constructor<Injector> methodCtor = Injector.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Injector methodInjector = methodCtor.newInstance(method);
        assertEquals("setMyField", methodInjector.getName());
    }
}
