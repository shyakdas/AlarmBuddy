package com.quirkyalarm.difficulty

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v7.widget.GridLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyLabel
import com.quirkyalarm.theme.AnimationAdapter
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

class DifficultyFragment : BaseFragment(), ItemClickListener {

    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mGifList: ArrayList<DifficultyLabel>
    private var position: Int = 0
    private var themeId: Int = 0

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int, list: ArrayList<DifficultyLabel>): DifficultyFragment {
            fragmentValue = value
            val fragment = DifficultyFragment()
            val args = Bundle()
            args.putInt(QuirkyAlarmConstant.FRAGMENT_POSITION, value)
            args.putParcelableArrayList(QuirkyAlarmConstant.GIF_KEY, list)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_difficulty_label, container, false)
        initViewModel()
        initData()
        initView(view)
        return view
    }

    private fun initView(view: View) {
        if (themeId == 101)
            view.theme_recycler_view.layoutManager = GridLayoutManager(context, 3)
        else if (themeId == 102)
            view.theme_recycler_view.layoutManager = GridLayoutManager(context, 4)
        else if (themeId == 103)
            view.theme_recycler_view.layoutManager = GridLayoutManager(context, 5)
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    // Initialize the Bundle data
    private fun initData() {
        mGifList = arguments?.getParcelableArrayList(QuirkyAlarmConstant.GIF_KEY)!!
        position = arguments?.getInt(QuirkyAlarmConstant.FRAGMENT_POSITION)!!
        themeId = mGifList[position].themeId
        initTheme()
    }

    // Initialize the Theme
    private fun initTheme() {
        themeViewModel.themeDifficulty(themeId).observe(this, Observer { theme ->
            run {
                if (theme != null) {
                    theme_recycler_view.adapter = AnimationAdapter(theme, this)
                }
            }
        })
    }

    override fun onItemClick(position: Int) {

    }
}