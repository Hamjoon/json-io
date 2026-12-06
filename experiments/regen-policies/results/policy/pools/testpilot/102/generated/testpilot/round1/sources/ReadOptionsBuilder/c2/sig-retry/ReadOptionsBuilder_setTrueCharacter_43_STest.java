package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    /**
     * Walks the class hierarchy looking for a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name to look for
     * @return the {@link Field} object if found
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange – create a builder and define the character we expect to be stored
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        char expected = 'Y';

        // Act – set the true‑character and build the options object
        builder.setTrueCharacter(expected);
        Object readOptions = builder.build();   // concrete type is a ReadOptions implementation

        // Assert – locate the private field that stores the true character.
        // The field name in the library is "trueChar".  Some older versions used
        // "trueCharacter", so we try both.
        Field trueCharField;
        try {
            trueCharField = findFieldInHierarchy(readOptions.getClass(), "trueChar");
        } catch (NoSuchFieldException e) {
            trueCharField = findFieldInHierarchy(readOptions.getClass(), "trueCharacter");
        }

        char actual = (Character) trueCharField.get(readOptions);

        assertEquals("The true character should be stored exactly as set via the builder",
                     expected, actual);
    }
}
