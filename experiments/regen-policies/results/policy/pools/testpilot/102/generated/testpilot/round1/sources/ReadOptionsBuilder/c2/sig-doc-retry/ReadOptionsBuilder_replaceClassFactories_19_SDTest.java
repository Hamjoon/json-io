package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build an initial ReadOptionsBuilder with a known factory mapping
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(Throwable.class, new ThrowableFactory());

        // Locate the internal map that holds the class factories.
        // The field name may differ between library versions, so we try the
        // documented name first and fall back to the first Map‑typed field we find.
        Field factoriesField;
        try {
            factoriesField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        } catch (NoSuchFieldException e) {
            factoriesField = null;
            for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    factoriesField = f;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate the internal class‑factory map field", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> initialMap =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(builder);
        assertNotNull("Initial factories map should not be null", initialMap);
        assertEquals("Initial map should contain exactly one entry", 1, initialMap.size());
        assertTrue("Initial map should contain Throwable.class key",
                initialMap.containsKey(Throwable.class));
        assertTrue("Initial map should contain a ThrowableFactory instance",
                initialMap.get(Throwable.class) instanceof ThrowableFactory);

        // -----------------------------------------------------------------
        // 2. Prepare a new factories map to replace the existing one
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> replacement = new HashMap<>();
        replacement.put(Enum.class, new EnumClassFactory());

        // -----------------------------------------------------------------
        // 3. Invoke replaceClassFactories and verify the internal state
        // -----------------------------------------------------------------
        builder.replaceClassFactories(replacement);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> afterReplaceMap =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(builder);

        assertNotNull("Factories map after replace should not be null", afterReplaceMap);
        assertEquals("Factories map after replace should contain exactly one entry", 1, afterReplaceMap.size());
        assertTrue("Factories map after replace should contain Enum.class key",
                afterReplaceMap.containsKey(Enum.class));
        assertTrue("Factories map after replace should contain an EnumClassFactory instance",
                afterReplaceMap.get(Enum.class) instanceof EnumClassFactory);
        assertFalse("Factories map after replace should no longer contain Throwable.class key",
                afterReplaceMap.containsKey(Throwable.class));
    }
}
