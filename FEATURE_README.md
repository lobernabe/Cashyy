# READ ME FOR FEATURE USE

## Persistence Access
- make an instance of the expenseDBService
- feed it an expense with the addExpense method
- use the get expenses method to retrieve an array list of all expense in the persistence
- give it an expense in the delete expense method and it will remove that expense if a matching one is in the persistence
- do NOT give any code access to the interface, all requests made to the persistence should go through this method
- the method uses a static persistence at the moment, so just make an instance no dependency injection needed