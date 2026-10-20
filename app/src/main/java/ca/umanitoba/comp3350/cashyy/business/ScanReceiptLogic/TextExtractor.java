package ca.umanitoba.comp3350.cashyy.business.ScanReceiptLogic;

import android.graphics.Rect;
import com.google.mlkit.vision.text.Text;

import java.util.ArrayList;
import java.util.List;

public class TextExtractor {

    public TextExtractor() {
    }

    //todo: detect the first time it finds "total" in its own element and take that as the total
    //todo: rename branch

    public String showScannedText(Text scannedText) {
        List<Text.Element> allElements = new ArrayList<>();

        // gather all elements (words) and put in allElements
        for (int i = 0; i < scannedText.getTextBlocks().size(); i++) {
            Text.TextBlock block = scannedText.getTextBlocks().get(i);
            for (int j = 0; j < block.getLines().size(); j++) {
                Text.Line line = block.getLines().get(j);
                allElements.addAll(line.getElements());
            }
        }

        if (allElements.isEmpty()) {
            // TODO: fix to not have multiple return statements
            return "";
        }

        // sort elements from highest vertical position to lowest
        sortArray(allElements);

        // groups elements with similar (within 40px) vertical position
        int verticalTolerance = 40;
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

        // 4. For each row, sort elements left-to-right and build the final text line
        String finalOutput = "";

        for(int i = 0; i < rows.size(); i++) {
            List<Text.Element> row = rows.get(i);

            sortArray(row);

            String rowText = "";
            for (int j = 0; j < row.size(); j++) {
                Text.Element element = row.get(j);
                rowText += element.getText() + " ";
            }

            finalOutput += rowText.trim() + "\n";
        }

        return finalOutput.toString();
    }

    // sorts an array of elements by vertical positioning
    public void sortArray(List<Text.Element> unsortedArray) {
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

                // If the earlier element is lower down than the later element, swap them
                if (top1 > top2) {
                    unsortedArray.set(i, e2);
                    unsortedArray.set(j, e1);
                }
            }
        }
    }

    // test usage
    public String getElementsOnly(Text scannedText) {
        List<Text.Element> allElements = new ArrayList<>();
        String finalOutput = "";

        for (int i = 0; i < scannedText.getTextBlocks().size(); i++) {
            Text.TextBlock block = scannedText.getTextBlocks().get(i);
            for (int j = 0; j < block.getLines().size(); j++) {
                Text.Line line = block.getLines().get(j);
                for (int k = 0; k < line.getElements().size(); k++) {
                    Text.Element element = line.getElements().get(k);

                    finalOutput += element.getText() + "\n";
                }
            }
        }

        return finalOutput;
    }
}