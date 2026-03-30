package com.poem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poem.data.PostData
import com.poem.data.UsersData
import com.poem.manager.SupabaseManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch


// presentation logic -
class HomeViewModel : ViewModel() {
    val posts: StateFlow<List<PostData>> = SupabaseManager.postStateFlow
    val users: StateFlow<List<UsersData>> = SupabaseManager.usersStateFlow

    val postCountInfo : MutableStateFlow<String> = MutableStateFlow("")

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        // ViewModel 생성될 때 바로 데이터 불러오기
        fetchData()

//        viewModelScope.launch {
//            posts.map {
//                it.size
//            }.map {
//                "total post count: ${it}"
//            }.collect(postCountInfo)
//        }
    }

    fun fetchData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            SupabaseManager.fetchPost()
            SupabaseManager.fetchUser()
            _isRefreshing.value = false
        }
    }
}


