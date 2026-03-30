package com.poem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.poem.Screen.MainScreen
import com.poem.manager.SupabaseManager
import com.poem.ui.theme.PoemTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoemTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        // 앱이 종료될 때(onDestroy) 로그아웃을 처리
        // 코루틴 스코프 내에서 로그아웃 함수 호출
        CoroutineScope(Dispatchers.IO).launch {
            SupabaseManager.logoutUser()
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    Text("gkgk",
        modifier = modifier
    )
}
