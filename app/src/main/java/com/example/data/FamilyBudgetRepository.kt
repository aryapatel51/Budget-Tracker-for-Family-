package com.example.data

import kotlinx.coroutines.flow.Flow

class FamilyBudgetRepository(private val database: AppDatabase) {
    val familyMembers: Flow<List<FamilyMember>> = database.familyMemberDao().getAllMembers()
    val allTransactions: Flow<List<Transaction>> = database.transactionDao().getAllTransactions()
    val savingGoals: Flow<List<SavingGoal>> = database.savingGoalDao().getAllGoals()
    val appAlerts: Flow<List<AppAlert>> = database.appAlertDao().getAllAlerts()
    val customCategories: Flow<List<CustomCategory>> = database.customCategoryDao().getAllCustomCategories()

    // Family Members
    suspend fun getMemberById(id: Int): FamilyMember? = database.familyMemberDao().getMemberById(id)
    suspend fun getAdminMember(): FamilyMember? = database.familyMemberDao().getAdminMember()
    suspend fun insertMember(member: FamilyMember): Long = database.familyMemberDao().insertMember(member)
    suspend fun updateMember(member: FamilyMember) = database.familyMemberDao().updateMember(member)
    suspend fun deleteMember(member: FamilyMember) {
        database.familyMemberDao().deleteMember(member)
        // Also clean up transactions for this user
        database.transactionDao().deleteTransactionsByUserId(member.id)
        // Also clean up category budgets
        database.categoryBudgetDao().deleteBudgetsByUserId(member.id)
    }

    // Transactions
    suspend fun insertTransaction(transaction: Transaction): Long = database.transactionDao().insertTransaction(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = database.transactionDao().deleteTransaction(transaction)
    fun getTransactionsByUserId(userId: Int): Flow<List<Transaction>> = database.transactionDao().getTransactionsByUserId(userId)
    fun getTransactionsForMonth(month: Int, year: Int): Flow<List<Transaction>> = database.transactionDao().getTransactionsForMonth(month, year)
    fun getTransactionsForUserAndMonth(userId: Int, month: Int, year: Int): Flow<List<Transaction>> = 
        database.transactionDao().getTransactionsForUserAndMonth(userId, month, year)

    // Goals
    suspend fun insertGoal(goal: SavingGoal): Long = database.savingGoalDao().insertGoal(goal)
    suspend fun updateGoal(goal: SavingGoal) = database.savingGoalDao().updateGoal(goal)
    suspend fun contributeToGoal(id: Int, contribution: Double) = database.savingGoalDao().contributeToGoal(id, contribution)
    suspend fun deleteGoal(goal: SavingGoal) = database.savingGoalDao().deleteGoal(goal)

    // Alerts
    suspend fun insertAlert(alert: AppAlert): Long = database.appAlertDao().insertAlert(alert)
    suspend fun clearAllAlerts() = database.appAlertDao().clearAllAlerts()

    // Custom Categories
    suspend fun insertCustomCategory(category: CustomCategory): Long = database.customCategoryDao().insertCustomCategory(category)
    suspend fun deleteCustomCategory(category: CustomCategory) = database.customCategoryDao().deleteCustomCategory(category)

    // Category Budgets
    val allBudgets: Flow<List<CategoryBudget>> = database.categoryBudgetDao().getAllBudgets()
    fun getBudgetsForUserAndMonth(userId: Int, month: Int, year: Int): Flow<List<CategoryBudget>> =
        database.categoryBudgetDao().getBudgetsForUserAndMonth(userId, month, year)

    suspend fun insertBudget(budget: CategoryBudget): Long = database.categoryBudgetDao().insertBudget(budget)
    suspend fun deleteBudgetById(id: Int) = database.categoryBudgetDao().deleteBudgetById(id)
}
