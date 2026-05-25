package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppSurface()
            }
        }
    }
}

// Global Avatar definition helper
data class AvatarItem(val name: String, val iconStr: String, val backgroundColor: Color)

val AppAvatars = listOf(
    AvatarItem("Father", "👔", Color(0xFFBBDEFB)),
    AvatarItem("Mother", "👩‍🍳", Color(0xFFF8BBD0)),
    AvatarItem("Son", "🎒", Color(0xFFC8E6C9)),
    AvatarItem("Daughter", "🎨", Color(0xFFE1BEE7)),
    AvatarItem("Grandpa", "👓", Color(0xFFFFE0B2)),
    AvatarItem("Grandma", "🧶", Color(0xFFFFF9C4))
)

// Helper function to return remaining days in month
fun getRemainingDaysInMonth(month: Int, year: Int): Int {
    val cal = Calendar.getInstance()
    val curMonth = cal.get(Calendar.MONTH) + 1
    val curYear = cal.get(Calendar.YEAR)
    val curDay = cal.get(Calendar.DAY_OF_MONTH)
    
    if (year != curYear || month != curMonth) {
        val tempCal = Calendar.getInstance()
        tempCal.set(Calendar.YEAR, year)
        tempCal.set(Calendar.MONTH, month - 1)
        return tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val remaining = totalDays - curDay + 1
    return if (remaining > 0) remaining else 1
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppSurface() {
    val viewModel: FamilyBudgetViewModel = viewModel()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isSetupCompleted by viewModel.isSetupCompleted.collectAsState()
    val loggedInMember by viewModel.loggedInMember.collectAsState()
    val activeMember by viewModel.activeMember.collectAsState()
    val viewingOverride by viewModel.viewingMemberOverride.collectAsState()
    val isSuperUserMode by viewModel.isSuperUserMode.collectAsState()
    val feedbackMessage by viewModel.feedbackMessage.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_scaffold"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (currentScreen != AppScreen.SETUP_WIZARD && currentScreen != AppScreen.LOCK_SCREEN) {
                TopAppBar(
                    title = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "FamilyBudget",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = " (₹)",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (viewingOverride != null) {
                                Text(
                                    text = "⚡ Viewing: ${viewingOverride?.name} (Read Only)",
                                    fontSize = 11.sp,
                                    color = CoralRefund,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (loggedInMember?.isAdmin == true && isSuperUserMode) {
                                Text(
                                    text = "⚡ Super User Dashboard Active",
                                    fontSize = 11.sp,
                                    color = SageGreenSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.navigateTo(AppScreen.HOME) }) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .clickable { viewModel.logOut() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            val activeAvatar = AppAvatars.find { it.name == loggedInMember?.avatarName }
                            Text(
                                text = activeAvatar?.iconStr ?: "👤",
                                fontSize = 16.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(
                                text = loggedInMember?.name ?: "Login",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Logout",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.shadow(2.dp)
                )
            }
        },
        bottomBar = {
            if (currentScreen != AppScreen.SETUP_WIZARD && currentScreen != AppScreen.LOCK_SCREEN) {
                Column {
                    if (viewingOverride != null) {
                        Surface(
                            color = CoralRefund.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Browsing data as ${viewingOverride?.name}",
                                    fontSize = 12.sp,
                                    color = CoralRefund,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(
                                    onClick = { viewModel.switchViewingMember(null) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = CoralRefund)
                                ) {
                                    Text("Switch Back", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.HOME,
                            onClick = { viewModel.navigateTo(AppScreen.HOME) },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home", fontSize = 11.sp) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.ADD,
                            onClick = { viewModel.navigateTo(AppScreen.ADD) },
                            icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
                            label = { Text("Add Entry", fontSize = 11.sp) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.CHARTS,
                            onClick = { viewModel.navigateTo(AppScreen.CHARTS) },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Charts") },
                            label = { Text("Charts", fontSize = 11.sp) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.HISTORY,
                            onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                            icon = { Icon(Icons.Default.Info, contentDescription = "History") },
                            label = { Text("History", fontSize = 11.sp) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.GOALS,
                            onClick = { viewModel.navigateTo(AppScreen.GOALS) },
                            icon = { Icon(Icons.Default.Favorite, contentDescription = "Goals") },
                            label = { Text("Goals", fontSize = 11.sp) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.BUDGET,
                            onClick = { viewModel.navigateTo(AppScreen.BUDGET) },
                            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Budgets") },
                            label = { Text("Budgets", fontSize = 11.sp) }
                        )

                        if (loggedInMember?.isAdmin == true) {
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.ADMIN,
                                onClick = { viewModel.navigateTo(AppScreen.ADMIN) },
                                icon = {
                                    Box {
                                        Icon(Icons.Default.Settings, contentDescription = "Admin")
                                        Badge(modifier = Modifier.align(Alignment.TopEnd)) { Text("★", fontSize = 8.sp) }
                                    }
                                },
                                label = { Text("Admin", fontSize = 11.sp) }
                            )
                        } else {
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.ALERTS,
                                onClick = { viewModel.navigateTo(AppScreen.ALERTS) },
                                icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                                label = { Text("Alerts", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                AppScreen.SETUP_WIZARD -> SetupWizardScreen(viewModel)
                AppScreen.LOCK_SCREEN -> LockScreen(viewModel)
                AppScreen.HOME -> HomeScreen(viewModel)
                AppScreen.ADD -> AddEntryScreen(viewModel)
                AppScreen.CHARTS -> ChartsScreen(viewModel)
                AppScreen.HISTORY -> HistoryScreen(viewModel)
                AppScreen.GOALS -> GoalsScreen(viewModel)
                AppScreen.ADMIN -> AdminDashboardScreen(viewModel)
                AppScreen.ALERTS -> AlertsScreen(viewModel)
                AppScreen.BUDGET -> BudgetScreen(viewModel)
            }
        }
    }
}

// ==========================================
// 1. SETUP WIZARD (5-Step Setup)
// ==========================================
@Composable
fun SetupWizardScreen(viewModel: FamilyBudgetViewModel) {
    val step by viewModel.setupStep.collectAsState()
    val name by viewModel.wizardName.collectAsState()
    val avatar by viewModel.wizardAvatar.collectAsState()
    val income by viewModel.wizardIncome.collectAsState()
    val pin by viewModel.wizardPin.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(SageGreenPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text("₹", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = SageGreenPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome to FamilyBudget",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = SageGreenPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Let's set up the Family Admin Account",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            for (i in 1..5) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (i <= step) SageGreenPrimary else SageGreenPrimary.copy(alpha = 0.2f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (step) {
                    1 -> {
                        Text(
                            text = "Step 1: Your Name",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Enter your full name or family role.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { viewModel.wizardName.value = it },
                            label = { Text("Admin Name") },
                            placeholder = { Text("Rajesh / Father") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setup_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SageGreenPrimary,
                                focusedLabelColor = SageGreenPrimary
                            )
                        )
                    }
                    2 -> {
                        Text(
                            text = "Step 2: Choose Avatar",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            AppAvatars.take(3).forEach { item ->
                                AvatarSelectCell(
                                    item = item,
                                    isSelected = avatar == item.name,
                                    onClick = { viewModel.wizardAvatar.value = item.name }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            AppAvatars.drop(3).take(3).forEach { item ->
                                AvatarSelectCell(
                                    item = item,
                                    isSelected = avatar == item.name,
                                    onClick = { viewModel.wizardAvatar.value = item.name }
                                )
                            }
                        }
                    }
                    3 -> {
                        Text(
                            text = "Step 3: Monthly Income Limit",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This allows calculating your family's dynamic burn rates and daily allowance.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        OutlinedTextField(
                            value = income,
                            onValueChange = { viewModel.wizardIncome.value = it.filter { char -> char.isDigit() } },
                            label = { Text("Monthly Budget (₹)") },
                            prefix = { Text("₹ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setup_income_input")
                        )
                    }
                    4 -> {
                        Text(
                            text = "Step 4: Create Security PIN",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Enter a 4-digit PIN to secure your personalized cash board.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { if (it.length <= 4) viewModel.wizardPin.value = it.filter { char -> char.isDigit() } },
                            label = { Text("4-digit PIN") },
                            placeholder = { Text("••••") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setup_pin_input")
                        )
                    }
                    5 -> {
                        Text(
                            text = "Step 5: Review & Confirm",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        val selectedAvatarInfo = AppAvatars.find { it.name == avatar }
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(selectedAvatarInfo?.backgroundColor ?: SageGreenPrimary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selectedAvatarInfo?.iconStr ?: "👤", fontSize = 32.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Name: $name", fontWeight = FontWeight.Bold)
                        Text(text = "Monthly Budget: ₹$income", color = SageGreenPrimary, fontWeight = FontWeight.Bold)
                        Text(text = "Role: Administrator (Super User)", fontSize = 12.sp, color = SageGreenSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (step > 1) {
                OutlinedButton(
                    onClick = { viewModel.setStep(step - 1) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back", color = SageGreenPrimary)
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

            Button(
                onClick = {
                    if (step < 5) {
                        when (step) {
                            1 -> if (name.isBlank()) viewModel.showFeedback("Enter a valid name.") else viewModel.setStep(2)
                            2 -> viewModel.setStep(3)
                            3 -> if (income.toDoubleOrNull() == null) viewModel.showFeedback("Please enter a valid numeric budget.") else viewModel.setStep(4)
                            4 -> if (pin.length != 4) viewModel.showFeedback("PIN must be exactly 4-digits.") else viewModel.setStep(5)
                        }
                    } else {
                        viewModel.completeAdminSetup()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (step == 5) "Complete Setup" else "Next")
            }
        }
    }
}

// ==========================================
// 2. LOCK SCREEN (PIN Validation Login)
// ==========================================
@Composable
fun LockScreen(viewModel: FamilyBudgetViewModel) {
    val members by viewModel.familyMembers.collectAsState(initial = emptyList())
    var selectedMemberForPin by remember { mutableStateOf<FamilyMember?>(null) }
    var pinText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(SageGreenPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text("₹", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = SageGreenPrimary)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Household Finance Secure Console",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Select your profile to check-in with your PIN",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (members.isEmpty()) {
            Text("No members configured. Please restart or wait...")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                members.forEach { m ->
                    val avatar = AppAvatars.find { it.name == m.avatarName }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedMemberForPin = m
                                pinText = ""
                            }
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(avatar?.backgroundColor ?: Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(avatar?.iconStr ?: "👤", fontSize = 32.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = m.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (m.isAdmin) {
                            Text(
                                text = "Super Admin",
                                fontSize = 10.sp,
                                color = SageGreenSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        selectedMemberForPin?.let { member ->
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Enter 4-Digit PIN for ${member.name}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SageGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.Center) {
                        for (i in 1..4) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i <= pinText.length) SageGreenPrimary else Color.LightGray.copy(alpha = 0.6f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("Clear", "0", "OK")
                        )
                        rows.forEach { row ->
                            Row {
                                row.forEach { key ->
                                    TextButton(
                                        onClick = {
                                            if (key == "Clear") {
                                                pinText = ""
                                            } else if (key == "OK") {
                                                if (pinText.length == 4) {
                                                    val success = viewModel.loginWithPin(member, pinText)
                                                    if (success) {
                                                        selectedMemberForPin = null
                                                    } else {
                                                        pinText = ""
                                                    }
                                                } else {
                                                    viewModel.showFeedback("PIN must be 4 digits.")
                                                }
                                            } else {
                                                if (pinText.length < 4) {
                                                    pinText += key
                                                    if (pinText.length == 4) {
                                                        val success = viewModel.loginWithPin(member, pinText)
                                                        if (success) {
                                                            selectedMemberForPin = null
                                                        } else {
                                                            pinText = ""
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .size(56.dp)
                                    ) {
                                        Text(
                                            text = key,
                                            fontSize = if (key.length > 2) 11.sp else 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (key == "OK" || key == "Clear") SageGreenSecondary else MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. HOME SCREEN
// ==========================================
// ==========================================
// 3. HOME SCREEN (Styled as a Gorgeous Bento Grid)
// ==========================================
@Composable
fun HomeScreen(viewModel: FamilyBudgetViewModel) {
    val activeMember by viewModel.activeMember.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()

    // Add extra collections for Bento Grid alerts and saving goals
    val savingGoals by viewModel.savingGoals.collectAsState(initial = emptyList())
    val appAlerts by viewModel.appAlerts.collectAsState(initial = emptyList())
    val familyMembers by viewModel.familyMembers.collectAsState(initial = emptyList())

    val monthlyTrans = remember(allTransactions, activeMember, selectedMonth, selectedYear) {
        allTransactions.filter {
            it.userId == activeMember?.id &&
                    it.month == selectedMonth &&
                    it.year == selectedYear
        }
    }

    val totalIncome = remember(monthlyTrans) {
        monthlyTrans.filter { it.type == "INCOME" }.sumOf { it.amount }
    }
    val totalExpense = remember(monthlyTrans) {
        monthlyTrans.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }

    val displayIncomeLimit = remember(activeMember, totalIncome) {
        if (totalIncome > 0.0) totalIncome else (activeMember?.monthlySalary ?: 10000.0)
    }

    val totalSavings = displayIncomeLimit - totalExpense

    val daysLeft = remember(selectedMonth, selectedYear) {
        getRemainingDaysInMonth(selectedMonth, selectedYear)
    }

    val safeToSpendToday = remember(totalSavings, daysLeft) {
        if (totalSavings > 0) totalSavings / daysLeft else 0.0
    }

    val burnRateProgress = remember(totalExpense, displayIncomeLimit) {
        if (displayIncomeLimit > 0) (totalExpense / displayIncomeLimit).toFloat() else 0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // --- 1. HEADER (Styled matching the Bento Design HTML) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "FAMILYBUDGET",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoOliveSecondary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Namaste, ${activeMember?.name ?: "Guest"}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            // Styled Avatar Box
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BentoLightSage)
                    .border(2.dp, Color.White, CircleShape)
                    .shadow(1.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val avatar = AppAvatars.find { it.name == activeMember?.avatarName }
                Text(avatar?.iconStr ?: "👤", fontSize = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 2. MONTH YEAR PICKER HEADER ---
        MonthYearPickerHeader(
            selectedMonth = selectedMonth,
            selectedYear = selectedYear,
            onMonthChange = { m, y -> viewModel.updateMonthFilter(m, y) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- 3. BENTO GRID LAYOUT ---

        // Bento Block 1: Row (Safe to Spend Left, Income/Expense Right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Cell: "Safe to Spend" (col-span-1, tall)
            Card(
                colors = CardDefaults.cardColors(containerColor = BentoLightSage),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(204.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Card Icon
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💵", fontSize = 18.sp)
                    }

                    // Card Values
                    Column {
                        Text(
                            text = "Safe to Spend Today",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoGreenPrimary.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "₹${String.format("%,.0f", safeToSpendToday)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoDeepMoss
                        )
                    }

                    // Bottom Pill Info
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$daysLeft days left",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoDeepMoss
                        )
                    }
                }
            }

            // Right Cell: Column holding Income & Expense
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(204.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sub-Cell 1: Income
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, BentoClayBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "INCOME",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoOliveSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹${String.format("%,.0f", totalIncome)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoGreenPrimary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("📈", fontSize = 10.sp)
                            Text(
                                text = "Healthy Info",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoGreenPrimary
                            )
                        }
                    }
                }

                // Sub-Cell 2: Expense
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, BentoClayBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "EXPENSE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoOliveSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹${String.format("%,.0f", totalExpense)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoralRefund
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("📉", fontSize = 10.sp)
                            val spentPercent = if (burnRateProgress > 0) String.format("%.0f", burnRateProgress * 100) else "0"
                            Text(
                                text = "Spent $spentPercent%",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoralRefund
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bento Block 2: Burn Rate Card (Col span 2, dark black background)
        Card(
            colors = CardDefaults.cardColors(containerColor = BentoDarkHighlight),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Column
                Column(modifier = Modifier.weight(1.3f)) {
                    Text(
                        text = "ESTIMATED SAVINGS BALANCE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoLightSage.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹${String.format("%,.0f", totalSavings)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .background(BentoGreenPrimary, RoundedCornerShape(32.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            val ratingText = if (burnRateProgress <= 0.4f) "Healthy" else if (burnRateProgress <= 0.8f) "Moderate" else "Critical"
                            Text(
                                text = ratingText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(32.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Limit: ₹${String.format("%,.0f", displayIncomeLimit)}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Right Sweep Gauge Chart component (Radially drawing burn rate)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .weight(0.7f),
                    contentAlignment = Alignment.Center
                ) {
                    val sweepColor = if (burnRateProgress > 0.85f) CoralRefund else BentoLightSage
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.12f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = sweepColor,
                            startAngle = -90f,
                            sweepAngle = (burnRateProgress * 360f).coerceIn(0f, 360f),
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val percentageText = if (burnRateProgress > 0) "${(burnRateProgress * 100).toInt()}%" else "0%"
                        Text(
                            text = percentageText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoLightSage
                        )
                        Text(
                            text = "Spent",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bento Block 3: Row with Alerts (Col span 1) & saving goals (Col span 1)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Alerts Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, BentoClayBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ALERTS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = BentoOliveSecondary
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f).padding(vertical = 8.dp)
                    ) {
                        if (appAlerts.isEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(BentoGreenPrimary))
                                Text("No budget alerts outstanding.", fontSize = 9.sp, color = BentoOnBackground, lineHeight = 11.sp)
                            }
                        } else {
                            appAlerts.take(2).forEach { alert ->
                                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(if (alert.type == "GOAL_UPDATE") BentoGreenPrimary else CoralRefund)
                                    )
                                    Text(
                                        text = alert.message,
                                        fontSize = 9.sp,
                                        color = BentoOnBackground,
                                        lineHeight = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.ALERTS) },
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    ) {
                        Text(
                            text = "VIEW ALL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoOnBackground
                        )
                    }
                }
            }

            // Saving Goal Box
            Card(
                colors = CardDefaults.cardColors(containerColor = BentoClayBorder),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GOAL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoDeepMoss
                        )
                        Text("🎯", fontSize = 12.sp)
                    }

                    val primaryGoal = savingGoals.firstOrNull()
                    if (primaryGoal != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = primaryGoal.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepMoss,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹${String.format("%,.0f", primaryGoal.currentAmount)} / ₹${String.format("%,.0f", primaryGoal.targetAmount)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoDeepMoss
                            )
                        }

                        val progress = (primaryGoal.currentAmount / primaryGoal.targetAmount).coerceIn(0.0, 1.0).toFloat()
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Progress", fontSize = 8.sp, color = BentoOliveSecondary)
                                Text("${(progress * 100).toInt()}%", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BentoGreenPrimary)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = BentoGreenPrimary,
                                trackColor = Color.White.copy(alpha = 0.5f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    } else {
                        // Default Fallback matching Bento Grid mockup
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Goa Vacation",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepMoss
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹28,400 / ₹50,000",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoDeepMoss
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            LinearProgressIndicator(
                                progress = { 0.56f },
                                color = BentoGreenPrimary,
                                trackColor = Color.White.copy(alpha = 0.5f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- NEW BENTO BLOCK: CATEGORY wise limits tracking ---
        val catBudgets by viewModel.activeMemberBudgets.collectAsState()
        val totalBudgetsSum = remember(catBudgets) { catBudgets.sumOf { it.limitAmount } }
        
        val expenseTransactions = remember(monthlyTrans) { monthlyTrans.filter { it.type == "EXPENSE" } }
        val categoryExpenses = remember(expenseTransactions) {
            expenseTransactions.groupBy { it.category }.mapValues { (_, txs) -> txs.sumOf { it.amount } }
        }

        val totalCategoryBudgetsSpent = remember(catBudgets, categoryExpenses) {
            catBudgets.sumOf { budget ->
                (categoryExpenses[budget.category] ?: 0.0).coerceAtMost(budget.limitAmount)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, BentoClayBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    viewModel.navigateTo(AppScreen.BUDGET)
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoLightSage),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📊", fontSize = 16.sp)
                        }
                        Column {
                            Text(
                                text = "Category-Wise Budgets",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BentoDeepMoss
                            )
                            val activeCount = catBudgets.size
                            Text(
                                text = "$activeCount active categories mapped",
                                fontSize = 10.sp,
                                color = BentoOliveSecondary
                            )
                        }
                    }
                    Text("Details ↗", fontSize = 11.sp, color = BentoGreenPrimary, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (catBudgets.isEmpty()) {
                    Text(
                        text = "No category budgets configured yet. Tap to configure limits for Groceries, Milk, Vegetables, Travel, etc.!",
                        fontSize = 11.sp,
                        color = BentoOliveSecondary,
                        lineHeight = 15.sp
                    )
                } else {
                    // Show top-line progress
                    val overallProgress = if (totalBudgetsSum > 0) (totalCategoryBudgetsSpent / totalBudgetsSum).toFloat() else 0f
                    val progressPercent = (overallProgress * 100).toInt()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "₹${String.format("%,.0f", totalCategoryBudgetsSpent)} spent of ₹${String.format("%,.0f", totalBudgetsSum)} limit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoDeepMoss
                        )
                        Text(
                            text = "$progressPercent%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = if (overallProgress > 0.9f) CoralRefund else BentoGreenPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { overallProgress.coerceIn(0f, 1f) },
                        color = if (overallProgress > 0.9f) CoralRefund else BentoGreenPrimary,
                        trackColor = BentoBackground,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bento Block 4: Household Admin Workspace (Col span 2)
        Card(
            colors = CardDefaults.cardColors(containerColor = BentoLightSage),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (activeMember?.isAdmin == true) {
                        viewModel.navigateTo(AppScreen.ADMIN)
                    } else {
                        viewModel.navigateTo(AppScreen.LOCK_SCREEN)
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🛡️", fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = if (activeMember?.isAdmin == true) "Family Admin Dashboard" else "Switch Workspace Profile",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoDeepMoss
                        )
                        Text(
                            text = "${familyMembers.size} Active Members Inside Ledger",
                            fontSize = 10.sp,
                            color = BentoOliveSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Navigate Screen",
                    tint = BentoDeepMoss
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 4. ACTION TRIGGER BUTTON ---
        Button(
            onClick = { viewModel.navigateTo(AppScreen.ADD) },
            colors = ButtonDefaults.buttonColors(containerColor = BentoGreenPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Household Entry", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 5. RECENT TRANSACTION ENTRIES ---
        Text(
            text = "RECENT LEDGER ENTRIES",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BentoOnBackground.copy(alpha = 0.6f),
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (monthlyTrans.isEmpty()) {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BentoClayBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏡 No entries logged for this month.", fontSize = 13.sp, color = BentoOliveSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap 'Log Household Entry' to input rent, groceries, milk, bills, investments, etc.",
                        fontSize = 11.sp,
                        color = BentoOliveSecondary.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                monthlyTrans.take(5).forEach { item ->
                    TransactionRow(item = item, onDelete = { viewModel.deleteTransaction(item) })
                }
            }
        }
    }
}

// ==========================================
// 4. ADD ENTRY SCREEN
// ==========================================
@Composable
fun AddEntryScreen(viewModel: FamilyBudgetViewModel) {
    var type by remember { mutableStateOf("EXPENSE") }
    var selectedCategory by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    val customCats by viewModel.customCategories.collectAsState(initial = emptyList())
    var isCustomDialogVisible by remember { mutableStateOf(false) }
    var customCatName by remember { mutableStateOf("") }

    val activeCategories = remember(type, customCats) {
        if (type == "EXPENSE") {
            val customs = customCats.filter { it.type == "EXPENSE" }.map { it.name }
            viewModel.defaultExpenseCategories + customs
        } else {
            val customs = customCats.filter { it.type == "INCOME" }.map { it.name }
            viewModel.defaultIncomeCategories + customs
        }
    }

    LaunchedEffect(type, activeCategories) {
        if (selectedCategory.isEmpty() || selectedCategory !in activeCategories) {
            selectedCategory = activeCategories.firstOrNull() ?: ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "LOG NEW HOUSEHOLD ENTRY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Log instant transactions safely into the system",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(6.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (type == "EXPENSE") CoralRefund.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { type = "EXPENSE" }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("EXPENSE", fontWeight = FontWeight.Bold, color = if (type == "EXPENSE") CoralRefund else Color(0xFF757575), fontSize = 13.sp)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (type == "INCOME") EmeraldSavings.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { type = "INCOME" }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("INCOME", fontWeight = FontWeight.Bold, color = if (type == "INCOME") EmeraldSavings else Color(0xFF757575), fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { char -> char.isDigit() || char == '.' } },
            label = { Text("Amount (₹)") },
            prefix = { Text("₹ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("entry_amount_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Choose Category", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            TextButton(
                onClick = { isCustomDialogVisible = true },
                colors = ButtonDefaults.textButtonColors(contentColor = SageGreenPrimary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add custom info", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Custom Category", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Premium Horizontally Scrollable Row for layout flexibility and 100% Android Studio compatibility
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activeCategories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) SageGreenPrimary else SageGreenPrimary.copy(alpha = 0.08f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) SageGreenPrimary else Color.Transparent,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else SageGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("Add Receipt / Note (Optional)") },
            placeholder = { Text("e.g., PG Rent, groceries purchase, Stocks investments...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val amt = amountText.toDoubleOrNull()
                if (amt == null || amt <= 0.0) {
                    viewModel.showFeedback("Please enter a valid amount.")
                    return@Button
                }
                if (selectedCategory.isEmpty()) {
                    viewModel.showFeedback("Please select a category.")
                    return@Button
                }
                viewModel.addTransaction(
                    type = type,
                    category = selectedCategory,
                    amount = amt,
                    note = noteText
                )
                amountText = ""
                noteText = ""
                viewModel.navigateTo(AppScreen.HOME)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (type == "EXPENSE") CoralRefund else EmeraldSavings
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Save Ledger Entry",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        if (isCustomDialogVisible) {
            Dialog(onDismissRequest = { isCustomDialogVisible = false }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Add Custom Category", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customCatName,
                            onValueChange = { customCatName = it },
                            label = { Text("Category Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { isCustomDialogVisible = false }) {
                                Text("Cancel", color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (customCatName.isNotBlank()) {
                                        viewModel.addCustomCategory(type, customCatName)
                                        customCatName = ""
                                        isCustomDialogVisible = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary)
                            ) {
                                Text("Add")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. CHARTS SCREEN
// ==========================================
@Composable
fun ChartsScreen(viewModel: FamilyBudgetViewModel) {
    val activeMember by viewModel.activeMember.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()

    var chartMode by remember { mutableStateOf("PIE") }

    val currentMonthFiltered = remember(allTransactions, activeMember, selectedMonth, selectedYear) {
        allTransactions.filter {
            it.userId == activeMember?.id &&
                    it.month == selectedMonth &&
                    it.year == selectedYear
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "FAMILY FINANCIAL VISUALIZER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (chartMode == "PIE") SageGreenPrimary.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { chartMode = "PIE" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Category Share (Pie)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (chartMode == "PIE") SageGreenPrimary else Color.Gray)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (chartMode == "BAR") SageGreenPrimary.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { chartMode = "BAR" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Annual Trends (Bar)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (chartMode == "BAR") SageGreenPrimary else Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (chartMode == "PIE") {
            val expensesOnly = currentMonthFiltered.filter { it.type == "EXPENSE" }
            if (expensesOnly.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No expenses logged for this month to visualize.", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                val spendByCategory = remember(expensesOnly) {
                    expensesOnly.groupBy { it.category }
                        .mapValues { entry -> entry.value.sumOf { it.amount } }
                        .toList()
                        .sortedByDescending { it.second }
                }

                val totalSum = expensesOnly.sumOf { it.amount }
                val colors = listOf(
                    Color(0xFFE57373), Color(0xFF64B5F6), Color(0xFF81C784),
                    Color(0xFFFFD54F), Color(0xFFBA68C8), Color(0xFF4DB6AC),
                    Color(0xFFFF8A65), Color(0xFFA1887F), Color(0xFF90A4AE)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Category Allocation", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Total: ₹${String.format("%,.0f", totalSum)}", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier.size(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                var startAngle = -90f
                                spendByCategory.forEachIndexed { idx, pair ->
                                    val pct = (pair.second / totalSum).toFloat()
                                    val sweep = pct * 360f
                                    drawArc(
                                        color = colors[idx % colors.size],
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = Stroke(width = 24.dp.toPx())
                                    )
                                    startAngle += sweep
                                }
                            }
                            Text(
                                text = "Monthly",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        spendByCategory.forEachIndexed { idx, pair ->
                            val pct = (pair.second / totalSum * 100).toInt()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(colors[idx % colors.size])
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(pair.first, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Text("₹${String.format("%.0f", pair.second)} ($pct%)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            val activeId = activeMember?.id ?: 1
            val yearTrans = remember(allTransactions, activeId, selectedYear) {
                allTransactions.filter { it.userId == activeId && it.year == selectedYear }
            }

            val monthlyData = remember(yearTrans) {
                val arrayInc = DoubleArray(12)
                val arrayExp = DoubleArray(12)
                yearTrans.forEach { tx ->
                    val mIndex = tx.month - 1
                    if (mIndex in 0..11) {
                        if (tx.type == "INCOME") {
                            arrayInc[mIndex] += tx.amount
                        } else {
                            arrayExp[mIndex] += tx.amount
                        }
                    }
                }
                Pair(arrayInc, arrayExp)
            }

            val incs = monthlyData.first
            val exps = monthlyData.second
            val maxAmount = maxOf(incs.maxOrNull() ?: 1000.0, exps.maxOrNull() ?: 1000.0, 100.0)

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Annual Trends (Income vs Expense)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val barWidth = 8.dp.toPx()
                            val spacing = size.width / 12
                            val hMax = size.height - 20.dp.toPx()

                            for (i in 0..11) {
                                val xCenter = i * spacing + spacing / 2

                                val incH = (incs[i] / maxAmount).toFloat() * hMax
                                drawRect(
                                    color = EmeraldSavings,
                                    topLeft = Offset(xCenter - barWidth - 1.dp.toPx(), hMax - incH),
                                    size = Size(barWidth, incH)
                                )

                                val expH = (exps[i] / maxAmount).toFloat() * hMax
                                drawRect(
                                    color = CoralRefund,
                                    topLeft = Offset(xCenter + 1.dp.toPx(), hMax - expH),
                                    size = Size(barWidth, expH)
                                )
                            }
                            drawLine(
                                color = Color.LightGray,
                                start = Offset(0f, hMax),
                                end = Offset(size.width, hMax),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val names = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                        names.forEach { name ->
                            Text(name, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).background(EmeraldSavings))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Total Income", fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).background(CoralRefund))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Total Expense", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. HISTORY SCREEN
// ==========================================
@Composable
fun HistoryScreen(viewModel: FamilyBudgetViewModel) {
    val activeMember by viewModel.activeMember.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()

    val context = LocalContext.current

    val currentMonthFiltered = remember(allTransactions, activeMember, selectedMonth, selectedYear) {
        allTransactions.filter {
            it.userId == activeMember?.id &&
                    it.month == selectedMonth &&
                    it.year == selectedYear
        }
    }

    val totalIncome = remember(currentMonthFiltered) {
        currentMonthFiltered.filter { it.type == "INCOME" }.sumOf { it.amount }
    }
    val totalExpense = remember(currentMonthFiltered) {
        currentMonthFiltered.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "MONTHLY HISTORY RECORDBACK",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                MonthYearPickerHeader(
                    selectedMonth = selectedMonth,
                    selectedYear = selectedYear,
                    onMonthChange = { m, y -> viewModel.updateMonthFilter(m, y) }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Added", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("₹${String.format("%.0f", totalIncome)}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSavings)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Logged", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("₹${String.format("%.0f", totalExpense)}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CoralRefund)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Net Balance", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        val net = totalIncome - totalExpense
                        Text("₹${String.format("%.0f", net)}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = if (net >= 0) EmeraldSavings else CoralRefund)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            val csvStr = buildString {
                                append("Date,Member,Type,Category,Amount,Note\n")
                                currentMonthFiltered.forEach { i ->
                                    val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(i.timestamp))
                                    append("\"$dateStr\",\"${i.userName}\",\"${i.type}\",\"${i.category}\",${i.amount},\"${i.note}\"\n")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "FamilyBudget CSV Export")
                                putExtra(Intent.EXTRA_TEXT, csvStr)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Household CSV Report"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary.copy(alpha = 0.1f), contentColor = SageGreenPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "CSV", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share CSV", fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                            val report = buildString {
                                append("=========================================\n")
                                append("     HOUSEHOLD FINANCIAL REPORT          \n")
                                append("=========================================\n")
                                append("Month/Year: ${months[selectedMonth - 1]} $selectedYear\n")
                                append("Household Account: ${activeMember?.name}\n")
                                append("Total Income Cash: ₹$totalIncome\n")
                                append("Total Expense Cash: ₹$totalExpense\n")
                                append("Cumulative Savings: ₹${totalIncome - totalExpense}\n")
                                append("-----------------------------------------\n")
                                currentMonthFiltered.forEach { i ->
                                    append("- ${i.category}: ${if (i.type == "INCOME") "+" else "-"}₹${i.amount} (${i.note})\n")
                                }
                                append("=========================================\n")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "FamilyBudget Statement")
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Statement Report"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary.copy(alpha = 0.1f), contentColor = SageGreenPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Statement", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF Statement", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (currentMonthFiltered.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No records logged for this month.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                items(currentMonthFiltered) { item ->
                    TransactionRow(item = item, onDelete = { viewModel.deleteTransaction(item) })
                }
            }
        }
    }
}

// ==========================================
// 7. SAVING GOALS SCREEN
// ==========================================
@Composable
fun GoalsScreen(viewModel: FamilyBudgetViewModel) {
    val goals by viewModel.savingGoals.collectAsState(initial = emptyList())

    var isAddingGoalDialog by remember { mutableStateOf(false) }
    var goalTitle by remember { mutableStateOf("") }
    var goalTargetText by remember { mutableStateOf("") }
    var goalInitialContribText by remember { mutableStateOf("") }

    var selectedContribGoal by remember { mutableStateOf<SavingGoal?>(null) }
    var contribValueString by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "HOUSEHOLD SAVINGS GOALS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Monitor collective family investments safely",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
            Button(
                onClick = { isAddingGoalDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Goal", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (goals.isEmpty()) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🌱 No active saving goals set.", color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Click 'New Goal' to start monitoring shared vacation or emergency targets!", fontSize = 11.sp, color = Color.Gray.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(goals) { goal ->
                    val percentage = remember(goal) {
                        if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Est Target: ${goal.month}/${goal.year}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SageGreenPrimary.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("${(percentage * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SageGreenPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.LightGray.copy(alpha = 0.3F))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(percentage)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(SageGreenPrimary)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Saved: ₹${String.format("%,.0f", goal.currentAmount)} / ₹${String.format("%,.0f", goal.targetAmount)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Gray
                                )

                                Row {
                                    IconButton(
                                        onClick = { viewModel.deleteGoal(goal) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CoralRefund)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = { selectedContribGoal = goal; contribValueString = "" },
                                        colors = ButtonDefaults.buttonColors(containerColor = SageGreenSecondary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(32.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text("Contribute", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isAddingGoalDialog) {
            Dialog(onDismissRequest = { isAddingGoalDialog = false }) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Create Shared Goal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = goalTitle,
                            onValueChange = { goalTitle = it },
                            label = { Text("Goal Title (e.g. Flight tickets)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = goalTargetText,
                            onValueChange = { goalTargetText = it.filter { char -> char.isDigit() } },
                            label = { Text("Target Amount (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = goalInitialContribText,
                            onValueChange = { goalInitialContribText = it.filter { char -> char.isDigit() } },
                            label = { Text("Initial Saved Amount (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { isAddingGoalDialog = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val tgt = goalTargetText.toDoubleOrNull() ?: 0.0
                                    val initial = goalInitialContribText.toDoubleOrNull() ?: 0.0
                                    if (goalTitle.isNotBlank() && tgt > 0.0) {
                                        viewModel.addNewGoal(goalTitle, tgt, initial, 12, 2026)
                                        goalTitle = ""
                                        goalTargetText = ""
                                        goalInitialContribText = ""
                                        isAddingGoalDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary)
                            ) {
                                Text("Create")
                            }
                        }
                    }
                }
            }
        }

        selectedContribGoal?.let { goal ->
            Dialog(onDismissRequest = { selectedContribGoal = null }) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Log Contribution to '${goal.title}'", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = contribValueString,
                            onValueChange = { contribValueString = it.filter { char -> char.isDigit() } },
                            label = { Text("Contribution (₹)") },
                            prefix = { Text("₹ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { selectedContribGoal = null }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val cnt = contribValueString.toDoubleOrNull() ?: 0.0
                                    if (cnt > 0) {
                                        viewModel.addSavingGoalContribution(goal, cnt)
                                        selectedContribGoal = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary)
                            ) {
                                Text("Contribute")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. ADMIN DASHBOARD SCREEN
// ==========================================
@Composable
fun AdminDashboardScreen(viewModel: FamilyBudgetViewModel) {
    val members by viewModel.familyMembers.collectAsState(initial = emptyList())
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val isSuperModeActive by viewModel.isSuperUserMode.collectAsState()
    val currentSelectedMonth by viewModel.selectedMonth.collectAsState()
    val currentSelectedYear by viewModel.selectedYear.collectAsState()

    val context = LocalContext.current

    var isAddingUserDialog by remember { mutableStateOf(false) }
    var newUserName by remember { mutableStateOf("") }
    var newUserPin by remember { mutableStateOf("") }
    var newUserSalary by remember { mutableStateOf("") }
    var newUserAvatar by remember { mutableStateOf("Mother") }

    var isSyncDialogActive by remember { mutableStateOf(false) }
    var importTargetText by remember { mutableStateOf("") }

    val totalGoals by viewModel.savingGoals.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "HOUSEHOLD MASTER ADMIN PANEL",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = if (isSuperModeActive) SageGreenPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Super User Dashboard Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Enable to switch sessions and review family-wide summaries side-by-side.", fontSize = 10.sp, color = Color.Gray)
                }
                Switch(
                    checked = isSuperModeActive,
                    onCheckedChange = { viewModel.toggleSuperUserMode() },
                    colors = SwitchDefaults.colors(checkedThumbColor = SageGreenPrimary)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Interconnected Offline Syncing", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Simulate multiple devices by copying and pasting a light database string to exchange data with other members' phones.", fontSize = 10.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val syncStr = viewModel.generateFamilySyncText(members, allTransactions, totalGoals)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("FamilyBudget Sync Text", syncStr))
                            viewModel.showFeedback("Data copied! Share this block with your family.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary.copy(alpha = 0.1f), contentColor = SageGreenPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Export")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Data", fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { isSyncDialogActive = true; importTargetText = "" },
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary.copy(alpha = 0.1f), contentColor = SageGreenPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Import")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import Sync", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("HOUSEHOLD MEMBERS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
            Button(
                onClick = { isAddingUserDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add User")
                Text("Add Member", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        members.forEach { m ->
            val avatarItem = AppAvatars.find { it.name == m.avatarName }
            val userMonthTrans = allTransactions.filter { it.userId == m.id && it.month == currentSelectedMonth && it.year == currentSelectedYear }
            val netSpent = userMonthTrans.filter { it.type == "EXPENSE" }.sumOf { it.amount }
            val netIncomeList = userMonthTrans.filter { it.type == "INCOME" }.sumOf { it.amount }
            val resolvedSalary = if (netIncomeList > 0.0) netIncomeList else m.monthlySalary

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(avatarItem?.backgroundColor ?: Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(avatarItem?.iconStr ?: "👤", fontSize = 22.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(m.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (m.isAdmin) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("(Admin Super)", fontSize = 9.sp, color = SageGreenSecondary, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = "Monthly Spent: ₹${String.format("%.0f", netSpent)} / Budget: ₹${String.format("%.0f", resolvedSalary)}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Row {
                        if (isSuperModeActive) {
                            IconButton(
                                onClick = {
                                    viewModel.switchViewingMember(m)
                                    viewModel.navigateTo(AppScreen.HOME)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Switch Session", tint = SageGreenPrimary)
                            }
                        }

                        if (!m.isAdmin) {
                            IconButton(
                                onClick = { viewModel.deleteFamilyMember(m) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CoralRefund)
                            }
                        }
                    }
                }
            }
        }

        if (isAddingUserDialog) {
            Dialog(onDismissRequest = { isAddingUserDialog = false }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Add New Family Member", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = newUserName,
                            onValueChange = { newUserName = it },
                            label = { Text("Member Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newUserPin,
                            onValueChange = { if (it.length <= 4) newUserPin = it.filter { char -> char.isDigit() } },
                            label = { Text("4-digit PIN security") },
                            placeholder = { Text("••••") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newUserSalary,
                            onValueChange = { newUserSalary = it.filter { char -> char.isDigit() } },
                            label = { Text("Monthly Budget / Salary (₹)") },
                            prefix = { Text("₹ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Choose Avatar Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            AppAvatars.forEach { av ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (newUserAvatar == av.name) SageGreenPrimary.copy(alpha = 0.2f) else Color.Transparent)
                                        .clickable { newUserAvatar = av.name }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(av.iconStr, fontSize = 20.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { isAddingUserDialog = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val sal = newUserSalary.toDoubleOrNull() ?: 10000.0
                                    if (newUserName.isNotBlank() && newUserPin.length == 4) {
                                        viewModel.addFamilyMember(newUserName, newUserAvatar, newUserPin, sal)
                                        newUserName = ""
                                        newUserPin = ""
                                        newUserSalary = ""
                                        isAddingUserDialog = false
                                    } else {
                                        viewModel.showFeedback("PIN must be 4 digits.")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary)
                            ) {
                                Text("Add Member")
                            }
                        }
                    }
                }
            }
        }

        if (isSyncDialogActive) {
            Dialog(onDismissRequest = { isSyncDialogActive = false }) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Merge Family Dynamic Datasets", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Paste here the exported database string retrieved from other household phones to synchronize.", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = importTargetText,
                            onValueChange = { importTargetText = it },
                            label = { Text("Paste text here") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            maxLines = 10
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { isSyncDialogActive = false }) {
                                Text("Close")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (importTargetText.isNotBlank()) {
                                        val success = viewModel.mergeFamilySyncData(importTargetText)
                                        if (success) {
                                            isSyncDialogActive = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary)
                            ) {
                                Text("Merge Databases")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. ALERTS - NOTIFICATION FEED SCREEN
// ==========================================
@Composable
fun AlertsScreen(viewModel: FamilyBudgetViewModel) {
    val alerts by viewModel.appAlerts.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "HOUSEHOLD NOTIFICATION ALERTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Historical feeds of family transactions & logs",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
            TextButton(onClick = { viewModel.clearAllAlerts() }) {
                Text("Clear All", fontSize = 11.sp, color = CoralRefund)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (alerts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔔 No transaction warnings or logs yet.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                items(alerts) { note ->
                    val avatarUser = AppAvatars.find { it.name == note.userName }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = avatarUser?.iconStr ?: "🛡️",
                                fontSize = 24.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column {
                                Text(note.message, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                val date = remember(note.timestamp) {
                                    SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()).format(Date(note.timestamp))
                                }
                                Text(date, fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Subcomponents helper
@Composable
fun AvatarSelectCell(item: AvatarItem, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) SageGreenPrimary.copy(alpha = 0.15f) else Color.Transparent)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(item.backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Text(item.iconStr, fontSize = 28.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.name,
            fontSize = 11.sp,
            color = if (isSelected) SageGreenPrimary else MaterialTheme.colorScheme.onBackground,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// Global Month & Year Picker Component
@Composable
fun MonthYearPickerHeader(
    selectedMonth: Int,
    selectedYear: Int,
    onMonthChange: (Int, Int) -> Unit
) {
    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = SageGreenPrimary.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (selectedMonth == 1) {
                        onMonthChange(12, selectedYear - 1)
                    } else {
                        onMonthChange(selectedMonth - 1, selectedYear)
                    }
                }
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Prev Month", tint = SageGreenPrimary)
            }

            Text(
                text = "${months[selectedMonth - 1]} $selectedYear",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = SageGreenPrimary
            )

            IconButton(
                onClick = {
                    if (selectedMonth == 12) {
                        onMonthChange(1, selectedYear + 1)
                    } else {
                        onMonthChange(selectedMonth + 1, selectedYear)
                    }
                }
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Next Month", tint = SageGreenPrimary)
            }
        }
    }
}

// Transaction item list view row
@Composable
fun TransactionRow(item: Transaction, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BentoClayBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (item.type == "INCOME") EmeraldSavings.copy(alpha = 0.15f) else CoralRefund.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (item.type == "INCOME") "📈" else "📉",
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = item.category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.userName,
                            fontSize = 10.sp,
                            color = SageGreenSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        if (item.note.isNotEmpty()) {
                            Text(
                                text = " • ${item.note}",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (item.type == "INCOME") "+" else "-"} ₹${String.format("%.0f", item.amount)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = if (item.type == "INCOME") EmeraldSavings else CoralRefund
                )

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = CoralRefund.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// 10. BUDGET TRACKING SCREEN
// ==========================================
@Composable
fun BudgetScreen(viewModel: FamilyBudgetViewModel) {
    val activeMember by viewModel.activeMember.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val customCats by viewModel.customCategories.collectAsState(initial = emptyList())
    val catBudgets by viewModel.activeMemberBudgets.collectAsState()

    var showBudgetDialog by remember { mutableStateOf(false) }
    var selectedCatForDialog by remember { mutableStateOf("") }
    var budgetAmountInput by remember { mutableStateOf("") }

    // Filter transactions to current month & expense only
    val expenseTransactions = remember(allTransactions, activeMember, selectedMonth, selectedYear) {
        allTransactions.filter {
            it.userId == activeMember?.id &&
                    it.type == "EXPENSE" &&
                    it.month == selectedMonth &&
                    it.year == selectedYear
        }
    }

    // Group actual spent by category
    val categoryExpenses = remember(expenseTransactions) {
        expenseTransactions.groupBy { it.category }.mapValues { (_, txs) -> txs.sumOf { it.amount } }
    }

    // Get all candidate categories for budgeting (Predefined + Custom Expense)
    val budgetCategories = remember(customCats) {
        val customs = customCats.filter { it.type == "EXPENSE" }.map { it.name }
        (viewModel.defaultExpenseCategories + customs).distinct()
    }

    // Overall summary calculations
    val totalBudgetLimit = remember(catBudgets) {
        catBudgets.sumOf { it.limitAmount }
    }
    
    val totalSpentOfBudgets = remember(catBudgets, categoryExpenses) {
        catBudgets.sumOf { budget ->
            (categoryExpenses[budget.category] ?: 0.0).coerceAtMost(budget.limitAmount)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CATEGORY-WISE BUDGETS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )
        Text(
            text = "Maintain strict discipline by setting limits per category",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        MonthYearPickerHeader(
            selectedMonth = selectedMonth,
            selectedYear = selectedYear,
            onMonthChange = { m, y -> viewModel.updateMonthFilter(m, y) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- SECTION 1: OVERALL BUDGET SUMMARY ---
        Card(
            colors = CardDefaults.cardColors(containerColor = SageGreenPrimary.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoClayBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Monthly Limit Summary",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BentoDeepMoss
                )
                
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("TOTAL BUDGETED LIMIT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BentoOliveSecondary)
                        Text(
                            text = "₹${String.format("%,.0f", totalBudgetLimit)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoDeepMoss
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("BUDGET SPENT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BentoOliveSecondary)
                        Text(
                            text = "₹${String.format("%,.0f", totalSpentOfBudgets)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (totalSpentOfBudgets > totalBudgetLimit && totalBudgetLimit > 0) CoralRefund else BentoGreenPrimary
                        )
                    }
                }

                if (totalBudgetLimit > 0.0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val ratio = (totalSpentOfBudgets / totalBudgetLimit).toFloat().coerceIn(0f, 1f)
                    
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = if (ratio > 0.9f) CoralRefund else BentoGreenPrimary,
                        trackColor = BentoBackground,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val pct = (ratio * 100).toInt()
                        Text(text = "$pct% of total configured budget limits spent", fontSize = 10.sp, color = BentoOliveSecondary)
                        
                        val balance = totalBudgetLimit - totalSpentOfBudgets
                        if (balance >= 0) {
                            Text(text = "₹${String.format("%,.0f", balance)} safe space remaining", fontSize = 10.sp, color = BentoGreenPrimary, fontWeight = FontWeight.Bold)
                        } else {
                            Text(text = "Total budget limits exceeded!", fontSize = 10.sp, color = CoralRefund, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "You haven't set any category budgets for this month. Get started by selecting any category below!",
                        fontSize = 11.sp,
                        color = BentoOliveSecondary,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SECTION 2: CATEGORY BUDGETS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Limits Per Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BentoDeepMoss
            )
            Text(
                text = "${budgetCategories.size} items",
                fontSize = 11.sp,
                color = BentoOliveSecondary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        budgetCategories.forEach { category ->
            val setBudget = catBudgets.find { it.category == category }
            val spent = categoryExpenses[category] ?: 0.0
            
            Card(
                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BentoClayBorder.copy(alpha = 0.8f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("budget_category_item_${category.lowercase().replace(" ", "_")}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val emoji = when {
                                category.contains("Rent", true) -> "🏠"
                                category.contains("Vegetable", true) -> "🥦"
                                category.contains("Grocery", true) -> "🛒"
                                category.contains("Milk", true) -> "🥛"
                                category.contains("Petrol", true) -> "⛽"
                                category.contains("Metro", true) -> "🚇"
                                category.contains("SIP", true) -> "📈"
                                category.contains("Stock", true) -> "📊"
                                category.contains("Electricity", true) -> "⚡"
                                category.contains("Water", true) -> "💧"
                                category.contains("Mobile", true) -> "📱"
                                category.contains("Life Insurance", true) -> "🛡️"
                                else -> "📦"
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoLightSage.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 15.sp)
                            }
                            
                            Column {
                                Text(
                                    text = category,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BentoDeepMoss
                                )
                                Text(
                                    text = "Actual Month Spent: ₹${String.format("%,.0f", spent)}",
                                    fontSize = 10.sp,
                                    color = BentoOliveSecondary
                                )
                            }
                        }

                        Button(
                            onClick = {
                                selectedCatForDialog = category
                                budgetAmountInput = if (setBudget != null) {
                                    String.format("%.0f", setBudget.limitAmount)
                                } else {
                                    ""
                                }
                                showBudgetDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (setBudget != null) BentoLightSage else SageGreenPrimary.copy(alpha = 0.1f),
                                contentColor = BentoDeepMoss
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                text = if (setBudget != null) "Manage" else "+ Set Limit",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Spend Progress bar if budget limit is defined
                    if (setBudget != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val limit = setBudget.limitAmount
                        val spendRatio = if (limit > 0) (spent / limit).toFloat() else 0f
                        val progressPercent = (spendRatio * 100).toInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val labelColor = when {
                                spent > limit -> CoralRefund
                                spent >= 0.85 * limit -> AmberAlert
                                else -> BentoGreenPrimary
                            }
                            
                            val labelText = when {
                                spent > limit -> "Exceeded by ₹${String.format("%,.0f", spent - limit)}"
                                spent >= 0.85 * limit -> "Nearing limit space"
                                else -> "Optimal / Safe"
                            }

                            Text(
                                text = "₹${String.format("%,.0f", spent)} of ₹${String.format("%,.0f", limit)} budget limit set",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepMoss
                            )
                            Text(
                                text = "$labelText • $progressPercent%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = labelColor
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { spendRatio.coerceIn(0f, 1f) },
                            color = when {
                                spent > limit -> CoralRefund
                                spent >= 0.85 * limit -> AmberAlert
                                else -> BentoGreenPrimary
                            },
                            trackColor = BentoBackground,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    // Dialogue configuration
    if (showBudgetDialog) {
        val existingBudget = catBudgets.find { it.category == selectedCatForDialog }
        
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = {
                Text(
                    text = "Configure Category Budget",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BentoDeepMoss
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Set monthly spending limit for category '$selectedCatForDialog'. This limit applies specifically for $selectedMonth/$selectedYear.",
                        fontSize = 12.sp,
                        color = BentoOliveSecondary,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                    
                    OutlinedTextField(
                        value = budgetAmountInput,
                        onValueChange = { budgetAmountInput = it.filter { char -> char.isDigit() || char == '.' } },
                        label = { Text("Budget Limit (₹)") },
                        prefix = { Text("₹ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_amount_dialog_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = budgetAmountInput.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            viewModel.setCategoryBudget(selectedCatForDialog, amt)
                            showBudgetDialog = false
                        } else {
                            viewModel.showFeedback("Please enter a valid amount.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary)
                ) {
                    Text("Save Limit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { showBudgetDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                    if (existingBudget != null) {
                        TextButton(
                            onClick = {
                                viewModel.deleteCategoryBudget(existingBudget)
                                showBudgetDialog = false
                            }
                        ) {
                            Text("Remove Limit", color = CoralRefund, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = BentoSurface
        )
    }
}

