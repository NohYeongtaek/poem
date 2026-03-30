// DetailPostScreen.kt

package com.poem.Screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.poem.data.AddReplyRequest
import com.poem.data.LikesData
import com.poem.data.PostData
import com.poem.data.ReplyData
import com.poem.data.UsersData
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPostScreen(postId: String, navController: NavController) {

    LaunchedEffect(Unit) {
        if (SupabaseManager.supabase.auth.currentSessionOrNull() == null) {
            navController.navigate("login") {
                popUpTo(navController.graph.startDestinationId) { inclusive = false }
            }
        }
    }

    var postData by remember { mutableStateOf<PostData?>(null) }
    var userData by remember { mutableStateOf<UsersData?>(null) }
    var replyCount by remember { mutableStateOf(0L) }

    //ModalBottomSheet 모달 바텀시트
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }

    var replyInput by remember { mutableStateOf<String>("") }
    var replies by remember { mutableStateOf(emptyList<ReplyData>()) }

    LaunchedEffect(showBottomSheet) {
        if (showBottomSheet && postId.isNotEmpty()) {
            val postIdInt = postId.toIntOrNull() // String을 Int로 변환
            if (postIdInt != null) {
                replies = SupabaseManager.getRepliesByPostId(postIdInt) // 변환된 Int 값을 전달
            }
        }
    }

    // LaunchedEffect를 사용하여 postId가 변경될 때마다 데이터 불러오기
    LaunchedEffect(postId) {
        // Supabase에서 postId에 해당하는 게시물 데이터 가져오기
        val fetchedPosts = SupabaseManager.supabase.from("post").select {
            filter { PostData::id eq postId }
        }.decodeList<PostData>()

        postData = fetchedPosts.firstOrNull()

        if (postData != null) {
            // 게시물 작성자의 사용자 정보 가져오기
            val fetchedUsers = SupabaseManager.supabase.from("users").select {
                filter { UsersData::id eq postData!!.user_id }
            }.decodeList<UsersData>()
            userData = fetchedUsers.firstOrNull()

            replyCount = SupabaseManager.getReplyCountByPostId(postData!!.id)
        }
    }

    // 좋아요 관련 상태
    var isLiked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val currentUserId = SupabaseManager.supabase.auth.currentUserOrNull()?.id // 현재 로그인된 사용자 ID

    LaunchedEffect(postId, currentUserId) {
        if (postId.isNotEmpty() && currentUserId != null) {
            // 좋아요 카운트 불러오기
            val post = SupabaseManager.supabase.from("post").select {
                filter { PostData::id eq postId.toInt() }
            }.decodeSingle<PostData>()
            likeCount = post.suggestion

            // 현재 사용자가 좋아요를 눌렀는지 확인
            val existingLike = SupabaseManager.supabase.from("likes").select {
                filter {
                    and {
                        eq("post_id", postId.toInt())
                        eq("user_id", currentUserId)
                    }
                }
            }.decodeList<LikesData>()
            isLiked = existingLike.isNotEmpty()
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (postData != null) {
            Text(
                text = "작성자: ${userData?.nickname ?: "Unknown"}",
                modifier = Modifier.clickable(onClick = {
                    userData?.id?.let { userId ->
                        navController.navigate("user_profile/$userId")
                    }
                })
            )
            Text(text = "작성일: ${postData!!.created_at}")
            Text(text = "수정일: ${postData?.updated_at ?: ""} ")
            Text(text = "제목: ${postData!!.title}")
            Text(text = "내용: ${postData!!.content}")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconToggleButton(
                    checked = isLiked,
                    onCheckedChange = { checked ->
                        coroutineScope.launch {
                            currentUserId?.let { userId ->
                                postData?.id?.let {
                                    SupabaseManager.toggleLike(it, userId)
                                    // 상태 업데이트 (UI를 즉시 반영)
                                    isLiked = checked
                                    likeCount += if (checked) 1 else -1
                                }
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.Favorite,
                        contentDescription = "좋아요",
                        tint = if (isLiked) Color.Red else Color.Gray
                    )
                }
                Text(text = "$likeCount")

                Spacer(modifier = Modifier.width(16.dp))


                IconButton(
                    onClick = {
                        showBottomSheet = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Comment,
                        contentDescription = "댓글",
                        tint = Color.Gray
                    )
                }
                Text(text = "$replyCount")
            }
        } else {
            Text(text = "게시물 데이터를 불러오는 중...")
        }
    }
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) {
                        showBottomSheet = false
                    }
                }
            },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.6f)
                    .padding(16.dp), // 패딩 추가
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "댓글",
                    // Modifier.fillMaxWidth()
                    // .padding(bottom = 16.dp)
                )

                // 댓글 목록
                LazyColumn(
                    modifier = Modifier.weight(1f) // 댓글 목록이 남은 공간을 모두 차지하도록 함
                ) {
                    items(replies) { reply ->
                        ReplyItem(reply = reply) // ReplyItem 컴포저블을 아래에 구현
                    }
                }

                // 댓글 입력 필드
                TextField(
                    value = replyInput,
                    onValueChange = { replyInput = it },
                    label = { Text("댓글을 입력해주세요") },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                // 댓글 전송 로직
                                scope.launch {
                                    // 사용자와 게시물 정보가 유효한지 확인
                                    val userId = currentUserId
                                    val postIdInt = postId.toIntOrNull()
                                    if (userId != null && postIdInt != null && replyInput.isNotEmpty()) {
                                        // AddReplyRequest 객체를 생성하여 전달
                                        SupabaseManager.addReply(
                                            request = AddReplyRequest(
                                                user_id = userId,
                                                content = replyInput,
                                                post_id = postIdInt
                                            )
                                        )
                                        // 팝업 창 내에서 댓글 수 갱신
                                        replies = SupabaseManager.getRepliesByPostId(postIdInt)
                                        // 전체 창에서 댓글 수 갱신
                                        replyCount = SupabaseManager.getReplyCountByPostId(postIdInt)
                                        replyInput = "" // 댓글 전송 후 입력창 비우기
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Comment,
                                contentDescription = "댓글 전송"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    // ⭐ TextField의 스타일을 변경하는 부분입니다.
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x637E6149), // 포커스 시 배경색
                        unfocusedContainerColor = Color(0x637E6149), // 포커스 없을 때 배경색
                        disabledContainerColor = Color(0x637E6149), // 비활성화 시 배경색
                        focusedIndicatorColor = Color.Transparent,    // 포커스 시 밑줄 색 (투명)
                        unfocusedIndicatorColor = Color.Transparent,  // 포커스 없을 때 밑줄 색 (투명)
                        disabledIndicatorColor = Color.Transparent    // 비활성화 시 밑줄 색 (투명)
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }
    }
}

// 미리보기 함수 수정 (navController를 전달해야 함)
@Preview(showBackground = true)
@Composable
fun DetailPostScreenPreview() {
    val navController = rememberNavController()
    DetailPostScreen(postId = "임의의_게시물_ID", navController = navController)
}

@Composable
fun ReplyItem(reply: ReplyData) {
    var userNickname by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(reply.userId) {
        try {
            val user = SupabaseManager.fetchUser(reply.userId)
            userNickname = user.nickname
        } catch (e: Exception) {
            // 사용자 정보 로딩 실패
            userNickname = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = userNickname ?: "Unknown",
                color = Color.Gray
            )
            Text(text = reply.createdAt, color = Color.Gray)
        }
        Text(text = reply.content, modifier = Modifier.padding(top = 4.dp))
    }
}