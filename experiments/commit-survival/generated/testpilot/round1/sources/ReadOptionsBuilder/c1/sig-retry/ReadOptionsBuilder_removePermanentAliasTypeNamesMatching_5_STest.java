package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        // Arrange: create a builder and add two permanent alias patterns
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentAliasTypeNamesMatching(Pattern.compile("com.example.*"));
        builder.addPermanentAliasTypeNamesMatching(Pattern.compile("org.test.*"));

        // Verify that both patterns are present before removal
        Set<Pattern> beforeRemovalPatterns = builder.getPermanentAliasTypeNamesMatching();
        Set<String> beforeRemoval = beforeRemovalPatterns.stream()
                .map(Pattern::pattern)
                .collect(Collectors.toSet());

        assertThat("Both patterns should be present initially",
                beforeRemoval, containsInAnyOrder("com.example.*", "org.test.*"));

        // Act: remove one of the patterns
        builder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Assert: the removed pattern is no longer present, the other remains
        Set<Pattern> afterRemovalPatterns = builder.getPermanentAliasTypeNamesMatching();
        Set<String> afterRemoval = afterRemovalPatterns.stream()
                .map(Pattern::pattern)
                .collect(Collectors.toSet());

        assertThat("Removed pattern should no longer be present",
                afterRemoval, not(hasItem("com.example.*")));
        assertThat("The other pattern should still be present",
                afterRemoval, hasItem("org.test.*"));
        assertThat("Only one pattern should remain", afterRemoval, hasSize(1));

        // Act: attempt to remove a pattern that does not exist (should be a no‑op)
        builder.removePermanentAliasTypeNamesMatching("non.existent.*");

        // Assert: state unchanged
        Set<Pattern> afterNoOpPatterns = builder.getPermanentAliasTypeNamesMatching();
        Set<String> afterNoOp = afterNoOpPatterns.stream()
                .map(Pattern::pattern)
                .collect(Collectors.toSet());

        assertThat("State should be unchanged after removing a non‑existent pattern",
                afterNoOp, equalTo(afterRemoval));
    }
}
