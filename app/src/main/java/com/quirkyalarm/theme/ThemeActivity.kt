package com.quirkyalarm.theme

import android.os.Bundle
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import kotlinx.android.synthetic.main.header_layout.*

class ThemeActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theme)
        screen_name.text = getString(R.string.animation)
    }

    // OnClick of item
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button ->
                navigateBack()
        }
    }

    private fun navigateBack() {
        onBackPressed()
    }
}
