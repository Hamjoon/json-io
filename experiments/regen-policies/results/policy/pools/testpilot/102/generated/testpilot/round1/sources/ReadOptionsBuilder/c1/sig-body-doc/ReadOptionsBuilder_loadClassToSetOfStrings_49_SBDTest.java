package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary definition file.
        //    The format expected by ReadOptionsBuilder.loadClassToSetOfStrings
        //    (and its helper loadMapDefinition) is a simple properties‑style
        //    file where each line is:
        //          fully.qualified.ClassName=comma,separated,field,names
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("readOptions", ".txt");
        try {
            String content = ""
                    + "java.lang.String=length,substring\n"
                    + "non.existent.Class=foo,bar\n"
                    + "java.util.List=add,remove,clear\n";
            Files.writeString(tempFile, content);

            // -----------------------------------------------------------------
            // 2. Invoke the method under test.
            // -----------------------------------------------------------------
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

            // -----------------------------------------------------------------
            // 3. Verify that valid classes are present with the correct sets.
            // -----------------------------------------------------------------
            assertTrue("Result should contain java.lang.String entry", result.containsKey(String.class));
            assertTrue("Result should contain java.util.List entry", result.containsKey(java.util.List.class));

            Set<String> stringSet = result.get(String.class);
            assertEquals("String set size", 2, stringSet.size());
            assertTrue(stringSet.contains("length"));
            assertTrue(stringSet.contains("substring"));

            Set<String> listSet = result.get(java.util.List.class);
            assertEquals("List set size", 3, listSet.size());
            assertTrue(listSet.contains("add"));
            assertTrue(listSet.contains("remove"));
            assertTrue(listSet.contains("clear"));

            // -----------------------------------------------------------------
            // 4. Verify that an unknown class name is ignored (no entry created).
            // -----------------------------------------------------------------
            // The map must not contain a key for the non‑existent class.
            // Since we cannot obtain a Class object for it, we simply ensure the
            // map size equals the number of successfully loaded classes (2).
            assertEquals("Map should contain exactly two entries", 2, result.size());

        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
