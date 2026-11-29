package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a temporary definition file that the builder will read.
        // ------------------------------------------------------------
        Path tempFile = Files.createTempFile("classToSet", ".txt");
        // The format expected by loadMapDefinition is "className=comma,separated,values"
        // Include a valid class, an invalid class and a class with an empty value.
        String content = ""
                + "java.lang.String=alpha,beta,gamma\n"
                + "non.existent.Class=shouldBeIgnored\n"
                + "java.lang.Integer=\n";
        Files.writeString(tempFile, content);

        // ------------------------------------------------------------
        // 2. Invoke the package‑private static method via reflection.
        // ------------------------------------------------------------
        Method loadMethod = ReadOptionsBuilder.class
                .getDeclaredMethod("loadClassToSetOfStrings", String.class);
        loadMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> result = (Map<Class<?>, Set<String>>)
                loadMethod.invoke(null, tempFile.toString());

        // ------------------------------------------------------------
        // 3. Verify that the map contains the expected entries.
        // ------------------------------------------------------------
        // a) The valid class should be present with all three values.
        assertTrue("Result should contain java.lang.String key", result.containsKey(String.class));
        Set<String> stringSet = result.get(String.class);
        assertNotNull(stringSet);
        assertEquals(3, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));
        assertTrue(stringSet.contains("gamma"));

        // b) The class with an empty value should be present with an empty set.
        assertTrue("Result should contain java.lang.Integer key", result.containsKey(Integer.class));
        Set<String> intSet = result.get(Integer.class);
        assertNotNull(intSet);
        assertTrue("Set for java.lang.Integer should be empty", intSet.isEmpty());

        // c) The non‑existent class must be ignored.
        assertFalse("Result must not contain non.existent.Class key",
                result.keySet().stream().anyMatch(c -> c.getName().equals("non.existent.Class")));

        // ------------------------------------------------------------
        // 4. Clean up the temporary file.
        // ------------------------------------------------------------
        Files.deleteIfExists(tempFile);
    }
}
