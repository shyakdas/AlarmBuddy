package com.quirkyalarm.theme.difficulty

import android.os.Bundle
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import kotlinx.android.synthetic.main.header_layout.*

class DifficultyActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difficulty)
        viewVisibilityGone(delete)
        screen_name.text = getString(R.string.difficulty)
    }
}