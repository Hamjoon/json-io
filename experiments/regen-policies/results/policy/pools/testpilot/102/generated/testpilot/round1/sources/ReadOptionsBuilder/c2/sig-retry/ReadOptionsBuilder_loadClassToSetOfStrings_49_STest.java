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
        // Build the resource path that the ReadOptionsBuilder expects (classpath location)
        String resourcePath = "com/cedarsoftware/io/ReadOptionsBuilder_loadClassToSetOfStrings_49_STest.txt";

        // Resolve the actual file location inside the test‑classes output directory
        // (this directory is on the classpath during test execution)
        File classpathRoot = new File(
                ReadOptionsBuilder_loadClassToSetOfStrings_49_STest.class
                        .getClassLoader()
                        .getResource("")
                        .toURI()
        );
        File resourceFile = new File(classpathRoot, resourcePath);
        resourceFile.getParentFile().mkdirs(); // ensure package directories exist

        // Write the test data to the resource file
        try (PrintWriter pw = new PrintWriter(new FileWriter(resourceFile))) {
            pw.println("# This is a comment and should be ignored");
            pw.println(); // blank line
            pw.println("com.cedarsoftware.io.ReadOptionsBuilder_loadClassToSetOfStrings_49_STest.Foo=alpha,beta");
            pw.println("  com.cedarsoftware.io.ReadOptionsBuilder_loadClassToSetOfStrings_49_STest.Bar = gamma , delta  ");
        }

        try {
            // Invoke the method under test using the classpath‑relative resource name
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourcePath);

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
        } finally {
            // Clean up the temporary resource file
            if (resourceFile.exists()) {
                resourceFile.delete();
            }
        }
    }
}
