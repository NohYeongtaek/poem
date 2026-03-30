package com.poem.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

@Composable
fun LoadingScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x45FFFF8D)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text("사용자 정보 확인 중...")
    }

    LaunchedEffect(Unit) {
        SupabaseManager.supabase.auth.sessionStatus.collect { status ->
            when (status) {
                is SessionStatus.Authenticated -> {
                    val authUserId = status.session.user?.id
                    if (authUserId != null) {
                        try {
                            val user = SupabaseManager.fetchUser(authUserId)
                            if (user.is_block) {
                                SupabaseManager.logoutUser()
                                navController.navigate("blocked_user/${user.id}?name=${user.nickname}") {
                                    popUpTo("loading") { inclusive = true }
                                }
                            } else if (user.deleted_at != null) {
                                SupabaseManager.logoutUser()
                                navController.navigate("deleted_user/${user.id}?name=${user.nickname}") {
                                    popUpTo("loading") { inclusive = true }
                                }
                            } else {
                                navController.navigate("home") {
                                    popUpTo("loading") { inclusive = true }
                                }
                            }
                        } catch (e: Exception) {
                            println("사용자 상태 확인 중 오류 발생: ${e.message}")
                            // 사용자 데이터 로드 실패 시 로그인 화면으로 이동
                            navController.navigate("login") {
                                popUpTo("loading") { inclusive = true }
                            }
                        }
                    }
                }
                is SessionStatus.NotAuthenticated -> {
                    // 로그인되지 않은 사용자는 로그인 화면으로 이동하도록 수정
                    navController.navigate("login") {
                        popUpTo("loading") { inclusive = true }
                    }
                }
                is SessionStatus.Initializing -> {
                }
                is SessionStatus.RefreshFailure -> {
                    SupabaseManager.logoutUser()
                    navController.navigate("login") {
                        popUpTo("loading") { inclusive = true }
                    }
                }
            }
        }
    }
}
