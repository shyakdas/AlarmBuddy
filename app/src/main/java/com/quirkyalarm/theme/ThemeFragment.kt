package com.quirkyalarm.theme

import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.GifTab
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY


class ThemeFragment : BaseFragment() {

    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mGifList: ArrayList<GifTab>
    private var position: Int = 0
    private lateinit var mThemeName: TextView

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int, list: ArrayList<GifTab>): ThemeFragment {
            fragmentValue = value

            val fragment = ThemeFragment()
            val args = Bundle()
            args.putInt(FRAGMENT_POSITION, value)
            args.putParcelableArrayList(GIF_KEY, list)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_theme, container, false)
        initView(view)
        initData()
        initViewModel()
        return view
    }

    private fun initView(view: View) {
        mThemeName = view.findViewById(R.id.theme_name)
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initData() {
        mGifList = arguments?.getParcelableArrayList(GIF_KEY)!!
        position = arguments?.getInt(FRAGMENT_POSITION)!!
        mThemeName.text = mGifList[position].themeName
    }
}