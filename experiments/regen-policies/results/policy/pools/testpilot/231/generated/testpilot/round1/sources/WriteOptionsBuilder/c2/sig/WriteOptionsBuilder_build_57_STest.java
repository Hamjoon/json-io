package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit test for {@link WriteOptionsBuilder#build()}.
 *
 * The test verifies that the builder correctly propagates the objects supplied via its
 * configuration methods into the resulting {@link WriteOptions} instance.
 */
public class WriteOptionsBuilder_build_57_STest {

    @Test
    public void testBuild() {
        // ----- Arrange -------------------------------------------------------
        // Create mocks for the components that can be injected into the builder.
        AccessorFactory mockAccessorFactory = Mockito.mock(AccessorFactory.class);
        FieldFilter mockFieldFilter = Mockito.mock(FieldFilter.class);
        MethodFilter mockMethodFilter = Mockito.mock(MethodFilter.class);

        // ----- Act -----------------------------------------------------------
        // Configure the builder with the mocks and build the WriteOptions object.
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .withAccessorFactory(mockAccessorFactory)
                .withFieldFilter(mockFieldFilter)
                .withMethodFilter(mockMethodFilter);

        WriteOptions options = builder.build();

        // ----- Assert --------------------------------------------------------
        // The resulting WriteOptions must contain the exact instances supplied.
        assertThat("WriteOptions should not be null", options, notNullValue());

        assertThat("AccessorFactory should be the one supplied to the builder",
                options.getAccessorFactory(), sameInstance(mockAccessorFactory));

        assertThat("FieldFilter should be the one supplied to the builder",
                options.getFieldFilter(), sameInstance(mockFieldFilter));

        assertThat("MethodFilter should be the one supplied to the builder",
                options.getMethodFilter(), sameInstance(mockMethodFilter));

        // Verify that unrelated options retain their defaults (null or zero).
        assertThat("Indent should be null by default", options.getIndent(), nullValue());
        assertThat("Version should be the default (0)", options.getVersion(), equalTo(0));
    }
}
