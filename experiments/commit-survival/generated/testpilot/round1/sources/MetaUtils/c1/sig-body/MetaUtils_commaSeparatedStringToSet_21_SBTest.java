package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;

public class MetaUtils_commaSeparatedStringToSet_21_SBTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Input with spaces, duplicates and a trailing comma (produces an empty element)
        String input = " apple, banana ,apple,  cherry , ";
        Set<String> result = MetaUtils.commaSeparatedStringToSet(input);

        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "cherry", ""));
        assertEquals("The set should contain trimmed, unique values and an empty string for the trailing comma", expected, result);

        // Verify that an empty string yields a set containing a single empty element
        Set<String> emptyResult = MetaUtils.commaSeparatedStringToSet("");
        assertEquals("Empty input should produce a set with one empty string", Collections.singleton(""), emptyResult);

        // Verify a single value without commas
        Set<String> singleResult = MetaUtils.commaSeparatedStringToSet("single");
        assertEquals("Single token input should produce a set with that token", Collections.singleton("single"), singleResult);
    }
}
