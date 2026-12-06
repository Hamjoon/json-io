package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.PrintWriter;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Create a temporary file that mimics the expected format:
        // each line: fully.qualified.ClassName=comma, separated, values
        File temp = File.createTempFile("readoptions", ".txt");
        temp.deleteOnExit();

        try (PrintWriter out = new PrintWriter(temp)) {
            out.println("java.lang.String=alpha,beta,gamma");
            out.println("java.util.List=one,two");
            out.println("# a comment line that should be ignored");
            out.println("   "); // blank line
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // Verify that both classes are present
        assertEquals("Map should contain exactly 2 entries", 2, result.size());

        // Verify the Set for java.lang.String
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry should not be null", stringSet);
        assertEquals("String set should contain 3 elements", 3, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));
        assertTrue(stringSet.contains("gamma"));

        // Verify the Set for java.util.List
        Set<String> listSet = result.get(java.util.List.class);
        assertNotNull("List class entry should not be null", listSet);
        assertEquals("List set should contain 2 elements", 2, listSet.size());
        assertTrue(listSet.contains("one"));
        assertTrue(listSet.contains("two"));
    }
}
