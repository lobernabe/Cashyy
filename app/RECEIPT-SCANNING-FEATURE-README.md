# README for future use

### Usage
1. Open "Scan Receipt to add Exepense"
2. Click "Upload an image of your receipt" button
3. If a receipt is successfully detected, it will extract the total spent and the date of the receipt
4. Manually input the merchant, category, and notes for the expense on the popup screen
5. Click "Save Expense" and see the new expense on the "View All Expenses" button on the homescreen
6. If a receipt is not detected, a popup screen will show up indicating the issue with the uploaded image

### Testing
1. Locate the drawble folder within the file structure of the project "app\src\main\res\drawable"
2. The drawble folder contains an example of a valid receipt and another image that can be used to test the receipt scanning feature
3. To upload the images to the emulator, do the following steps:
4. - Open the files app within the emulator
5. - Drag and drop the receipt or not-receipt image into the files screen
6. - Click on the images that appear
7. - Click share and "Upload to Google Photos"
8. - There will be a popup saying "must sign in". Just press ok, it will take you back to the previous screen
9. - The images will be in google photos and accessible when the "upload image" button is clicked on the app

### Technical Architecture
- "ScanReceiptActivity" file in presentation package contains the activity file for this feature
- Utilizes "activity_scan_receipt.xml" and "popup_add_expense.xml" for drawing the screen
- Utilizes "TextExtractor" class in business package to perform business logic on scanning the receipts
- Sends extracted Expense object to DB via ManualExpenseService