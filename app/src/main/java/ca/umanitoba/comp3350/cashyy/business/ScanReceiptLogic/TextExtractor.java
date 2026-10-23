package ca.umanitoba.comp3350.cashyy.business.ScanReceiptLogic;

import android.graphics.Rect;
import com.google.mlkit.vision.text.Text;

import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;

public class TextExtractor {

    private String processedText;

    // splits the text into lines and returns a string with respective lines being separated via "\n"
    public TextExtractor() {
    }

    public void extractText(Text scannedText) {
        processedText = "";

        List<Text.Element> allElements = new ArrayList<>();

        // gather all elements (words) and put in allElements
        for (int i = 0; i < scannedText.getTextBlocks().size(); i++) {
            Text.TextBlock block = scannedText.getTextBlocks().get(i);
            for (int j = 0; j < block.getLines().size(); j++) {
                Text.Line line = block.getLines().get(j);
                allElements.addAll(line.getElements());
            }
        }

        // throw EmptyReceiptException no text is scanned
        if (allElements.isEmpty()) {
            throw new EmptyReceiptException("No text has been found in uploaded image");
        }


        // sort elements from highest vertical position to lowest
        sortArrayVertical(allElements);

        // groups elements with similar (within 40px) vertical position
        int verticalTolerance = 10;
        List<List<Text.Element>> rows = new ArrayList<>();

        for (int i = 0; i < allElements.size(); i++) {
            Text.Element element = allElements.get(i);
            Rect rect = element.getBoundingBox();

            if (rect != null) {
                boolean addedToRow = false;
                for (int j = 0; j < rows.size() && !addedToRow; j++) {
                    List<Text.Element> row = rows.get(j);
                    Rect firstRect = row.get(0).getBoundingBox();
                    // if an element has a similar top to another they are on the same line
                    if (firstRect != null && Math.abs(rect.top - firstRect.top) <= verticalTolerance) {
                        row.add(element);
                        addedToRow = true;
                    }
                }

                // create a new row if an item does not match an existing row
                if (!addedToRow) {
                    List<Text.Element> newRow = new ArrayList<>();
                    newRow.add(element);
                    rows.add(newRow);
                }
            }
        }

        // for each row, sort elements left-to-right and build the final text line

        for (int i = 0; i < rows.size(); i++) {
            List<Text.Element> row = rows.get(i);

            sortArrayHorizontal(row);

            String rowText = "";
            for (int j = 0; j < row.size(); j++) {
                Text.Element element = row.get(j);
                rowText += element.getText() + " ";
            }

            processedText += rowText.trim() + "\n";
        }
    }

    // returns a double of the total
    public double getTotalFromScannedText(String scannedText) {
        String[] words = scannedText.split("\\s+");
        int indexOfTotal = -1;
        double total;

        // loop through array of words to identify the word "total"
        // loop through words.length - 1 to avoid detecting "total" if it is the last word
        for (int i = 0; i < words.length - 1; i++) {
            if (words[i].equalsIgnoreCase("total")) {
                indexOfTotal = i;
            }
        }

        if (indexOfTotal == -1) {
            throw new NoTotalFoundException("The word 'total' was not found");
        }
        else {
            // find price by looking at the word that proceeds "total"
            // throws a NumberFormatException if the word that proceeds "total" is not a double
            try {
                total = Double.parseDouble(words[indexOfTotal + 1].replaceAll("[^0-9.]", ""));
            } catch (NumberFormatException nfe) {
                throw new NoTotalFoundException("Total price could not be read");
            }
        }

        return total;
    }

    // returns LocalDate of the date detected on the receipt
    public LocalDate getDateFromScannedText(String scannedText) {
        String[] words = scannedText.split("\\s+");
        int indexOfDate = -1;
        String date = "NO DATE FOUND";

        for (int i = 0; i < words.length && date.equals("NO DATE FOUND"); i++) {
            String currWord = words[i].replaceAll("\\s+", "");
            // check for an 8 character string in the format "xx/yy/zz"
            if (currWord.length() == 8 && currWord.charAt(2) == '/' && currWord.charAt(5) == '/') {
                if (currWord.substring(0, 2).matches("-?\\d+") && currWord.substring(3, 5).matches("-?\\d+") && currWord.substring(6, 8).matches("-?\\d+")) {
                    date = currWord;
                }
            }
        }

        // throw a NoDateFoundException if there is no (detected) date on the receipt
        if (date.equals("NO DATE FOUND")) {
            throw new NoDateFoundException("No date was found on the receipt with format xx/yy/zz");
        }

        String formattedDate = getDateFormat(date);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");

        LocalDate localDate = LocalDate.parse(formattedDate, formatter);

        return localDate;
    }

    // helper method that adjusts the format of the date to always be DD/MM/YY
    public String getDateFormat(String unformattedDate) {
        String format = "";
        int firstPiece = Integer.parseInt(unformattedDate.substring(0, 2));
        int secondPiece = Integer.parseInt(unformattedDate.substring(3, 5));
        int year = Integer.parseInt(unformattedDate.substring(6, 8));

        int day;
        int month;

        // throw error if both the first piece and second piece are greater than 12
        if (firstPiece > 12 && secondPiece > 12) {
            throw new InvalidReceiptDateException("Invalid month or date");
        }
        // throw error if either first piece, second piece, or year is < 0
        else if (firstPiece < 0 || secondPiece < 0 || year < 0) {
            throw new InvalidReceiptDateException("Date cannot be negative");
        }
        // first piece is the day
        else if (firstPiece > 12) {
            day = firstPiece;
            month = secondPiece;
        }
        // second piece is the day
        else if (secondPiece > 12) {
            day = secondPiece;
            month = firstPiece;
        }
        // if neither piece is greater than 0, assume the first piece is the date
        else {
            day = firstPiece;
            month = secondPiece;
        }

        return String.format("%02d/%02d/%02d", day, month, year);
    }

    // helper method that sorts an array of elements by vertical positioning
    public void sortArrayVertical(List<Text.Element> unsortedArray) {
        for (int i = 0; i < unsortedArray.size() - 1; i++) {
            for (int j = i + 1; j < unsortedArray.size(); j++) {

                Text.Element e1 = unsortedArray.get(i);
                Text.Element e2 = unsortedArray.get(j);

                Rect r1 = e1.getBoundingBox();
                Rect r2 = e2.getBoundingBox();

                int top1;
                if (r1 != null) {
                    top1 = r1.top;
                } else {
                    top1 = 0;
                }

                int top2;
                if (r2 != null) {
                    top2 = r2.top;
                } else {
                    top2 = 0;
                }

                // if the earlier element is lower down than the later element, swap them
                if (top1 > top2) {
                    unsortedArray.set(i, e2);
                    unsortedArray.set(j, e1);
                }
            }
        }
    }

    // helper method that sorts elements horizontally within a row
    public void sortArrayHorizontal(List<Text.Element> row) {
        for (int i = 0; i < row.size() - 1; i++) {
            for (int j = i + 1; j < row.size(); j++) {

                Text.Element e1 = row.get(i);
                Text.Element e2 = row.get(j);

                Rect r1 = e1.getBoundingBox();
                Rect r2 = e2.getBoundingBox();

                int left1 = (r1 != null) ? r1.left : 0;
                int left2 = (r2 != null) ? r2.left : 0;

                // If the earlier element is further right than the later element, swap them
                if (left1 > left2) {
                    row.set(i, e2);
                    row.set(j, e1);
                }
            }
        }
    }

    public String getProcessedText() {
        return processedText;
    }
}