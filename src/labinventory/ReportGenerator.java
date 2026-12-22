package labinventory;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/** Writes the inventory to a CSV file that opens in Excel. */
public class ReportGenerator {
    public static void exportCsv(InventoryManager mgr, String path) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.println("ID,Name,Type,Category,Quantity,Location,Status,Assigned To,Details");
            for (Equipment e : mgr.getAll()) {
                out.println(csv(e.getId()) + "," + csv(e.getName()) + ","
                    + csv(e.getType()) + "," + csv(e.getCategory()) + ","
                    + e.getQuantity() + "," + csv(e.getLocation()) + ","
                    + csv(e.getStatus().toString()) + ","
                    + csv(e.getAssignedTo()) + ","
                    + csv(e.getDetails()));
            }
        }
    }

    /** Wraps a value in quotes so commas inside it do not break the columns. */
    private static String csv(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}