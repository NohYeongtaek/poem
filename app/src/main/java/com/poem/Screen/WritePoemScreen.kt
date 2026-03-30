package com.poem.Screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.poem.data.AddPoemRequest
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import java.util.UUID

@SuppressLint("SuspiciousIndentation")
@Composable
fun WritePoemScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    var titleInput by remember { mutableStateOf("") }
    var contentInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // ✨ 중요한 추가 코드: 화면 진입 시 로그인 상태 확인
    LaunchedEffect(Unit) {
        if (SupabaseManager.supabase.auth.currentUserOrNull() == null) {
            // 로그인 상태가 아니면 로그인 화면으로 이동
            navController.navigate("login") {
                // 이전 스택을 모두 제거하여 사용자가 뒤로가기 버튼으로 이 화면에 돌아올 수 없게 함
                popUpTo(navController.graph.startDestinationId) { inclusive = false }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            // 제목 TextField
            TextField(
                label = { Text("제목", fontSize = 30.sp) },
                value = titleInput,
                onValueChange = { titleInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                textStyle = TextStyle(fontSize = 30.sp)
            )

            // 본문 TextField
            TextField(
                label = { Text("본문") },
                value = contentInput,
                onValueChange = { contentInput = it },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                textStyle = TextStyle(fontSize = 20.sp)
            )
        }

        // 시 올리기 버튼
        Button(
            onClick = {
                scope.launch {
                    val userId = SupabaseManager.supabase.auth.currentUserOrNull()?.id
                    if (userId != null) {
                        SupabaseManager.insertPoem(
                            AddPoemRequest(
                                user_id = userId,
                                title = titleInput,
                                content = contentInput
                            )
                        )
                        navController.popBackStack()
                    } else {
                        // userId가 null인 경우, 다시 로그인 화면으로 이동 (혹시 모를 상황 대비)
                        navController.navigate("login")
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7E6149),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .align(Alignment.BottomCenter)
        ) {
            Text("작성 완료")
        }
    }
}