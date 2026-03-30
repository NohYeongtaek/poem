package com.poem.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.poem.data.AgreeTermsData
import com.poem.data.TermsData
import com.poem.manager.SupabaseManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(modifier: Modifier = Modifier,
                   navController: NavHostController) {
    var emailInput by remember { mutableStateOf("") }
    var nicknameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var termsData by remember { mutableStateOf<List<TermsData>>(emptyList()) }
    var agreeTermsData by remember { mutableStateOf<List<AgreeTermsData>>(emptyList()) }
    var currentTermView by remember { mutableStateOf(1) }

    LaunchedEffect(showBottomSheet) {
        if (showBottomSheet) {
            try {
                launch {
                    SupabaseManager.fetchTerms()
                    SupabaseManager.termsStatsFlow.collect { termsData = it }
                }
                launch {
                    SupabaseManager.fetchAgreeTerms()
                    SupabaseManager.agreeTermsStatsFlow.collect { agreeTermsData = it }
                }
            } catch (e: Exception) {
                println("약관 데이터 로드 실패: ${e.message}")
            }
        }
    }

    Box(modifier.fillMaxSize().background(Color(0x45FFFF8D)), contentAlignment = Alignment.Center) {
        Column {
            Text("회원가입", fontSize = 50.sp)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                label = { Text("닉네임") },
                value = nicknameInput,
                onValueChange = { nicknameInput = it },
                singleLine = true,
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, disabledContainerColor = Color.White)
            )
            OutlinedTextField(
                label = { Text("이메일") },
                value = emailInput,
                onValueChange = { emailInput = it },
                singleLine = true,
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, disabledContainerColor = Color.White)
            )
            OutlinedTextField(
                label = { Text("비밀번호") },
                value = passwordInput,
                onValueChange = { passwordInput = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, disabledContainerColor = Color.White)
            )
            Spacer(modifier = Modifier.height(16.dp))
            ElevatedButton(
                onClick = {
                    showBottomSheet = true
                    currentTermView = 1
                },
                enabled = emailInput.isNotBlank() && nicknameInput.isNotBlank() && passwordInput.isNotBlank()
            ) {
                Text("회원가입")
            }
            ElevatedButton(onClick = {
                navController.navigate("login") {
                    popUpTo("register") { inclusive = true }
                    launchSingleTop = true
                }
            }) {
                Text("로그인으로 이동")
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(onDismissRequest = { showBottomSheet = false }, sheetState = sheetState) {
            Column(modifier = Modifier.fillMaxHeight(0.8f).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "개인정보 수집 및 이용 약관 동의",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 30.dp)
                )
                Text(
                    text = when (currentTermView) {
                        1 -> termsData.firstOrNull()?.content ?: "약관 내용을 불러오는 중..."
                        2 -> agreeTermsData.firstOrNull()?.content ?: "약관 내용을 불러오는 중..."
                        else -> ""
                    },
                    modifier = Modifier.verticalScroll(rememberScrollState()).weight(1f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    ElevatedButton(
                        onClick = {
                            if (currentTermView == 1) {
                                currentTermView = 2
                            } else {
                                scope.launch {
                                    try {
                                        SupabaseManager.registerUser(emailInput, nicknameInput, passwordInput)
                                        sheetState.hide()
                                        showBottomSheet = false
                                        // 회원가입 성공 후 로딩 화면으로 이동
                                        navController.navigate("loading") {
                                            popUpTo("register") { inclusive = true }
                                        }
                                    } catch (e: Exception) {
                                        println("회원가입 실패: ${e.message}")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = if (currentTermView == 1) "동의합니다 (1/2)" else "동의(2/2) 후 회원가입",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
