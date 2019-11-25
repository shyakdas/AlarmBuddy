package com.quirkyalarm.privacy

import android.os.Bundle
import android.view.View
import android.webkit.WebView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import kotlinx.android.synthetic.main.activity_privacy.*
import kotlinx.android.synthetic.main.header_layout.*

class PrivacyActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)
        loadPrivacyPolicy()
        initView()
    }

    private fun initView() {
        back_button.setOnClickListener(this)
        delete.visibility = View.GONE
        screen_name.text = getString(R.string.privacy_policy)
    }

    override fun onPositiveButtonClick() {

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