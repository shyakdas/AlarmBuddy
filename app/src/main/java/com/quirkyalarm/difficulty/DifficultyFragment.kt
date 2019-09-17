package com.quirkyalarm.difficulty

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v7.widget.GridLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.theme.AnimationAdapter
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

class DifficultyFragment : BaseFragment(), View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mDifficultyList: ArrayList<DifficultyModel>
    private var position: Int = 0
    private var themeId: Int = 0
    private lateinit var mActivate: TextView

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int, list: ArrayList<DifficultyModel>): DifficultyFragment {
            fragmentValue = value
            val fragment = DifficultyFragment()
            val args = Bundle()
            args.putInt(QuirkyAlarmConstant.FRAGMENT_POSITION, value)
            args.putParcelableArrayList(QuirkyAlarmConstant.GIF_KEY, list)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_difficulty_label, container, false)
        initViewModel()
        initData()
        initView(view)
        return view
    }

    private fun initView(view: View) {
        mActivate = view.findViewById(R.id.activate)
        mActivate.setOnClickListener(this)
        when (themeId) {
            101 -> view.theme_recycler_view.layoutManager = GridLayoutManager(context, 3)
            102 -> view.theme_recycler_view.layoutManager = GridLayoutManager(context, 4)
            103 -> view.theme_recycler_view.layoutManager = GridLayoutManager(context, 5)
        }
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    // Initialize the Bundle data
    private fun initData() {
        mDifficultyList = arguments?.getParcelableArrayList(QuirkyAlarmConstant.GIF_KEY)!!
        position = arguments?.getInt(QuirkyAlarmConstant.FRAGMENT_POSITION)!!
        if (position >= 0 && position < mDifficultyList.size) {
            themeId = mDifficultyList[position].themeId
            initTheme()
        }
    }

    // Initialize the Theme
    private fun initTheme() {
        themeViewModel.getDifficultyData(themeId).observe(this, Observer { theme ->
            run {
                if (theme != null) {
                    theme_recycler_view.adapter = AnimationAdapter(theme)
                }
            }
        })
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.activate -> {
                activateDifficulty()
            }
        }
    }

    private fun activateDifficulty() {
        themeViewModel.activatedDifficultyLevel(mDifficultyList, themeId)
        activity?.finish()
    }
}