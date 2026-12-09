package unit;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.util.List;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ApiResponseParser;

/**
 * Data-driven tests for API response parsing.
 *
 * Each row supplied by a DataProvider is executed as a separate TestNG invocation.
 * Mockito keeps these tests independent of browsers and external services.
 */
public class DataDrivenApiResponseParserTest {

    @DataProvider(name = "loginStatuses")
    public Object[][] loginStatuses() {
        return new Object[][] {
            {200, 12212, 12212},
            {400, 0, 0},
            {401, 0, 0},
            {403, 0, 0},
            {500, 0, 0},
            {503, 0, 0}
        };
    }

    @Test(dataProvider = "loginStatuses")
    public void customerIdDependsOnLoginStatus(
            int statusCode, int responseCustomerId, int expectedCustomerId) {
        Response response = mock(Response.class);
        when(response.statusCode()).thenReturn(statusCode);

        if (statusCode == 200) {
            JsonPath json = mock(JsonPath.class);
            when(response.jsonPath()).thenReturn(json);
            when(json.getInt("id")).thenReturn(responseCustomerId);
        }

        assertEquals(ApiResponseParser.customerId(response), expectedCustomerId);

        if (statusCode == 200) {
            verify(response, times(1)).jsonPath();
        } else {
            verify(response, never()).jsonPath();
        }
    }

    @DataProvider(name = "accountIdLists")
    public Object[][] accountIdLists() {
        return new Object[][] {
            {List.of(), List.of()},
            {List.of(13344), List.of("13344")},
            {List.of(13344, 13455), List.of("13344", "13455")},
            {List.of(1, 22, 333, 4444), List.of("1", "22", "333", "4444")}
        };
    }

    @Test(dataProvider = "accountIdLists")
    public void accountIdsAreConvertedForDifferentResponseSizes(
            List<Integer> responseIds, List<String> expectedIds) {
        Response response = mock(Response.class);
        JsonPath json = mock(JsonPath.class);
        when(response.jsonPath()).thenReturn(json);
        // JsonPath#getList is generic; doReturn avoids Mockito's inferred List<Object> mismatch.
        doReturn(responseIds).when(json).getList("id");

        assertEquals(ApiResponseParser.accountIds(response), expectedIds);
        verify(response, times(1)).jsonPath();
        verify(json, times(1)).getList("id");
    }
}
