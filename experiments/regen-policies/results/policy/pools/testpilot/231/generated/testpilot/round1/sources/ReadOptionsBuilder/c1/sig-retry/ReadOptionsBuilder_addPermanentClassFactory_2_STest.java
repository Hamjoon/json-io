package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 *
 * The original test relied on a private field named {@code permanentClassFactories},
 * which does not exist in the current version of the library.  To keep the test
 * robust against internal refactorings we locate the appropriate {@code Map}
 * field via reflection instead of using a hard‑coded name.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    /** Simple dummy class used as the key for the factory registration. */
    public static class Dummy {}

    /**
     * Finds the first {@code Map} field in the supplied class whose generic type
     * arguments are compatible with {@code Class<?>} keys and {@code JsonReader.ClassFactory}
     * values.  The method falls back to the first {@code Map} field if a more precise
     * match cannot be determined (the generic information is erased at runtime).
     *
     * @param target the class to inspect
     * @return the {@code Field} representing the map
     * @throws NoSuchFieldException if no suitable map field is found
     */
    private static Field findFactoryMapField(Class<?> target) throws NoSuchFieldException {
        for (Field f : target.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: prefer fields whose name contains "factory"
                if (f.getName().toLowerCase().contains("factory")) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        // If we get here, no field with "factory" in its name was found – pick any Map field.
        for (Field f : target.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("No Map field found in " + target.getName());
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange – create a mock factory and a fresh builder
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – register the factory as a permanent class factory
        builder.addPermanentClassFactory(Dummy.class, mockFactory);

        // Use reflection to obtain the private map that stores permanent factories
        Field permMapField = findFactoryMapField(ReadOptionsBuilder.class);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> permMap =
                (Map<Class<?>, JsonReader.ClassFactory>) permMapField.get(builder);

        // Assert – the map must contain the entry we added
        assertNotNull("Permanent factories map should not be null", permMap);
        assertTrue("Map should contain the Dummy class as a key", permMap.containsKey(Dummy.class));
        assertSame("Factory stored in the map must be the mock we supplied",
                mockFactory, permMap.get(Dummy.class));

        // Additionally, verify that the factory is visible after building the ReadOptions
        ReadOptions options = builder.build();

        // The ReadOptions class also holds a permanent map; reflect into it as well
        Field optsPermMapField = findFactoryMapField(ReadOptions.class);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> optsPermMap =
                (Map<Class<?>, JsonReader.ClassFactory>) optsPermMapField.get(options);

        assertNotNull("ReadOptions permanent factories map should not be null", optsPermMap);
        assertTrue("ReadOptions must contain the Dummy class as a permanent factory",
                optsPermMap.containsKey(Dummy.class));
        assertSame("ReadOptions must return the same factory instance",
                mockFactory, optsPermMap.get(Dummy.class));
    }
}
