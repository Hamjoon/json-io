package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class Injector_getType_4_STest {

    @Test
    public void testGetType() throws Exception {
        // Dummy class with a field and a method to be used for Injector creation
        class Dummy {
            public String name;
            public void setAge(Integer age) { /* no‑op */ }
        }

        // ----- Test field based Injector -----
        Field nameField = Dummy.class.getField("name");
        // Injector may not have a public constructor; use reflection to access it
        Constructor<Injector> fieldCtor = Injector.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Injector fieldInjector = fieldCtor.newInstance(nameField);

        // Verify that getType() returns the field's type (String)
        assertEquals("Injector for field should return the field's type",
                     String.class, fieldInjector.getType());

        // ----- Test method based Injector -----
        Method setAgeMethod = Dummy.class.getMethod("setAge", Integer.class);
        Constructor<Injector> methodCtor = Injector.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Injector methodInjector = methodCtor.newInstance(setAgeMethod);

        // Verify that getType() returns the method's single parameter type (Integer)
        assertEquals("Injector for method should return the method's parameter type",
                     Integer.class, methodInjector.getType());
    }
}
