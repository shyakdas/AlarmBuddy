package com.quirkyalarm.theme

import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import kotlinx.android.synthetic.main.fragment_theme.view.*


class ThemeFragment : BaseFragment() {

    private lateinit var themeViewModel: ThemeViewModel

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int): ThemeFragment {
            fragmentValue = value
            val fragment = ThemeFragment()
            val args = Bundle()
            args.putInt("someInt", value)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_theme, container, false)
        initView(view)
        initViewModel()
        initData()
        return view
    }

    private fun initView(view: View) {
        view.fragment_name.text = arguments?.getInt("someInt").toString()
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initData() {

    }
}