package com.poem.Screen


import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch


@Composable
fun UserBlockScreen(blockedUserId : String?, username: String?, navController: NavController){

    val scope = rememberCoroutineScope()


    Box(contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Icon
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = "Blocked",
                modifier = Modifier.size(96.dp),
                tint = MaterialTheme.colorScheme.error
            )
//            예) 부적절한 게시글 작성, 허위 정보, 사기 등 피해
            // Title
            Text(
                text = "[${username}]님은 \n부적절한 게시글 작성, 허위 정보, 사기 등 \n ", // Replace with stringResource
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 16.dp),
                textAlign = TextAlign.Center
            )

            // Description
            Text(
                text = "커뮤니티 이용 가이드를 지키지 않아\n 서비스 이용에 제한이 있습니다", // Replace with stringResource
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            // Contact Support Button
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:yt873588@gmail.com?subject=신고문의&body=내용")
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(text = "문의하기") // Replace with stringResource
            }
            Button(
                onClick = {
                    scope.launch {
                        SupabaseManager.supabase.auth.signOut()
                        navController.navigate("login") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(text = "로그인 화면으로 돌아가기")
            }
        }
    }
}