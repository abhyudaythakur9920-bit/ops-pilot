package opspilot;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** File handling: saves reports, reads them back, and writes the SLA log. */
public class ReportWriter {

    /** Saves lines into reports/<name>_<time>.txt and returns the file name. */
    public String saveReport(String name, List<String> lines) throws OpsPilotException {
        File folder = new File("reports");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File file = new File(folder, name + "_" + time + ".txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new OpsPilotException("Could not write the report file.");
        }
        return file.getPath();
    }

    /** Returns the names of all saved report files. */
    public List<String> listReports() {
        List<String> names = new ArrayList<>();
        File[] files = new File("reports").listFiles();
        if (files != null) {
            Arrays.sort(files);
            for (File f : files) {
                if (f.getName().endsWith(".txt")) names.add(f.getName());
            }
        }
        return names;
    }

    public List<String> readReport(String fileName) throws OpsPilotException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(new File("reports", fileName)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new OpsPilotException("Could not read " + fileName);
        }
        return lines;
    }

    /** Adds one line at the end of logs/sla.log. */
    public synchronized void appendLog(String message) {
        File folder = new File("logs");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("logs/sla.log", true))) {
            writer.write(LocalDateTime.now() + "  " + message);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Could not write log: " + e.getMessage());
        }
    }
}
