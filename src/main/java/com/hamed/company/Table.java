package com.hamed.company;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Detached query result: column names plus rows, printable as an aligned table. */
public record Table(List<String> columns, List<List<String>> rows) {

    static Table read(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        List<String> columns = new ArrayList<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) columns.add(meta.getColumnLabel(i));
        List<List<String>> rows = new ArrayList<>();
        while (rs.next()) {
            List<String> row = new ArrayList<>();
            for (int i = 1; i <= columns.size(); i++) {
                Object value = rs.getObject(i);
                row.add(value == null ? "NULL" : value.toString());
            }
            rows.add(row);
        }
        return new Table(columns, rows);
    }

    /** All values of one column, top to bottom. */
    public List<String> column(String name) {
        int index = columns.indexOf(name);
        if (index < 0) throw new IllegalArgumentException("No column " + name);
        return rows.stream().map(row -> row.get(index)).toList();
    }

    @Override
    public String toString() {
        if (rows.isEmpty()) return "(no rows)";
        int[] widths = IntStream.range(0, columns.size())
                .map(i -> Math.max(columns.get(i).length(),
                        Collections.max(rows.stream().map(row -> row.get(i).length()).toList())))
                .toArray();
        List<String> lines = new ArrayList<>();
        lines.add(line(columns, widths));
        lines.add(IntStream.of(widths).mapToObj("-"::repeat).collect(Collectors.joining("-+-")));
        rows.forEach(row -> lines.add(line(row, widths)));
        return String.join(System.lineSeparator(), lines);
    }

    private static String line(List<String> cells, int[] widths) {
        return IntStream.range(0, widths.length)
                .mapToObj(i -> cells.get(i) + " ".repeat(widths[i] - cells.get(i).length()))
                .collect(Collectors.joining(" | ")).stripTrailing();
    }
}
