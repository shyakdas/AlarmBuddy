package com.quirkyalarm.theme

import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.GifTabModel


class ThemeFragment : BaseFragment() {

    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mGifList: ArrayList<GifTabModel>

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int, list: ArrayList<GifTabModel>): ThemeFragment {
            fragmentValue = value

            val fragment = ThemeFragment()
            val args = Bundle()
            args.putInt("someInt", value)
            args.putParcelableArrayList("gifList", list)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_theme, container, false)
        initData()
        initView(view)
        initViewModel()
        return view
    }

    private fun initView(view: View) {
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initData() {

    }
}