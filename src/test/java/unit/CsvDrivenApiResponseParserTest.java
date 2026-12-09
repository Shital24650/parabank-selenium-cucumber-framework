package unit;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ApiResponseParser;

/** CSV-backed TestNG providers; each row is an independent deterministic test. */
public class CsvDrivenApiResponseParserTest {
    private static final String DATASET = "/data/phase-20-api-response-cases.csv";

    @DataProvider(name = "loginStatusCases")
    public Object[][] loginStatusCases() throws IOException { return readCases("login"); }

    @DataProvider(name = "accountListCases")
    public Object[][] accountListCases() throws IOException { return readCases("accounts"); }

    private Object[][] readCases(String kind) throws IOException {
        try (InputStream stream = getClass().getResourceAsStream(DATASET)) {
            if (stream == null) throw new IOException("Missing dataset: " + DATASET);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String header = reader.readLine();
                if (header == null || !header.startsWith("kind,case_id,")) throw new IOException("Invalid CSV header");
                List<Object[]> rows = reader.lines().filter(line -> !line.isBlank())
                    .map(line -> line.split(",", -1)).filter(c -> c.length == 7 && kind.equals(c[0]))
                    .map(c -> kind.equals("login")
                        ? new Object[]{c[1], Integer.parseInt(c[2]), Integer.parseInt(c[3]), Integer.parseInt(c[4])}
                        : new Object[]{c[1], c[5], c[6]})
                    .collect(Collectors.toList());
                if (rows.isEmpty()) throw new IOException("No rows for dataset type: " + kind);
                return rows.toArray(new Object[0][]);
            }
        }
    }

    @Test(dataProvider = "loginStatusCases")
    public void customerIdMatchesCsvExpectation(String caseId, int status, int responseId, int expectedId) {
        Response response = mock(Response.class);
        when(response.statusCode()).thenReturn(status);
        if (status == 200) {
            JsonPath json = mock(JsonPath.class);
            when(response.jsonPath()).thenReturn(json);
            when(json.getInt("id")).thenReturn(responseId);
        }
        assertEquals(ApiResponseParser.customerId(response), expectedId, "Dataset case: " + caseId);
        if (status == 200) verify(response, times(1)).jsonPath();
        else verify(response, never()).jsonPath();
    }

    @Test(dataProvider = "accountListCases")
    public void accountIdsMatchCsvExpectation(String caseId, String responseIds, String expectedIds) {
        Response response = mock(Response.class);
        JsonPath json = mock(JsonPath.class);
        when(response.jsonPath()).thenReturn(json);
        List<Integer> ids = responseIds.isBlank() ? List.of()
            : Arrays.stream(responseIds.split(";")).map(Integer::valueOf).collect(Collectors.toList());
        List<String> expected = expectedIds.isBlank() ? List.of() : Arrays.asList(expectedIds.split(";"));
        doReturn(ids).when(json).getList("id");
        assertEquals(ApiResponseParser.accountIds(response), expected, "Dataset case: " + caseId);
        verify(json, times(1)).getList("id");
    }

    @Test
    public void nullAccountIdListIsHandledAsEmptyList() {
        Response response = mock(Response.class);
        JsonPath json = mock(JsonPath.class);
        when(response.jsonPath()).thenReturn(json);
        doReturn(null).when(json).getList("id");
        assertEquals(ApiResponseParser.accountIds(response), List.of());
    }
}
