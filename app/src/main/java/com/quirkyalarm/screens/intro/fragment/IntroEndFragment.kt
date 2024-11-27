package com.quirkyalarm.screens.intro.fragment

import android.content.Intent
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.QuirkyAnalyticsEventsKey
import com.quirkyalarm.utils.SharedPreferenceUtils
import kotlinx.android.synthetic.main.fragment_intro_end.*
import kotlinx.coroutines.ExperimentalCoroutinesApi

class IntroEndFragment : BaseFragment(R.layout.fragment_intro_end) {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun initData() {
        endPrevButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
        endNextButton.setOnClickListener {
            trackClickEvent(QuirkyAnalyticsEventsKey.INTRO_END_BUTTON)
            navigateToHomeActivity()
        }
    }

    @ExperimentalCoroutinesApi
    private fun navigateToHomeActivity() {
        //Setting the sharedPref value, that user is on boarded
        // TODO Need to shift in viewModel
        val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(requireContext())
        sharedPreferenceUtils?.setValue(ConstantsAndStatics.FIRST_TIME_USER, false)
        val intent = Intent(requireActivity(), HomeActivity::class.java)
        startActivity(intent)
        requireActivity().finish()
    }
}