package com.quirkyalarm.theme

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import kotlinx.android.synthetic.main.fragment_theme.view.*


class MyPagerFragment : BaseFragment() {


    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int): MyPagerFragment {
            fragmentValue = value
            val fragment = MyPagerFragment()
            val args = Bundle()
            args.putInt("someInt", value)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_theme, container, false)
        view.fragment_name.text = fragmentValue.toString()
        return view
    }
}