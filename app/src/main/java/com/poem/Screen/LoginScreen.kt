package com.poem.Screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.poem.manager.SupabaseManager
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(
        modifier.fillMaxSize().background(Color(0x45FFFF8D)),
        contentAlignment = Alignment.Center
    ) {
        Column {
            Text("로그인", fontSize = 50.sp)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                label = { Text("이메일") },
                value = emailInput,
                onValueChange = { emailInput = it },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                )
            )
            OutlinedTextField(
                label = { Text("비밀번호") },
                value = passwordInput,
                onValueChange = { passwordInput = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            ElevatedButton(
                onClick = {
                    scope.launch {
                        try {
                            SupabaseManager.loginUser(emailInput, passwordInput)
                            // 로그인 성공 후 로딩 화면으로 이동
                            navController.navigate("loading") {
                                popUpTo("login") { inclusive = true }
                            }
                        } catch (e: Exception) {
                            println("로그인 실패: ${e.message}")
                            Toast.makeText(context, "잘못된 이메일, 비밀번호 입니다\n다시 입력해주세요", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = emailInput.isNotBlank() && passwordInput.isNotBlank()
            ) {
                Text("로그인")
            }
            ElevatedButton(onClick = {
                navController.navigate("register") {
                    popUpTo("login") { inclusive = true }
                    launchSingleTop = true
                }
            }) {
                Text("회원가입으로 이동")
            }
        }
    }
}
