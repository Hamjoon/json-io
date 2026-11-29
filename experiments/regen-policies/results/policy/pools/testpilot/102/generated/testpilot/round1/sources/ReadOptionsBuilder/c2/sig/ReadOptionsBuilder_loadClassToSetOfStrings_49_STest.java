package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_STest {

    // Dummy classes used for the test – they must be loadable via Class.forName
    public static class Foo {}
    public static class Bar {}

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Create a temporary file with the expected format
        File temp = File.createTempFile("readoptions", ".txt");
        temp.deleteOnExit();

        try (PrintWriter pw = new PrintWriter(new FileWriter(temp))) {
            pw.println("# This is a comment and should be ignored");
            pw.println(); // blank line
            pw.println("com.cedarsoftware.io.ReadOptionsBuilder_loadClassToSetOfStrings_49_STest.Foo=alpha,beta");
            pw.println("  com.cedarsoftware.io.ReadOptionsBuilder_loadClassToSetOfStrings_49_STest.Bar = gamma , delta  ");
        }

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

        // Verify that both classes are present
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify Foo entry
        Set<String> fooSet = result.get(Foo.class);
        assertNotNull("Foo entry should not be null", fooSet);
        assertThat(fooSet, org.hamcrest.Matchers.containsInAnyOrder("alpha", "beta"));

        // Verify Bar entry
        Set<String> barSet = result.get(Bar.class);
        assertNotNull("Bar entry should not be null", barSet);
        assertThat(barSet, org.hamcrest.Matchers.containsInAnyOrder("gamma", "delta"));
    }
}
