package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_members")
data class FamilyMember(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarName: String, // e.g. "father", "mother", "son", "daughter", "grandpa", "grandma"
    val pin: String, // 4 digit PIN
    val monthlySalary: Double,
    val isAdmin: Boolean = false
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userName: String, // Denormalized name for easier displays and exports
    val type: String, // "INCOME" or "EXPENSE"
    val category: String, // e.g. "Grocery", "Salary"
    val amount: Double,
    val month: Int, // 1 - 12
    val year: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "saving_goals")
data class SavingGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val month: Int,
    val year: Int
)

@Entity(tableName = "app_alerts")
data class AppAlert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val type: String, // "NEW_ENTRY", "GOAL_UPDATE", "USER_CHANGE", "NOTIFICATION"
    val userName: String = "System"
)

@Entity(tableName = "custom_categories")
data class CustomCategory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "INCOME" or "EXPENSE"
    val name: String
)

@Entity(tableName = "category_budgets")
data class CategoryBudget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val category: String,
    val limitAmount: Double,
    val month: Int,
    val year: Int
)

