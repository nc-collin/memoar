package com.memoar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.memoar.app.presentation.navigation.MemoarNavGraph
import com.memoar.app.presentation.theme.MemoarTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemoarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MemoarTheme.colors.background
                ) {
                    MemoarNavGraph()
                }
            }
        }
    }
}
