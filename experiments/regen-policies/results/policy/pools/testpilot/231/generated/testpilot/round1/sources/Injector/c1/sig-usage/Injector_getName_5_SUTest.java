package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Injector_getName_5_SUTest {

    @Test
    public void testGetName() throws Exception {
        // Sample class with a field and a method to be wrapped by Injector
        class Sample {
            public String myField;
            public void setMyField(String value) { }
        }

        // ---- Test with a Field -------------------------------------------------
        Field field = Sample.class.getDeclaredField("myField");
        Injector fieldInjector = new Injector(field);
        assertEquals("myField", fieldInjector.getName());

        // ---- Test with a Method ------------------------------------------------
        Method method = Sample.class.getDeclaredMethod("setMyField", String.class);
        Injector methodInjector = new Injector(method);
        assertEquals("setMyField", methodInjector.getName());
    }
}
