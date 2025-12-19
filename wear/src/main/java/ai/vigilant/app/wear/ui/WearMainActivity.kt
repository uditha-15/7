package ai.vigilant.app.wear.ui

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class WearMainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this)
        tv.text = "VigilantAI Wear"
        setContentView(tv)
    }
}
