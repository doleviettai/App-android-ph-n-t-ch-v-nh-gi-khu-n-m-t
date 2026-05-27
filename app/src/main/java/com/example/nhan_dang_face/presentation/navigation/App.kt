package com.example.nhan_dang_face.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nhan_dang_face.presentation.screens.*

@Composable
fun App(navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { 3 })

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> WelcomeScreen()
                1 -> InstructionScreen1()
                2 -> InstructionScreen2(onStartClick = {
                     navController.navigate("camera")
                })
            }
        }

        // Indicator nằm dưới cùng, giữa màn hình, cách mép dưới một đoạn
        CustomPagerIndicator(
            pagerState = pagerState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        )

    }
}

