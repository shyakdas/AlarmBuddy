package com.quirkyalarm.screens.intro.activity

import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import androidx.activity.viewModels
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseActivity
import com.quirkyalarm.screens.intro.adapter.IntroductionViewPagerAdapter
import com.quirkyalarm.screens.intro.viewmodel.IntroductionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_introduction.*
import kotlinx.coroutines.ExperimentalCoroutinesApi

@ExperimentalCoroutinesApi
@AndroidEntryPoint
class IntroductionActivity : BaseActivity(R.layout.activity_introduction) {

    private val introductionViewModel by viewModels<IntroductionViewModel> { defaultViewModelProviderFactory }

    @ExperimentalCoroutinesApi
    private lateinit var pagerAdapter: IntroductionViewPagerAdapter
    private lateinit var dots: Array<TextView?>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        initThemeAndDifficultyData()
        initData()
    }

    private fun initThemeAndDifficultyData() {
        introductionViewModel.saveTheme()
        introductionViewModel.saveDifficulty()
    }

    override fun initView() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        val window: Window = window
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.TRANSPARENT
    }

    private fun initData() {
        addBottomDots(0)
        pagerAdapter = IntroductionViewPagerAdapter(supportFragmentManager)
        introductionViewPager.adapter = pagerAdapter
        //  viewpager change listener
        val viewPagerPageChangeListener: OnPageChangeListener = object : OnPageChangeListener {
            override fun onPageSelected(position: Int) {
                if (position == 2) {
                    indicatorContainer.visibility = View.GONE
                } else
                    addBottomDots(position)
            }

            override fun onPageScrolled(arg0: Int, arg1: Float, arg2: Int) {}
            override fun onPageScrollStateChanged(arg0: Int) {}
        }
        introductionViewPager.addOnPageChangeListener(viewPagerPageChangeListener)
    }

    private fun addBottomDots(currentPage: Int) {
        dots = arrayOfNulls(4)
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
}