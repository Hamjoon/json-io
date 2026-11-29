package com.cedarsoftware.io.reflect;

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

        // Act: obtain the Field object and construct the Injector using a constructor
        // that matches the available signatures. The additional arguments are not
        // relevant for the getName() behavior, so we pass null / false as appropriate.
        Field field = Sample.class.getDeclaredField("myField");
        Injector injector = new Injector(field, null, null, null); // matches (Field, Object, String, String)

        // Assert: getName() should return the exact field name
        assertEquals("myField", injector.getName());
    }
}
