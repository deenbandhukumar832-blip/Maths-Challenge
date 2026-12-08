package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProfile
import com.example.domain.BoardCatalog
import com.example.domain.bi
import com.example.ui.components.AvatarBadge
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MathAcademy3DCanvas
import com.example.ui.components.TactileButton
import com.example.ui.theme.AcademyIndigo
import com.example.ui.theme.AcademyIndigoMid
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint

@Composable
fun AuthScreen(
    existingUsers: List<UserProfile>,
    language: String,
    authError: String?,
    onLanguageChange: (String) -> Unit,
    onRegister: (name: String, pin: String, classLevel: Int, board: String, lang: String, avatarIdx: Int) -> Unit,
    onSignIn: (userId: Long, pin: String) -> Unit,
    onClearError: () -> Unit
) {
    var modeTab by remember(existingUsers.isEmpty()) {
        mutableIntStateOf(if (existingUsers.isEmpty()) 1 else 0)
    }

    // Sign-in fields
    var selectedUserId by remember(existingUsers) {
        mutableLongStateOf(existingUsers.firstOrNull()?.id ?: -1L)
    }
    var loginPin by remember { mutableStateOf("") }

    // Register fields
    var name by remember { mutableStateOf("") }
    var regPin by remember { mutableStateOf("") }
    var classLevel by remember { mutableIntStateOf(5) }
    var selectedBoard by remember { mutableStateOf("CBSE") }
    var avatarIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(modeTab) { onClearError() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AcademyIndigo, AcademyIndigoMid, MaterialTheme.colorScheme.background)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 3D Hero Stage Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_academy_hero_1796724145868),
                    contentDescription = "3D Mathematics Academy",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    AcademyIndigo.copy(alpha = 0.55f),
                                    AcademyIndigo.copy(alpha = 0.28f),
                                    AcademyIndigo.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                MathAcademy3DCanvas(
                    modifier = Modifier.fillMaxSize(),
                    graphicsQuality = "HIGH"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = bi(language, "Offline + Verified", "ऑफ़लाइन + सत्यापित"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    LanguageTogglePill(
                        language = language,
                        onToggle = onLanguageChange,
                        modifier = Modifier.testTag("auth_language_toggle")
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = bi(language, "MATHS CHALLENGE", "गणित चुनौती"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bi(
                            language,
                            "The 3D Brain Game • Class 1 to 12",
                            "3D ब्रेन गेम • कक्षा 1 से 12"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmberGold
                    )
                }
            }

            // Auth Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    TabRow(
                        selectedTabIndex = modeTab,
                        containerColor = Color.Transparent
                    ) {
                        Tab(
                            selected = modeTab == 0,
                            onClick = { modeTab = 0 },
                            enabled = existingUsers.isNotEmpty(),
                            modifier = Modifier.testTag("auth_tab_signin"),
                            text = {
                                Text(
                                    bi(language, "Sign In (${existingUsers.size})", "लॉग इन (${existingUsers.size})"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                        Tab(
                            selected = modeTab == 1,
                            onClick = { modeTab = 1 },
                            modifier = Modifier.testTag("auth_tab_create"),
                            text = {
                                Text(
                                    bi(language, "New Account", "नया खाता"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    if (authError != null) {
                        val msg = when (authError) {
                            "INVALID_NAME" -> bi(language, "Enter a name (2–24 characters).", "कृपया 2–24 अक्षरों का नाम दर्ज करें।")
                            "INVALID_PIN" -> bi(language, "PIN must be exactly 4 digits.", "पिन ठीक 4 अंकों का होना चाहिए।")
                            "NAME_TAKEN" -> bi(language, "That name already exists. Try Sign In!", "यह नाम पहले से मौजूद है। लॉग इन करें!")
                            "WRONG_PIN" -> bi(language, "Incorrect 4-digit PIN. Please try again.", "गलत 4-अंकों का पिन। पुनः प्रयास करें।")
                            else -> bi(language, "Please check your details.", "कृपया विवरण जांचें।")
                        }
                        Surface(
                            color = CoralRose.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = msg,
                                color = CoralRose,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (modeTab == 0 && existingUsers.isNotEmpty()) {
                        Text(
                            text = bi(language, "Select Student Profile", "छात्र प्रोफ़ाइल चुनें"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            existingUsers.forEach { profile ->
                                val selected = profile.id == selectedUserId
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) CobaltPrimary else MaterialTheme.colorScheme.outline,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            selectedUserId = profile.id
                                            onClearError()
                                        },
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AvatarBadge(profile.name, profile.avatarIndex, size = 42.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(profile.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                bi(
                                                    language,
                                                    "Class ${profile.classLevel} • ${profile.board} • ${profile.xp} XP",
                                                    "कक्षा ${profile.classLevel} • ${profile.board} • ${profile.xp} XP"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = loginPin,
                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { loginPin = it; onClearError() } },
                            label = { Text(bi(language, "4-Digit PIN", "4-अंकों का पिन")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_pin_input")
                        )

                        Spacer(Modifier.height(18.dp))

                        TactileButton(
                            onClick = { onSignIn(selectedUserId, loginPin) },
                            containerColor = CobaltPrimary,
                            modifier = Modifier.testTag("login_submit_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                bi(language, "Enter Academy", "अकादमी में प्रवेश करें"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    } else {
                        // Create New Local Account
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 24) { name = it; onClearError() } },
                            label = { Text(bi(language, "Student Name", "छात्र का नाम")) },
                            placeholder = { Text(bi(language, "e.g. Aarav", "जैसे: आरव")) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_name_input")
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = regPin,
                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { regPin = it; onClearError() } },
                            label = { Text(bi(language, "Create 4-Digit PIN", "4-अंकों का पिन बनाएं")) },
                            placeholder = { Text("1234") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_pin_input")
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = bi(language, "Select Class (1–12)", "कक्षा चुनें (1–12)"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (cls in 1..12) {
                                FilterChip(
                                    selected = classLevel == cls,
                                    onClick = { classLevel = cls },
                                    label = { Text(bi(language, "Class $cls", "कक्षा $cls")) }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = bi(language, "Syllabus / Board", "बोर्ड / पाठ्यक्रम"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BoardCatalog.boards.forEach { b ->
                                FilterChip(
                                    selected = selectedBoard == b,
                                    onClick = { selectedBoard = b },
                                    label = { Text(b) }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = bi(language, "Avatar Color", "अवतार रंग"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarPalette.forEachIndexed { idx, color ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (avatarIndex == idx) 3.dp else 0.dp,
                                            color = if (avatarIndex == idx) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { avatarIndex = idx }
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        TactileButton(
                            onClick = {
                                onRegister(name, regPin, classLevel, selectedBoard, language, avatarIndex)
                            },
                            containerColor = EmeraldMint,
                            modifier = Modifier.testTag("register_submit_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                bi(language, "Create Account & Play", "खाता बनाएं और खेलें"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = bi(
                            language,
                            "Stored securely on this device using Room SQLite with salted PIN hashing.",
                            "आपका डेटा सुरक्षित रूप से इस डिवाइस में सहेजा जाता है।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
