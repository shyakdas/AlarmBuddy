package com.quirkyalarm.screens.intro.fragment

import android.content.Intent
import android.view.View
import com.bumptech.glide.Glide
import com.quirkyalarm.R
import com.quirkyalarm.screens.home.activity.HomeActivity
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.utils.QuirkyAlarmConstant
import com.quirkyalarm.utils.SharedPreferenceUtils
import kotlinx.android.synthetic.main.fragment_intro_difficulty.*

class IntroDifficultyFragment : BaseFragment(R.layout.fragment_intro_difficulty),
    View.OnClickListener {

    companion object {

    }

    override fun initViewModel() {
        // TODO Need to delete
    }

    override fun initData() {
        letStart.setOnClickListener(this)
        Glide.with(this).asGif().load(R.drawable.slide3)
            .into(slideImageView)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.letStart -> navigateToHomeActivity()
        }
    }

    private fun navigateToHomeActivity() {
        //Setting the sharedPref value, that user is on boarded
        val sharedPreferenceUtils = SharedPreferenceUtils.getInstance(requireContext())
        // TODO Need to shift in viewModel
      //  sharedPreferenceUtils?.setValue(QuirkyAlarmConstant.FIRST_TIME_USER, false)
        val intent = Intent(requireActivity(), HomeActivity::class.java)
        startActivity(intent)
        requireActivity().finish()
    }
}