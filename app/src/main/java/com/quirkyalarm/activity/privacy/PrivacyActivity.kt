package com.quirkyalarm.activity.privacy

import android.os.Bundle
import android.view.View
import android.webkit.WebView
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import kotlinx.android.synthetic.main.activity_privacy.*
import kotlinx.android.synthetic.main.header_layout.*

class PrivacyActivity : BaseActivity(R.layout.activity_privacy), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadPrivacyPolicy()
        initView()
    }

    override fun initViewModel() {
        // No Need
    }

     override fun initView() {
        back_button.setOnClickListener(this)
        delete.visibility = View.GONE
        screen_name.text = getString(R.string.privacy_policy)
    }

    override fun initAlarmManager() {

    }

    private fun loadPrivacyPolicy() {
        val webView: WebView = privacy_policy_view as WebView
        webView.loadUrl("file:///android_asset/privacy.html")
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.back_button -> onBackPressed()
        }
    }
}