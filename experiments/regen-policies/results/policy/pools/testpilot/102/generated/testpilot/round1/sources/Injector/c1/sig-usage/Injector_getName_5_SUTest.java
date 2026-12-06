package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getName()}.
 */
public class Injector_getName_5_SUTest {

    @Test
    public void testGetName() throws Exception {
        // Create an Injector instance via its no‑arg constructor.
        Injector injector = Injector.class.getDeclaredConstructor().newInstance();

        // Access the private 'name' field reflectively.
        Field nameField = Injector.class.getDeclaredField("name");
        nameField.setAccessible(true);

        // Scenario 1: name is a non‑null value.
        String expectedName = "myField";
        nameField.set(injector, expectedName);
        assertEquals("Injector should return the name that was set via reflection",
                     expectedName, injector.getName());

        // Scenario 2: name is null.
        nameField.set(injector, null);
        assertNull("Injector should return null when the internal name field is null",
                   injector.getName());
    }
}
