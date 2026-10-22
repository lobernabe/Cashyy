# README for future use

### Usage
1. Open "Scan Receipt to add Exepense"
2. Click "Upload an image of your receipt" button
3. If a receipt is successfully detected, it will extract the total spent and the date of the receipt
4. Manually input the merchant, category, and notes for the expense on the popup screen
5. Click "Save Expense" and see the new expense on the "View All Expenses" button on the homescreen
6. If a receipt is not detected, a popup screen will show up indicating the issue with the uploaded image

### Technical Architecture
- "ScanReceiptActivity" file in presentation package contains the activity file for this feature
- Utilizes "activity_scan_receipt.xml" and "popup_add_expense.xml" for drawing the screen
- Utilizes "TextExtractor" class in business package to perform business logic on scanning the receipts
- Sends extracted Expense object to DB via ExpenseDBService