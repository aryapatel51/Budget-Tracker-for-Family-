package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppScreen {
    SETUP_WIZARD,
    LOCK_SCREEN,
    HOME,
    ADD,
    CHARTS,
    HISTORY,
    GOALS,
    ADMIN,
    ALERTS,
    BUDGET
}

class FamilyBudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FamilyBudgetRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = FamilyBudgetRepository(database)
        checkSetupStatus()
    }

    // Static Category Presets
    val defaultExpenseCategories = listOf(
        "House Rent", "Vegetables", "Grocery", "Milk",
        "Travel (Petrol)", "Travel (Metro/Bus)", "Investment (SIP)",
        "Investment (Stock)", "Electricity Bill", "Water Bill",
        "Mobile Bill", "Life Insurance"
    )
    val defaultIncomeCategories = listOf(
        "Salary", "Business", "Investments", "Others"
    )

    // Raw Room Flows
    val familyMembers = repository.familyMembers
    val allTransactions = repository.allTransactions
    val savingGoals = repository.savingGoals
    val appAlerts = repository.appAlerts
    val customCategories = repository.customCategories
    val allBudgets = repository.allBudgets

    // Navigation and Session States
    private val _currentScreen = MutableStateFlow(AppScreen.LOCK_SCREEN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen

    private val _isSetupCompleted = MutableStateFlow(false)
    val isSetupCompleted: StateFlow<Boolean> = _isSetupCompleted

    // Logged in member
    private val _loggedInMember = MutableStateFlow<FamilyMember?>(null)
    val loggedInMember: StateFlow<FamilyMember?> = _loggedInMember

    // View Member Override (When Admin runs in Super User mode to inspect another user's details)
    private val _viewingMemberOverride = MutableStateFlow<FamilyMember?>(null)
    val viewingMemberOverride: StateFlow<FamilyMember?> = _viewingMemberOverride

    // Active member whose data is shown in Home/Add/History (LoggedInMember OR the Override)
    val activeMember: StateFlow<FamilyMember?> = combine(_loggedInMember, _viewingMemberOverride) { logged, override ->
        override ?: logged
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Admin Super User mode status
    private val _isSuperUserMode = MutableStateFlow(false)
    val isSuperUserMode: StateFlow<Boolean> = _isSuperUserMode

    // Wizard and temporary inputs
    private val _setupStep = MutableStateFlow(1)
    val setupStep: StateFlow<Int> = _setupStep

    val wizardName = MutableStateFlow("")
    val wizardAvatar = MutableStateFlow("Father")
    val wizardIncome = MutableStateFlow("")
    val wizardPin = MutableStateFlow("")

    // Month & Year filtering
    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1) // 1-indexed
    val selectedMonth: StateFlow<Int> = _selectedMonth

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear

    // Reactive category budgets flow filtered for active member, selected month, and selected year
    val activeMemberBudgets: StateFlow<List<CategoryBudget>> = combine(
        activeMember,
        selectedMonth,
        selectedYear,
        repository.allBudgets
    ) { member, month, year, budgets ->
        if (member == null) emptyList()
        else budgets.filter { it.userId == member.id && it.month == month && it.year == year }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Feedback Messaging
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    private fun checkSetupStatus() {
        viewModelScope.launch {
            repository.familyMembers.collectLatest { list ->
                val hasAdmin = list.any { it.isAdmin }
                _isSetupCompleted.value = hasAdmin
                if (!hasAdmin) {
                    _currentScreen.value = AppScreen.SETUP_WIZARD
                } else if (_loggedInMember.value == null) {
                    _currentScreen.value = AppScreen.LOCK_SCREEN
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        // Clear override when moving away from home/history/charts if not requested,
        // or just let it stay. Let's make screen changes safe.
        _currentScreen.value = screen
    }

    fun setStep(step: Int) {
        if (step in 1..5) {
            _setupStep.value = step
        }
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
        viewModelScope.launch {
            kotlinx.coroutines.delay(3000)
            if (_feedbackMessage.value == msg) {
                _feedbackMessage.value = null
            }
        }
    }

    // Complete Setup wizard
    fun completeAdminSetup() {
        if (wizardName.value.isBlank() || wizardPin.value.length != 4 || wizardIncome.value.toDoubleOrNull() == null) {
            showFeedback("Please fill out all setup fields properly.")
            return
        }

        viewModelScope.launch {
            val adminUser = FamilyMember(
                name = wizardName.value.trim(),
                avatarName = wizardAvatar.value,
                pin = wizardPin.value,
                monthlySalary = wizardIncome.value.toDoubleOrNull() ?: 10000.0,
                isAdmin = true
            )
            val insertedId = repository.insertMember(adminUser)
            val fullUser = adminUser.copy(id = insertedId.toInt())

            // Log notification
            repository.insertAlert(
                AppAlert(
                    message = "Admin account created for ${adminUser.name}.",
                    type = "USER_CHANGE",
                    userName = adminUser.name
                )
            )

            // Seed Some Default Synergized Alerts
            repository.insertAlert(AppAlert(message = "Simulated: Father added grocery expense of ₹4,500.", type = "NEW_ENTRY", userName = "Father"))
            repository.insertAlert(AppAlert(message = "Goal update: Emergency Fund is now 40% full!", type = "GOAL_UPDATE", userName = "System"))

            // Seed sample savings goal
            repository.insertGoal(
                SavingGoal(
                    title = "Emergency Fund",
                    targetAmount = 50000.0,
                    currentAmount = 15000.0,
                    month = 12,
                    year = 2026
                )
            )

            _loggedInMember.value = fullUser
            _isSetupCompleted.value = true
            _currentScreen.value = AppScreen.HOME
            showFeedback("Setup Complete! Welcome to FamilyBudget.")
        }
    }

    // Authentication
    fun loginWithPin(member: FamilyMember, pin: String): Boolean {
        return if (member.pin == pin) {
            _loggedInMember.value = member
            _viewingMemberOverride.value = null
            _isSuperUserMode.value = false
            _currentScreen.value = AppScreen.HOME
            showFeedback("Logged in as ${member.name}")
            true
        } else {
            showFeedback("Incorrect 4-digit PIN.")
            false
        }
    }

    fun logOut() {
        _loggedInMember.value = null
        _viewingMemberOverride.value = null
        _isSuperUserMode.value = false
        _currentScreen.value = AppScreen.LOCK_SCREEN
    }

    // Super user controls
    fun toggleSuperUserMode() {
        if (_loggedInMember.value?.isAdmin == true) {
            _isSuperUserMode.value = !_isSuperUserMode.value
            if (!_isSuperUserMode.value) {
                // Return to normal admin view
                _viewingMemberOverride.value = null
            }
            showFeedback(if (_isSuperUserMode.value) "Super User Mode Active" else "Acting as normal User")
        }
    }

    fun switchViewingMember(member: FamilyMember?) {
        _viewingMemberOverride.value = member
        if (member != null) {
            showFeedback("Now viewing dashboard as ${member.name}")
        } else {
            showFeedback("Returned to your own dashboard")
        }
    }

    // Month change
    fun updateMonthFilter(month: Int, year: Int) {
        _selectedMonth.value = month
        _selectedYear.value = year
    }

    // Transaction action
    fun addTransaction(type: String, category: String, amount: Double, note: String) {
        val user = _loggedInMember.value ?: return
        viewModelScope.launch {
            val trans = Transaction(
                userId = user.id,
                userName = user.name,
                type = type,
                category = category,
                amount = amount,
                month = _selectedMonth.value,
                year = _selectedYear.value,
                note = note.trim()
            )
            repository.insertTransaction(trans)

            // Alert insert
            val typeStr = if (type == "INCOME") "income" else "expense"
            repository.insertAlert(
                AppAlert(
                    message = "${user.name} logged ₹${String.format("%.0f", amount)} for $category ($typeStr).",
                    type = "NEW_ENTRY",
                    userName = user.name
                )
            )
            showFeedback("Entry saved successfully!")
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        val user = _loggedInMember.value ?: return
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            repository.insertAlert(
                AppAlert(
                    message = "${user.name} deleted a transaction worth ₹${String.format("%.0f", transaction.amount)} for ${transaction.category}.",
                    type = "NEW_ENTRY",
                    userName = user.name
                )
            )
            showFeedback("Entry deleted.")
        }
    }

    // Family Member crude operations (Admin only)
    fun addFamilyMember(name: String, avatar: String, pin: String, initialIncome: Double) {
        val creator = _loggedInMember.value ?: return
        if (!creator.isAdmin) return

        if (name.isBlank() || pin.length != 4) {
            showFeedback("Please complete all details correctly.")
            return
        }

        viewModelScope.launch {
            val member = FamilyMember(
                name = name.trim(),
                avatarName = avatar,
                pin = pin,
                monthlySalary = initialIncome,
                isAdmin = false
            )
            repository.insertMember(member)

            repository.insertAlert(
                AppAlert(
                    message = "New family member $name joined.",
                    type = "USER_CHANGE",
                    userName = name
                )
            )
            showFeedback("$name added successfully!")
        }
    }

    fun updateFamilyMember(member: FamilyMember) {
        val creator = _loggedInMember.value ?: return
        if (!creator.isAdmin) return
        viewModelScope.launch {
            repository.updateMember(member)
            repository.insertAlert(
                AppAlert(
                    message = "Member info updated for ${member.name}.",
                    type = "USER_CHANGE",
                    userName = member.name
                )
            )
            showFeedback("Updated ${member.name}")
        }
    }

    fun deleteFamilyMember(member: FamilyMember) {
        val creator = _loggedInMember.value ?: return
        if (!creator.isAdmin) return
        if (member.id == creator.id) {
            showFeedback("You cannot delete the master Admin account.")
            return
        }
        viewModelScope.launch {
            repository.deleteMember(member)
            repository.insertAlert(
                AppAlert(
                    message = "Member ${member.name} removed by Admin.",
                    type = "USER_CHANGE",
                    userName = member.name
                )
            )
            showFeedback("Deleted user ${member.name}")
        }
    }

    // Custom Category Management
    fun addCustomCategory(type: String, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertCustomCategory(CustomCategory(type = type, name = name.trim()))
            repository.insertAlert(
                AppAlert(
                    message = "Custom $type category '$name' added.",
                    type = "NOTIFICATION",
                    userName = "System"
                )
            )
            showFeedback("Category '$name' created.")
        }
    }

    fun removeCustomCategory(category: CustomCategory) {
        viewModelScope.launch {
            repository.deleteCustomCategory(category)
            showFeedback("Category deleted.")
        }
    }

    // Saving Goals Interaction
    fun addNewGoal(title: String, target: Double, current: Double, month: Int, year: Int) {
        if (title.isBlank() || target <= 0.0) return
        viewModelScope.launch {
            val goal = SavingGoal(
                title = title.trim(),
                targetAmount = target,
                currentAmount = current,
                month = month,
                year = year
            )
            repository.insertGoal(goal)
            repository.insertAlert(
                AppAlert(
                    message = "New Saving Goal set: '$title' to reach ₹${String.format("%.0f", target)}.",
                    type = "GOAL_UPDATE",
                    userName = "System"
                )
            )
            showFeedback("Saving Goal Created!")
        }
    }

    fun addSavingGoalContribution(goal: SavingGoal, contribution: Double) {
        if (contribution <= 0) return
        viewModelScope.launch {
            val updated = goal.copy(currentAmount = goal.currentAmount + contribution)
            repository.updateGoal(updated)

            val roundedTarget = goal.targetAmount
            val roundedAmt = updated.currentAmount
            val pct = (roundedAmt / roundedTarget * 100).toInt()

            repository.insertAlert(
                AppAlert(
                    message = "Contributed ₹${String.format("%.0f", contribution)} to goal '${goal.title}'. Current progress: $pct%.",
                    type = "GOAL_UPDATE",
                    userName = "System"
                )
            )
            showFeedback("Contribution logged!")
        }
    }

    fun deleteGoal(goal: SavingGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            showFeedback("Goal deleted.")
        }
    }

    // Category Budgets Interactions
    fun setCategoryBudget(category: String, amount: Double) {
        val member = loggedInMember.value ?: return
        val m = selectedMonth.value
        val y = selectedYear.value
        viewModelScope.launch {
            val existing = repository.allBudgets.first().find {
                it.userId == member.id && it.category == category && it.month == m && it.year == y
            }
            val newBudget = CategoryBudget(
                id = existing?.id ?: 0,
                userId = member.id,
                category = category,
                limitAmount = amount,
                month = m,
                year = y
            )
            repository.insertBudget(newBudget)
            repository.insertAlert(
                AppAlert(
                    message = "Configured budget of ₹${String.format("%,.0f", amount)} for '$category'.",
                    type = "GOAL_UPDATE",
                    userName = member.name
                )
            )
            showFeedback("Budget set for '$category'.")
        }
    }

    fun deleteCategoryBudget(budget: CategoryBudget) {
        viewModelScope.launch {
            repository.deleteBudgetById(budget.id)
            showFeedback("Budget removed.")
        }
    }

    // Import/Sync Family Data merging implementation (connected each other simulation)
    fun mergeFamilySyncData(syncJson: String): Boolean {
        try {
            // Very simple custom serializer to avoid library discrepancies
            // Line formatted import: members, transactions, goals, custom_categories
            // Let's implement an in-session merge helper that reads lines or a formatted JSON string.
            // Wait, we can structure it simple:
            // First we can process it as comma/pipe-separated lines or a simple structured format (CSV / light JSON-like parse),
            // which is highly bulletproof and doesn't rely heavily on complex parsing libraries that might crash.
            // Let's make a beautiful, resilient custom data format:
            // "MEMBERS|Name|Avatar|PIN|Salary|IsAdmin"
            // "TRANSACTION|User|Type|Category|Amount|Month|Year|Note"
            // "GOAL|Title|Target|Current|Month|Year"
            // Let's implement it! This is extraordinarily reliable and extremely easy for families to share via Whatsapp text box.
            val lines = syncJson.lines()
            viewModelScope.launch {
                var addedMembers = 0
                var addedTrans = 0
                var addedGoals = 0

                for (line in lines) {
                    val parts = line.split("|")
                    if (parts.size < 2) continue
                    when (parts[0]) {
                        "MEMBER" -> {
                            if (parts.size >= 6) {
                                val name = parts[1]
                                val avatar = parts[2]
                                val pin = parts[3]
                                val salary = parts[4].toDoubleOrNull() ?: 10000.0
                                val isAdmin = parts[5].toBoolean()

                                // Only insert if not already exists by name
                                repository.familyMembers.first().let { members ->
                                    if (members.none { it.name.equals(name, ignoreCase = true) }) {
                                        repository.insertMember(FamilyMember(name = name, avatarName = avatar, pin = pin, monthlySalary = salary, isAdmin = isAdmin))
                                        addedMembers++
                                    }
                                }
                            }
                        }
                        "TX" -> {
                            if (parts.size >= 9) {
                                val uName = parts[1]
                                val type = parts[2]
                                val category = parts[3]
                                val amount = parts[4].toDoubleOrNull() ?: 0.0
                                val month = parts[5].toIntOrNull() ?: _selectedMonth.value
                                val year = parts[6].toIntOrNull() ?: _selectedYear.value
                                val note = parts[7]
                                val stamp = parts[8].toLongOrNull() ?: System.currentTimeMillis()

                                // Get user ID matching uName, or fallback to Admin node
                                val members = repository.familyMembers.first()
                                val matchedUser = members.find { it.name.equals(uName, ignoreCase = true) }
                                val userId = matchedUser?.id ?: 1

                                repository.insertTransaction(
                                    Transaction(
                                        userId = userId,
                                        userName = uName,
                                        type = type,
                                        category = category,
                                        amount = amount,
                                        month = month,
                                        year = year,
                                        timestamp = stamp,
                                        note = note
                                    )
                                )
                                addedTrans++
                            }
                        }
                        "GOAL" -> {
                            if (parts.size >= 6) {
                                val title = parts[1]
                                val target = parts[2].toDoubleOrNull() ?: 0.0
                                val current = parts[3].toDoubleOrNull() ?: 0.0
                                val mth = parts[4].toIntOrNull() ?: 12
                                val yr = parts[5].toIntOrNull() ?: 2026

                                repository.savingGoals.first().let { goals ->
                                    if (goals.none { it.title.equals(title, ignoreCase = true) }) {
                                        repository.insertGoal(SavingGoal(title = title, targetAmount = target, currentAmount = current, month = mth, year = yr))
                                        addedGoals++
                                    }
                                }
                            }
                        }
                    }
                }

                repository.insertAlert(
                    AppAlert(
                        message = "Synced database file imported: added $addedMembers family members, $addedTrans entries, $addedGoals goals.",
                        type = "NOTIFICATION",
                        userName = "System"
                    )
                )
                showFeedback("Sync successful! Imported $addedTrans transaction entries.")
            }
            return true
        } catch (e: Exception) {
            showFeedback("Invalid Sync File content.")
            return false
        }
    }

    // Export Family Sync Data
    fun generateFamilySyncText(members: List<FamilyMember>, transactions: List<Transaction>, goals: List<SavingGoal>): String {
        val sb = StringBuilder()
        sb.append("# FamilyBudget Household Sync File\n")
        sb.append("# Copy this entire block and paste it inside 'Import Sync Data' on another device.\n\n")
        for (m in members) {
            sb.append("MEMBER|${m.name}|${m.avatarName}|${m.pin}|${m.monthlySalary}|${m.isAdmin}\n")
        }
        for (t in transactions) {
            sb.append("TX|${t.userName}|${t.type}|${t.category}|${t.amount}|${t.month}|${t.year}|${t.note}|${t.timestamp}\n")
        }
        for (g in goals) {
            sb.append("GOAL|${g.title}|${g.targetAmount}|${g.currentAmount}|${g.month}|${g.year}\n")
        }
        return sb.toString()
    }

    fun clearAllAlerts() {
        viewModelScope.launch {
            repository.clearAllAlerts()
            showFeedback("Notif history cleared.")
        }
    }
}
