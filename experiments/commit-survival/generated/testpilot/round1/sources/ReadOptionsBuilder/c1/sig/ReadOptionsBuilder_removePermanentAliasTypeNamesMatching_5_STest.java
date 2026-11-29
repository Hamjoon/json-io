package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        // Arrange: create a builder and add two permanent alias patterns
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentAliasTypeNamesMatching("com.example.*");
        builder.addPermanentAliasTypeNamesMatching("org.test.*");

        // Verify that both patterns are present before removal
        Set<String> beforeRemoval = builder.getPermanentAliasTypeNamesMatching();
        assertThat("Both patterns should be present initially",
                beforeRemoval, containsInAnyOrder("com.example.*", "org.test.*"));

        // Act: remove one of the patterns
        builder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Assert: the removed pattern is no longer present, the other remains
        Set<String> afterRemoval = builder.getPermanentAliasTypeNamesMatching();
        assertThat("Removed pattern should no longer be present",
                afterRemoval, not(hasItem("com.example.*")));
        assertThat("The other pattern should still be present",
                afterRemoval, hasItem("org.test.*"));
        assertThat("Only one pattern should remain", afterRemoval, hasSize(1));

        // Act: attempt to remove a pattern that does not exist (should be a no‑op)
        builder.removePermanentAliasTypeNamesMatching("non.existent.*");

        // Assert: state unchanged
        Set<String> afterNoOp = builder.getPermanentAliasTypeNamesMatching();
        assertThat("State should be unchanged after removing a non‑existent pattern",
                afterNoOp, equalTo(afterRemoval));
    }
}
