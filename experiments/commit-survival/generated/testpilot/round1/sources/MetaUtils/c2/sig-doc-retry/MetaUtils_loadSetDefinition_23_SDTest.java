package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_23_SDTest {

    @Test
    public void testLoadSetDefinition() throws IOException, URISyntaxException {
        /*
         * MetaUtils.loadSetDefinition(String) expects the supplied string to be a
         * *resource* name that can be found on the class‑path (it uses
         * ClassLoader.getResourceAsStream).  The original test created a temporary
         * file on the file system and passed its absolute path, which caused the
         * method to throw a JsonIoException complaining that the file should be in
         * the resources folder.
         *
         * To make the test pass we create the temporary file **inside the test
         * class‑path** – i.e. in the same package directory that ends up under
         * target/test-classes at runtime.  The file is written to that location,
         * then we call loadSetDefinition with the fully‑qualified resource name
         * (package path + file name).  After the test the file is deleted.
         */

        // Determine the directory that corresponds to this package on the class‑path
        File packageDir = new File(
                MetaUtils_loadSetDefinition_23_SDTest.class
                        .getResource(".")
                        .toURI());

        // Create the resource file inside that directory
        File resourceFile = new File(packageDir, "setDef.txt");
        resourceFile.deleteOnExit();

        // Write the test data (comments, blanks, duplicates, normal values)
        try (FileWriter writer = new FileWriter(resourceFile)) {
            writer.write("# This is a comment line and should be ignored\n");
            writer.write("value1\n");
            writer.write("\n");                     // blank line – should be ignored
            writer.write("value2\n");
            writer.write("value2\n");               // duplicate – set should keep only one
            writer.write("# Another comment\n");
            writer.write("value3\n");
            writer.write("   \n");                 // line with only whitespace – ignored
        }

        // Build the resource name expected by MetaUtils (package path + file name)
        String resourceName = "com/cedarsoftware/io/setDef.txt";

        // Invoke the method under test
        Set<String> result = MetaUtils.loadSetDefinition(resourceName);

        // Build the expected set
        Set<String> expected = new HashSet<>();
        expected.add("value1");
        expected.add("value2");
        expected.add("value3");

        // Verify the result matches expectations
        assertEquals(
                "The loaded set should contain exactly the non‑comment, non‑blank lines without duplicates",
                expected,
                result);
    }
}
