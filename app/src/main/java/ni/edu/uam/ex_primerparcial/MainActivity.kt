package ni.edu.uam.ex_primerparcial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ni.edu.uam.ex_primerparcial.ui.AttendanceScreen
import ni.edu.uam.ex_primerparcial.ui.theme.Ex_primerparcialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ex_primerparcialTheme {
                AttendanceScreen()
            }
        }
    }
}
