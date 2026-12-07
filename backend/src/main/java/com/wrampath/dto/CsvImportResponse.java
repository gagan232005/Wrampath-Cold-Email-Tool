package com.wrampath.dto;

import java.util.List;

public class CsvImportResponse {
    private int totalRows;
    private int importedStartups;
    private int skippedDuplicates;
    private List<String> errors;

    public CsvImportResponse(int totalRows, int importedStartups, int skippedDuplicates, List<String> errors) {
        this.totalRows = totalRows;
        this.importedStartups = importedStartups;
        this.skippedDuplicates = skippedDuplicates;
        this.errors = errors;
    }

    public int getTotalRows() { return totalRows; }
    public int getImportedStartups() { return importedStartups; }
    public int getSkippedDuplicates() { return skippedDuplicates; }
    public List<String> getErrors() { return errors; }
}
