package com.quirkyalarm.activity.introduction

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.quirkyalarm.R
import com.quirkyalarm.activity.base.BaseActivity
import com.quirkyalarm.activity.home.HomeActivity
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.SharedPreferenceUtils
import kotlinx.android.synthetic.main.activity_introduction.*
import kotlinx.android.synthetic.main.fragment_intro_difficulty.*


class IntroductionActivity : BaseActivity(R.layout.activity_introduction), View.OnClickListener {
    private lateinit var introductionViewModel: IntroductionViewModel
    private lateinit var pagerAdapter: IntroductionViewPagerAdapter
    private lateinit var dots: Array<TextView?>
    private lateinit var layouts: IntArray

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        initData()
    }

    override fun initView() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        val window: Window = window
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.TRANSPARENT
    }

    private fun initData() {
        layouts = intArrayOf(
            R.layout.fragment_intro_puzzle,
            R.layout.fragment_intro_animaition,
            R.layout.fragment_intro_difficulty
        )
        addBottomDots(0)
        pagerAdapter = IntroductionViewPagerAdapter(layouts, this)
        introductionViewPager.adapter = pagerAdapter

        //  viewpager change listener
        val viewPagerPageChangeListener: OnPageChangeListener = object : OnPageChangeListener {
            override fun onPageSelected(position: Int) {
                addBottomDots(position)
                if (position == 2) {
                    letStart.setOnClickListener(this@IntroductionActivity)
                }
            }

            override fun onPageScrolled(arg0: Int, arg1: Float, arg2: Int) {}
            override fun onPageScrollStateChanged(arg0: Int) {}
        }
        introductionViewPager.addOnPageChangeListener(viewPagerPageChangeListener)
    }

    private fun addBottomDots(currentPage: Int) {
        dots = arrayOfNulls(layouts.size)
        val colorsActive = resources.getIntArray(R.array.array_dot_active)
        val colorsInactive = resources.getIntArray(R.array.array_dot_inactive)
        indicatorContainer.removeAllViews()
        for (i in dots.indices) {
            dots[i] = TextView(this)
            dots[i]?.text = Html.fromHtml("&#8226;")
            dots[i]?.textSize = 40f
            dots[i]?.setTextColor(colorsInactive[currentPage])
            indicatorContainer.addView(dots[i])
        }
        if (dots.isNotEmpty()) dots[currentPage]?.setTextColor(colorsActive[currentPage])
    }

    override fun initViewModel() {
        introductionViewModel = ViewModelProvider(
            this,
            defaultViewModelProviderFactory
        ).get(IntroductionViewModel::class.java)
    }

    override fun initAlarmManager() {
        // No need
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.letStart -> navigateToHomeActivity()
        }
    }

    private fun navigateToHomeActivity() {
        //Setting the sharedPref value, that user is on boarded
        val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(this)
        sharedPreferenceUtils?.setValue(QuirkyAlarmConstant.FIRST_TIME_USER, false)
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}