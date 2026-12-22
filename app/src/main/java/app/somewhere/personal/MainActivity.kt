package app.somewhere.personal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.somewhere.personal.data.SomewhereViewModel
import app.somewhere.personal.ui.SomewhereApp

class MainActivity : ComponentActivity() {
    private val viewModel: SomewhereViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SomewhereApp(viewModel)
        }
    }
}
