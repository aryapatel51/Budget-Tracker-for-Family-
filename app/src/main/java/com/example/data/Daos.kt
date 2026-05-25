package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyMemberDao {
    @Query("SELECT * FROM family_members")
    fun getAllMembers(): Flow<List<FamilyMember>>

    @Query("SELECT * FROM family_members WHERE id = :id")
    suspend fun getMemberById(id: Int): FamilyMember?

    @Query("SELECT * FROM family_members WHERE isAdmin = 1 LIMIT 1")
    suspend fun getAdminMember(): FamilyMember?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMember): Long

    @Update
    suspend fun updateMember(member: FamilyMember)

    @Delete
    suspend fun deleteMember(member: FamilyMember)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactionsByUserId(userId: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE month = :month AND year = :year ORDER BY timestamp DESC")
    fun getTransactionsForMonth(month: Int, year: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND month = :month AND year = :year ORDER BY timestamp DESC")
    fun getTransactionsForUserAndMonth(userId: Int, month: Int, year: Int): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE userId = :userId")
    suspend fun deleteTransactionsByUserId(userId: Int)
}

@Dao
interface SavingGoalDao {
    @Query("SELECT * FROM saving_goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<SavingGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingGoal): Long

    @Update
    suspend fun updateGoal(goal: SavingGoal)

    @Query("UPDATE saving_goals SET currentAmount = currentAmount + :contribution WHERE id = :id")
    suspend fun contributeToGoal(id: Int, contribution: Double)

    @Delete
    suspend fun deleteGoal(goal: SavingGoal)
}

@Dao
interface AppAlertDao {
    @Query("SELECT * FROM app_alerts ORDER BY timestamp DESC LIMIT 50")
    fun getAllAlerts(): Flow<List<AppAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AppAlert): Long

    @Query("DELETE FROM app_alerts")
    suspend fun clearAllAlerts()
}

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories")
    fun getAllCustomCategories(): Flow<List<CustomCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomCategory(category: CustomCategory): Long

    @Delete
    suspend fun deleteCustomCategory(category: CustomCategory)
}

@Dao
interface CategoryBudgetDao {
    @Query("SELECT * FROM category_budgets")
    fun getAllBudgets(): Flow<List<CategoryBudget>>

    @Query("SELECT * FROM category_budgets WHERE userId = :userId AND month = :month AND year = :year")
    fun getBudgetsForUserAndMonth(userId: Int, month: Int, year: Int): Flow<List<CategoryBudget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: CategoryBudget): Long

    @Query("DELETE FROM category_budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: Int)

    @Query("DELETE FROM category_budgets WHERE userId = :userId")
    suspend fun deleteBudgetsByUserId(userId: Int)
}

