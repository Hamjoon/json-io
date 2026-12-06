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
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_STest {

    @Test
    public void testGetType() throws Exception {
        // ----- test data ----------------------------------------------------
        class Sample {
            public String name;                 // field to be injected
            public void setAge(Integer age) {} // method to be injected
        }

        // ----- field injector -----------------------------------------------
        Field nameField = Sample.class.getField("name");
        Injector fieldInjector = createInjector(nameField);
        assertEquals("Injector should report the field's type",
                String.class, fieldInjector.getType());

        // ----- method injector -----------------------------------------------
        Method setAgeMethod = Sample.class.getMethod("setAge", Integer.class);
        Injector methodInjector = createInjector(setAgeMethod);
        assertEquals("Injector should report the method's single parameter type",
                Integer.class, methodInjector.getType());
    }

    // ------------------------------------------------------------------------
    // Helper methods that hide the details of which constructor the Injector
    // class actually provides.  The test must work regardless of the exact
    // constructor signature.
    // ------------------------------------------------------------------------
    private static Injector createInjector(Field field) throws Exception {
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                ctor.setAccessible(true);
                Object[] args = new Object[params.length];
                args[0] = field;
                // fill any remaining parameters with null (most constructors accept null for optional args)
                for (int i = 1; i < args.length; i++) {
                    args[i] = null;
                }
                return (Injector) ctor.newInstance(args);
            }
        }
        throw new NoSuchMethodException("No suitable Injector constructor for Field");
    }

    private static Injector createInjector(Method method) throws Exception {
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Method.class) {
                ctor.setAccessible(true);
                Object[] args = new Object[params.length];
                args[0] = method;
                // fill any remaining parameters with null
                for (int i = 1; i < args.length; i++) {
                    args[i] = null;
                }
                return (Injector) ctor.newInstance(args);
            }
        }
        throw new NoSuchMethodException("No suitable Injector constructor for Method");
    }
}
