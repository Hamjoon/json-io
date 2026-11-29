package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class Injector_getName_5_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a simple class with a known field name
        class Sample {
            public int myField;
        }

        // Act: obtain the Field object and construct the Injector
        Field field = Sample.class.getDeclaredField("myField");
        Injector injector = new Injector(field);

        // Assert: getName() should return the exact field name
        assertEquals("myField", injector.getName());
    }
}
