package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#removeLeadingAndTrailingQuotes(String)}.
 */
public class MetaUtils_removeLeadingAndTrailingQuotes_26_STest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should throw NullPointerException (current implementation does not handle null)
        assertThrows(NullPointerException.class,
                () -> MetaUtils.removeLeadingAndTrailingQuotes(null));

        // empty string stays empty
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes(""), Matchers.equalTo(""));

        // No surrounding quotes – string unchanged
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes("hello"), Matchers.equalTo("hello"));

        // Only leading quote – removed
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes("\"hello"), Matchers.equalTo("hello"));

        // Only trailing quote – removed
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes("hello\""), Matchers.equalTo("hello"));

        // Both leading and trailing quotes – both removed
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""), Matchers.equalTo("hello"));

        // Multiple leading/trailing quotes – only the outermost pair removed
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes("\"\"hello\"\""), Matchers.equalTo("\"hello\""));

        // Quotes inside the string are preserved
        assertThat(MetaUtils.removeLeadingAndTrailingQuotes("\"he\"llo\""), Matchers.equalTo("he\"llo"));
    }
}
