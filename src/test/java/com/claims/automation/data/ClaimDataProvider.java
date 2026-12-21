package com.claims.automation.data;

import org.testng.annotations.DataProvider;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public class ClaimDataProvider {
    @DataProvider(name = "claimCases", parallel = true)
    public static Object[][] claimCases() {
        String resourceName = "test-data/claim-cases.csv";
        InputStream input = ClaimDataProvider.class.getClassLoader().getResourceAsStream(resourceName);
        if (input == null) {
            throw new IllegalStateException(resourceName + " was not found on the test classpath.");
        }

        List<Object[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] columns = line.split(",", -1);
                if (columns.length != 7) {
                    throw new IllegalStateException("Invalid claim CSV row: " + line);
                }
                String uploadPath = columns[6].isBlank() ? "" : columns[6];
                rows.add(new Object[]{
                        columns[0],
                        columns[1],
                        columns[2],
                        columns[3],
                        new BigDecimal(columns[4]),
                        columns[5],
                        uploadPath
                });
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read " + resourceName + ".", exception);
        }
        return rows.toArray(new Object[0][]);
    }

    public static Path supportingDocument(String resourceRelativePath) {
        try {
            var resource = ClaimDataProvider.class.getClassLoader().getResource(resourceRelativePath);
            if (resource == null) {
                throw new IllegalStateException("Test upload file was not found: " + resourceRelativePath);
            }
            return Path.of(resource.toURI());
        } catch (URISyntaxException exception) {
            throw new IllegalStateException("Unable to resolve test upload file: " + resourceRelativePath, exception);
        }
    }
}
