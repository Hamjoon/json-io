package com.cedarsoftware.io;

import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_48_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a temporary definition file that mimics the format expected
        //    by ReadOptionsBuilder.loadMapDefinition (one entry per line:
        //    fully‑qualified‑class-name=comma‑separated‑values)
        // -----------------------------------------------------------------
        File tempDefFile = File.createTempFile("readOptionsDef", ".txt");
        tempDefFile.deleteOnExit();

        StringBuilder sb = new StringBuilder();
        sb.append("java.lang.String=alpha,beta,gamma").append(System.lineSeparator());
        sb.append("java.util.ArrayList=one,two").append(System.lineSeparator());
        sb.append("com.nonexistent.FooBar=ignore,me").append(System.lineSeparator());

        Files.write(tempDefFile.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));

        // -----------------------------------------------------------------
        // 2) Use reflection to access the package‑private static method
        //    loadClassToSetOfStrings(String fileName)
        // -----------------------------------------------------------------
        Method method = ReadOptionsBuilder.class.getDeclaredMethod(
                "loadClassToSetOfStrings", String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> result = (Map<Class<?>, Set<String>>)
                method.invoke(null, tempDefFile.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3) Verify the resulting map
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Result map should contain exactly two valid classes", 2, result.size());

        // ---- java.lang.String -------------------------------------------------
        Class<?> stringClass = Class.forName("java.lang.String");
        assertTrue("Result should contain java.lang.String key", result.containsKey(stringClass));
        Set<String> stringSet = result.get(stringClass);
        assertNotNull(stringSet);
        assertEquals(3, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));
        assertTrue(stringSet.contains("gamma"));

        // ---- java.util.ArrayList ---------------------------------------------
        Class<?> arrayListClass = Class.forName("java.util.ArrayList");
        assertTrue("Result should contain java.util.ArrayList key", result.containsKey(arrayListClass));
        Set<String> arrayListSet = result.get(arrayListClass);
        assertNotNull(arrayListSet);
        assertEquals(2, arrayListSet.size());
        assertTrue(arrayListSet.contains("one"));
        assertTrue(arrayListSet.contains("two"));

        // ---- non‑existent class must be ignored -------------------------------
        try {
            Class<?> bogus = Class.forName("com.nonexistent.FooBar");
            // If the class somehow exists, it still must not be present.
            assertFalse("Non‑existent class should not be present in the result map",
                    result.containsKey(bogus));
        } catch (ClassNotFoundException ignored) {
            // Expected – the class truly does not exist.
        }
    }
}
