package com.quirkyalarm.screens.intro.fragment

import android.content.Intent
import android.view.View
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.utils.ConstantsAndStatics
import com.quirkyalarm.utils.SharedPreferenceUtils
import com.quirkyalarm.widget.imageutil.QAImageUtil
import kotlinx.android.synthetic.main.fragment_intro_difficulty.*
import kotlinx.coroutines.ExperimentalCoroutinesApi

class IntroDifficultyFragment : BaseFragment(R.layout.fragment_intro_difficulty),
    View.OnClickListener {

    override fun initData() {
        letStart.setOnClickListener(this)
        QAImageUtil.loadGif(slideImageView, R.drawable.slide3, null)
    }

    @ExperimentalCoroutinesApi
    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.letStart -> navigateToHomeActivity()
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