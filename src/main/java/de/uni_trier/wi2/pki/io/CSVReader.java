package de.uni_trier.wi2.pki.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;

/**
 * Is used to read in CSV files.
 */
public class CSVReader {

    /**
     * Read a CSV file and return a list of string arrays.
     *
     * @param relativePath the path where the CSV file is located (has to be relative path!)
     * @param delimiter    the delimiter symbol which is used in the CSV
     * @param ignoreHeader A boolean that indicates whether to ignore the header line or not, i.e., whether to include the first line into the list or not
     * @return A list that contains string arrays. Each string array stands for one parsed line of the CSV file
     * @throws IOException if something goes wrong. Exception should be handled at the calling function.
     */
    public static List<String[]> readCsvToArray(String relativePath, String delimiter, boolean ignoreHeader) throws IOException {
        List<String[]> parsedLines = new ArrayList<>();
        Path csvPath = Path.of(relativePath);

        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            String currentLine;
            boolean skipLine = ignoreHeader;

            while ((currentLine = reader.readLine()) != null) {
                if (skipLine) {
                    skipLine = false;
                    continue;
                }

                String[] columns = currentLine.split(java.util.regex.Pattern.quote(delimiter), -1);
                parsedLines.add(columns);
            }
        }

        return parsedLines;

    }
}
