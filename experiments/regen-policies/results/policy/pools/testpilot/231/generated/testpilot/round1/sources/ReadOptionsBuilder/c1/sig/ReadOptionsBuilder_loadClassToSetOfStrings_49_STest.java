package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Create a temporary file that mimics the expected format:
        //   fully.qualified.ClassName=comma,separated,values
        File temp = File.createTempFile("classMap", ".txt");
        temp.deleteOnExit();

        try (PrintWriter pw = new PrintWriter(new FileWriter(temp))) {
            pw.println("java.lang.String=toString, hashCode");
            pw.println("java.util.ArrayList=add,remove");
            pw.println();                     // blank line should be ignored
            pw.println("# comment line");    // comment line should be ignored
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // Verify the map is populated correctly
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify entries for java.lang.String
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry must exist", stringSet);
        assertThat("String entry values", stringSet, Matchers.containsInAnyOrder("toString", "hashCode"));

        // Verify entries for java.util.ArrayList
        Set<String> listSet = result.get(java.util.ArrayList.class);
        assertNotNull("ArrayList class entry must exist", listSet);
        assertThat("ArrayList entry values", listSet, Matchers.containsInAnyOrder("add", "remove"));
    }
}
