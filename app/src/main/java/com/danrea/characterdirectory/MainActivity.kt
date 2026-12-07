package com.danrea.characterdirectory

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.danrea.characterdirectory.ui.navigation.RickAndMortyNavigation
import com.danrea.characterdirectory.ui.theme.CharacterDirectoryTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CharacterDirectoryTheme {
                RickAndMortyNavigation()
            }
        }
    }
}
