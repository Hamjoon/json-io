package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;

public class Injector_getName_5_SUTest {

    /** Simple class used to obtain a field and a method via reflection. */
    private static class Sample {
        private String myField;
        public void myMethod() {}
    }

    @Test
    public void testGetName() throws Exception {
        // Arrange – get a field and a method from the Sample class
        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Act – create Injector instances using the (non‑public) constructors that
        // accept a Field or a Method respectively
        Constructor<Injector> fieldCtor = Injector.class.getDeclaredConstructor(Field.class);
        Constructor<Injector> methodCtor = Injector.class.getDeclaredConstructor(Method.class);
        fieldCtor.setAccessible(true);
        methodCtor.setAccessible(true);
        Injector fieldInjector = fieldCtor.newInstance(field);
        Injector methodInjector = methodCtor.newInstance(method);

        // Assert – getName() should return the exact member name
        assertEquals("myField", fieldInjector.getName());
        assertEquals("myMethod", methodInjector.getName());
    }
}
