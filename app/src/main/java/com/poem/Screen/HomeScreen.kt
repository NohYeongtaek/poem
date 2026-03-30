package com.poem.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.poem.data.PostData
import com.poem.manager.SupabaseManager
import com.poem.viewmodel.HomeViewModel
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    val posts by viewModel.posts.collectAsState()
    val users by viewModel.users.collectAsState()

    val postsCountInfo by viewModel.postCountInfo.collectAsState()

    val isRefreshing by viewModel.isRefreshing.collectAsState()


    // 차단된 사용자 ID 목록
    val blockedUserIds = users.filter { it.is_block }.map { it.id }

    // 게시글 필터링
    val filteredPosts = posts.filter { post ->
        !post.is_block && !blockedUserIds.contains(post.user_id)
    }
    val chunkedPosts = filteredPosts.chunked(2)


    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.fetchData() }
    ) {
        LazyColumn(
            modifier = modifier.fillMaxSize()
                .background(Color(0x45FFFF8D)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chunkedPosts) { postPair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top // 수직 정렬을 위로 설정
                ) {
                    postPair.forEach { post ->
                        val author = users.find { it.id == post.user_id }
                        val nickname = author?.nickname ?: "Unknown"
                        var replyCount by remember { mutableStateOf(0L) }

                        LaunchedEffect(post.id) {
                            replyCount = SupabaseManager.getReplyCountByPostId(post.id)
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f) // 각 카드가 동일한 너비를 차지하도록 설정
                                .clickable {
                                    navController.navigate("post_detail/${post.id}")
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.background(Color.White)
                                    .padding(16.dp)
                            ) {
                                Text(text = "작성자: $nickname")
                                Text(text = "제목: ${post.title}")
                                Text(text = "내용: ${post.content}")
                                Text(text = "좋아요: ${post.suggestion}")
                                Text(text = "댓글: $replyCount")
                            }
                        }
                    }
                }
            }
        }
    }
}