package cz.mendelu.bikesharing.utils.response;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;

public class ResponseWrapperUnitTest {

    @Test
    public void testArrayResponseFactoryMapsItemsAndCount() {
        ArrayResponse<String> response = ArrayResponse.of(
                List.of(1, 2, 3),
                value -> "item-" + value
        );

        assertThat(response.getItems(), contains("item-1", "item-2", "item-3"));
        assertThat(response.getCount(), is(3));
        assertThat(response.getVersion(), is(1));
    }

    @Test
    public void testObjectResponseFactoryMapsContent() {
        ObjectResponse<String> response = ObjectResponse.of(10, value -> "item-" + value);

        assertThat(response.getContent(), is("item-10"));
        assertThat(response.getVersion(), is(1));
    }
}
