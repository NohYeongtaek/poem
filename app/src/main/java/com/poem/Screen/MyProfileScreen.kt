package com.poem.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.poem.data.UsersData
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MyProfileScreen(modifier: Modifier = Modifier, navController: NavController) {
    var userData by remember { mutableStateOf<UsersData?>(null) }
    var postCount by remember { mutableStateOf(0L) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val currentUserId = SupabaseManager.supabase.auth.currentUserOrNull()?.id
        if (currentUserId != null) {
            userData = SupabaseManager.fetchUser(currentUserId)
            postCount = SupabaseManager.getPostCountByUserId(currentUserId)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth()
            .padding(end = 10.dp),
            horizontalAlignment = Alignment.End) {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val currentUserId = SupabaseManager.supabase.auth.currentUserOrNull()?.id
                        if (currentUserId != null) {
                            try {
                                SupabaseManager.deleteUser(currentUserId)
                                SupabaseManager.logoutUser()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                    launchSingleTop = true
                                }
                            } catch (e: Exception) {
                                println("회원 탈퇴 실패: ${e.message}")
                            }
                        }
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xBE8D6A4F),
                    contentColor = Color.Black
                ),
                border = null
            ) {
                Text("회원탈퇴", color = Color.White)
            }
        }

        GlideImage(
            model = "https://static.cdn.kmong.com/gigs/2syJC1722251676.jpg",
            contentDescription = null,
            modifier = Modifier
                .size(300.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.size(30.dp))
        Text(
            text = "작성자: ${userData?.nickname ?: "Unknown"}"
        )
        Text(
            text = "작성한 글: ${postCount} 개",
            modifier = Modifier.clickable(onClick = {})
        )

        OutlinedButton(
            onClick = {
                scope.launch {
                    SupabaseManager.logoutUser()
                    navController.navigate("loading") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xBE8D6A4F),
                contentColor = Color.Black
            ),
            border = null
        ) {
            Text("로그아웃", color = Color.White)
        }

    }
}
