package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_SBTest {

    @Test
    public void testLoadBaseAliasMappings() throws IOException {
        // ------------------------------------------------------------
        // 1. Prepare a temporary alias definition file: config/aliases.txt
        // ------------------------------------------------------------
        File configDir = new File("config");
        if (!configDir.exists()) {
            assertTrue("Failed to create config directory", configDir.mkdir());
        }
        File aliasFile = new File(configDir, "aliases.txt");
        try (FileWriter writer = new FileWriter(aliasFile)) {
            // map java.lang.String to alias "Str"
            writer.write("java.lang.String=Str\n");
        }

        // ------------------------------------------------------------
        // 2. Capture the calls made by the AliasApplier
        // ------------------------------------------------------------
        Map<Class<?>, String> applied = new HashMap<>();
        AliasApplier applier = (clazz, alias) -> applied.put(clazz, alias);

        // ------------------------------------------------------------
        // 3. Invoke the method under test
        // ------------------------------------------------------------
        ReadOptionsBuilder.loadBaseAliasMappings(applier);

        // ------------------------------------------------------------
        // 4. Verify that the base class alias is correct
        // ------------------------------------------------------------
        Class<?> base = String.class;
        assertEquals("Str", applied.get(base));

        // ------------------------------------------------------------
        // 5. Verify that array variants have been registered.
        //    We only need to ensure that an alias was generated and that it
        //    contains the base alias (the exact format may vary between
        //    library versions).
        // ------------------------------------------------------------
        Class<?> arr1 = Array.newInstance(base, 0).getClass();   // String[]
        Class<?> arr2 = Array.newInstance(arr1, 0).getClass();   // String[][]
        Class<?> arr3 = Array.newInstance(arr2, 0).getClass();   // String[][][]

        assertNotNull("Alias for String[] should be registered", applied.get(arr1));
        assertNotNull("Alias for String[][] should be registered", applied.get(arr2));
        assertNotNull("Alias for String[][][] should be registered", applied.get(arr3));

        // All generated aliases should contain the base alias "Str"
        assertTrue(applied.get(arr1).contains("Str"));
        assertTrue(applied.get(arr2).contains("Str"));
        assertTrue(applied.get(arr3).contains("Str"));

        // ------------------------------------------------------------
        // 6. Clean up the temporary file
        // ------------------------------------------------------------
        assertTrue("Failed to delete alias file", aliasFile.delete());
        assertTrue("Failed to delete config directory", configDir.delete());
    }
}
