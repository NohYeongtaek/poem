package com.poem.Screen

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.poem.R
import com.poem.manager.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalGlideComposeApi::class)
@SuppressLint("RestrictedApi")
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var isAuthLoggedIn by remember { mutableStateOf(SupabaseManager.supabase.auth.currentSessionOrNull() != null) }
    var backPressedTime by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        SupabaseManager.supabase.auth.sessionStatus.collect { status ->
            isAuthLoggedIn = status is SessionStatus.Authenticated
        }
    }

    // 홈 화면, 로그인 화면, 회원가입 화면에서 뒤로가기 버튼을 처리
    BackHandler(enabled = currentRoute == "home" || currentRoute == "login" || currentRoute == "register") {
        if (System.currentTimeMillis() - backPressedTime > 2000L) {
            Toast.makeText(context, "한 번 더 누르면 종료됩니다.", Toast.LENGTH_SHORT).show()
            backPressedTime = System.currentTimeMillis()
        } else {
            // 앱 종료
            (context as? android.app.Activity)?.finish()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NavHost(
            modifier = Modifier.weight(1f),
            navController = navController,
            startDestination = "loading"
        ) {
            composable("loading") { LoadingScreen(navController = navController) }
            composable("home") { HomeScreen(navController = navController) }
            composable("login") { LoginScreen(navController = navController) }
            composable("write_poem") { WritePoemScreen(navController = navController) }
            composable("my_profile") { MyProfileScreen(navController = navController) }
            composable("register") { RegisterScreen(navController = navController) }
            composable("post_detail/{postId}") { backStackEntry ->
                val postId = backStackEntry.arguments?.getString("postId")
                if (postId != null) {
                    DetailPostScreen(postId = postId, navController = navController)
                }
            }
            composable("user_profile/{userId}") { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                if (userId != null) {
                    UserProfileScreen(userId = userId, navController = navController)
                }
            }
            composable("blocked_user/{id}?name={name}") {
                val blockedUserId = it.arguments?.getString("id")
                val name = it.arguments?.getString("name")
                UserBlockScreen(blockedUserId, name, navController)
            }
            composable("deleted_user/{id}?name={name}") {
                val deletedUserId = it.arguments?.getString("id")
                val name = it.arguments?.getString("name")
                DeletedUserScreen(deletedUserId, name, navController)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x45FFFF8D))
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xBE8D6A4F))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Button(
                onClick = {
                    navController.navigate("home") {
                        // 홈 화면으로 이동 시 모든 이전 백 스택을 비움
                        popUpTo("home") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Transparent
                ),
                interactionSource = remember { MutableInteractionSource() }
            ) {
                Box {
                    val homeIconResId = if (currentRoute == "home") {
                        R.drawable.ic_home
                    } else {
                        R.drawable.ic_home2
                    }
                    Image(
                        painter = painterResource(id = homeIconResId),
                        contentDescription = "홈",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Button(
                onClick = {
                    if (isAuthLoggedIn) {
                        navController.navigate("write_poem")
                    } else {
                        navController.navigate("login") {
                            popUpTo(navController.currentDestination?.route ?: "home") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Transparent
                ),
                interactionSource = remember { MutableInteractionSource() }
            ) {
                Box {
                    val postingIconResId = if (currentRoute == "write_poem") {
                        R.drawable.ic_writepen
                    } else {
                        R.drawable.ic_writepen2
                    }
                    Image(
                        painter = painterResource(id = postingIconResId),
                        contentDescription = "글쓰기",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Button(
                onClick = {
                    if (isAuthLoggedIn) {
                        navController.navigate("my_profile")
                    } else {
                        navController.navigate("login") {
                            popUpTo(navController.currentDestination?.route ?: "home") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Transparent
                ),
                interactionSource = remember { MutableInteractionSource() }
            ) {
                Box {
                    val profileIconResId = if (currentRoute == "my_profile") {
                        R.drawable.ic_profile2
                    } else {
                        R.drawable.ic_profile
                    }
                    Image(
                        painter = painterResource(id = profileIconResId),
                        contentDescription = "프로필",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
