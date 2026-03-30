package com.poem.manager

import com.poem.data.AddPoemRequest
import com.poem.data.AddReplyRequest
import com.poem.data.AgreeTermsData
import com.poem.data.LikesData
import com.poem.data.PostData
import com.poem.data.ReplyData
import com.poem.data.TermsData
import com.poem.data.UsersData
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object SupabaseManager {

    val supabase = createSupabaseClient(
        supabaseUrl = "https://yzgvabkxlhyzswixvila.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inl6Z3ZhYmt4bGh5enN3aXh2aWxhIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQ4MjE2NzIsImV4cCI6MjA5MDM5NzY3Mn0.y-HdyZIXNQS88CRRq6xHjxgWKwj0KJbyn0Lo0gu4zM8"
    ) {
        install(Auth.Companion)
        install(Postgrest.Companion)
        //install other modules
    }


    var postStateFlow = MutableStateFlow(listOf<PostData>())
    var usersStateFlow = MutableStateFlow(listOf<UsersData>())

    var termsStatsFlow = MutableStateFlow(listOf<TermsData>())
    var agreeTermsStatsFlow = MutableStateFlow(listOf<AgreeTermsData>())

    //개인 정보 보호 정책
    suspend fun fetchTerms() {
        val terms = supabase.from("terms").select {
        }.decodeList<TermsData>()
        termsStatsFlow.emit(terms)
    }
    //약관 동의
    suspend fun fetchAgreeTerms() {
        val terms = supabase.from("agreeTerms").select {
        }.decodeList<AgreeTermsData>()
        agreeTermsStatsFlow.emit(terms)
    }
    //포스트
    suspend fun fetchPost() {
        val posts = supabase.from("post").select {
            filter { PostData::is_block eq false }
            order(column = "created_at", order = Order.DESCENDING)
        }.decodeList<PostData>()
        postStateFlow.emit(posts)
    }

    suspend fun fetchUser() {
        val users = supabase.from("users").select().decodeList<UsersData>()
        usersStateFlow.emit(users)
    }

//로그인
    suspend fun fetchUser(id: String): UsersData{
        val user = supabase.from("users").select() {
            filter {
                UsersData::id eq id
            }
        }.decodeSingle<UsersData>()
        return user
    }
//회원탈퇴deleted_at now()로
    suspend fun deleteUser(id: String) {
        supabase.from("users").update(mapOf("deleted_at" to "now()")) {
            filter {
                UsersData::id eq id
            }
        }
    }

    // 현재 로그인된 사용자의 차단 상태를 확인하는 함수
    suspend fun isCurrentUserBlocked(): Boolean {
        val currentUserId = supabase.auth.currentUserOrNull()?.id
        return if (currentUserId != null) {
            val user = fetchUser(currentUserId)
            user.is_block
        } else {
            false // 로그인 상태가 아니면 차단되지 않은 것으로 간주
        }
    }

    suspend fun registerUser(email: String, nickname: String, password: String) {
        val user = supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
            this.data = buildJsonObject {
                put("nickname", nickname)
            }
        }
    }
    suspend fun loginUser(email: String, password: String){
        val user = supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }
    //로그아웃
    suspend fun logoutUser() {
        supabase.auth.signOut()
    }

    // 특정 유저가 작성한 게시물 수를 가져오는 함수 추가
    suspend fun getPostCountByUserId(userId: String): Long {
        val postCount = supabase.from("post").select {
            filter {
                PostData::user_id eq userId
            }
            count(Count.EXACT)
        }.countOrNull()
        return postCount ?: 0L
    }

    //  특정 게시글의 댓글 수를 가져오는 함수
    suspend fun getReplyCountByPostId(postId: Int): Long {
        val replyCount = supabase.from("reply").select {
            filter {
                ReplyData::postId eq postId // 'post_id' 대신 'postId'로 수정
            }
            count(Count.EXACT)
        }.countOrNull()
        return replyCount ?: 0L
    }


    // 추천(suggestion) 토글 함수
    suspend fun toggleSuggestion(postId: String, isAdd: Boolean) {
        // 기존 게시물 데이터 조회
        val currentPost = supabase.from("post").select {
            filter {
                PostData::id eq postId
            }
        }.decodeSingle<PostData>()

        // 추천 수 업데이트
        val newSuggestionCount = if (isAdd) currentPost.suggestion + 1 else currentPost.suggestion - 1

        // 데이터베이스에 업데이트
        supabase.from("post").update(
            mapOf("suggestion" to newSuggestionCount)
        ) {
            filter {
                PostData::id eq postId
            }
        }
    }
    // 좋아요 토글 함수 (likes 테이블 사용)
    suspend fun toggleLike(postId: Int, userId: String) {
        // 좋아요를 이미 눌렀는지 확인
        val existingLike = supabase.from("likes").select {
            filter {
                and {
                    eq("post_id", postId)
                    eq("user_id", userId)
                }
            }
        }.decodeList<LikesData>() // LikeData는 likes 테이블에 맞는 데이터 클래스를 새로 만들어야 합니다.

        if (existingLike.isEmpty()) {
            // 좋아요가 없으면 LikeData 객체를 생성하여 삽입
            val newLike = LikesData(
                userId = userId,
                postId = postId
            )
            supabase.from("likes").insert(newLike)
            println("게시물 $postId 에 사용자 $userId 가 좋아요를 추가했습니다.")
        } else {
            // 좋아요가 있으면 삭제
            supabase.from("likes").delete {
                filter {
                    and {
                        eq("post_id", postId)
                        eq("user_id", userId)
                    }
                }
            }
            println("게시물 $postId 에 사용자 $userId 가 좋아요를 취소했습니다.")
        }

        // `post` 테이블의 suggestion 카운트 업데이트
        val newLikeCount = supabase.from("likes").select {
            filter {
                eq("post_id", postId)
            }
            count(Count.EXACT)
        }.countOrNull() ?: 0L

        supabase.from("post").update(
            mapOf("suggestion" to newLikeCount.toInt())
        ) {
            filter {
                eq("id", postId)
            }
        }
    }

    //글쓰기
    suspend fun insertPoem(request: AddPoemRequest) {
        try {
            supabase.from("post").insert(request)
            // 시 추가 성공 후, 최신 시 목록을 다시 불러와서 StateFlow 갱신
            fetchPost()
        } catch (e: Exception) {
            println("시 추가 중 오류 발생: ${e.message}")
        }
    }

    // 댓글을 Supabase에 추가하는 함수
    suspend fun addReply(request: AddReplyRequest) {
        try {
            supabase.from("reply").insert(request)
            println("댓글이 추가되었습니다: ${request.content}")
        } catch (e: Exception) {
            println("댓글 추가 중 오류 발생: ${e.message}")
        }
    }
    // 특정 게시물의 댓글 목록을 가져오는 함수
    suspend fun getRepliesByPostId(postId: Int): List<ReplyData> {
        return try {
            supabase.from("reply").select {
                filter {
                    ReplyData::postId eq postId //
                }
                order(column = "created_at", order = Order.DESCENDING) // 최신 댓글이 위에 오도록 정렬
            }.decodeList<ReplyData>()
        } catch (e: Exception) {
            println("댓글 목록 로딩 중 오류 발생: ${e.message}")
            emptyList()
        }
    }
}