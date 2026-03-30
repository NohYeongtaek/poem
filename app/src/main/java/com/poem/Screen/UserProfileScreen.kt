package com.poem.Screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.poem.data.PostData
import com.poem.data.UsersData
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun UserProfileScreen(modifier: Modifier = Modifier, userId: String, navController: NavController) {

    var userData by remember { mutableStateOf<UsersData?>(null) }
    var postCount by remember { mutableStateOf(0L) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 사용자 데이터와 게시물 개수 불러오기
    LaunchedEffect(userId) {
        scope.launch {
            try {
                // 1. Supabase에서 사용자 정보 가져오기
                val fetchedUser = SupabaseManager.fetchUser(userId)

                // 2. 사용자가 삭제되었는지 확인
                if (fetchedUser.deleted_at != null) {
                    // 3. 삭제된 사용자인 경우, DeletedUserScreen으로 이동
                    navController.navigate("deleted_user/${fetchedUser.id}?name=${fetchedUser.nickname}") {
                        // 기존 화면을 백 스택에서 제거하여 뒤로 가기를 막음
                        popUpTo("user_profile/{userId}") { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    // 4. 삭제되지 않은 경우, 데이터를 상태 변수에 저장하고 게시물 수 불러오기
                    userData = fetchedUser
                    postCount = SupabaseManager.getPostCountByUserId(userId)
                }
            } catch (e: Exception) {
                println("사용자 데이터 로드 실패: ${e.message}")
            }
        }
    }

    // UI 로직: userData가 null이면 로딩 상태를 표시
    if (userData == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // userData가 null이 아닐 때만 프로필 UI 표시
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
            TextButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:yt873588@gmail.com?subject=신고&body=신고내용: ")
                    }
                    context.startActivity(intent)
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Report,
                    contentDescription = "신고",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("신고하기")
            }
        }
    }
}