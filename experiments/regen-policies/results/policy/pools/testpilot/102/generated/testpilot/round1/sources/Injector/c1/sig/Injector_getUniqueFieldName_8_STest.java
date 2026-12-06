package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Arrange
        Injector injector = new Injector();

        // Act
        String first = injector.getUniqueFieldName();
        String second = injector.getUniqueFieldName();

        // Assert – basic sanity
        assertNotNull("First generated name should not be null", first);
        assertNotNull("Second generated name should not be null", second);
        assertThat("First generated name should not be empty", first, Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat("Second generated name should not be empty", second, Matchers.not(Matchers.isEmptyOrNullString()));
        assertNotEquals("Two successive calls must produce different names", first, second);

        // Assert – numeric suffix increments by exactly one
        int firstNum = extractTrailingNumber(first);
        int secondNum = extractTrailingNumber(second);
        assertEquals("Numeric suffix should increment by one", firstNum + 1, secondNum);
    }

    /**
     * Extracts the trailing integer from a string. If no trailing digits are found,
     * returns -1 (which will cause the test to fail).
     */
    private static int extractTrailingNumber(String s) {
        Pattern p = Pattern.compile("(\\d+)$");
        Matcher m = p.matcher(s);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        fail("Generated field name does not end with a numeric suffix: " + s);
        return -1; // unreachable
    }
}
