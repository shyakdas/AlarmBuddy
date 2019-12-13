package com.quirkyalarm.difficulty

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_DIFFICULTY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.REQUEST_CODE_FOR_DIFFICULTY_LEVEL
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

class DifficultyFragment : BaseFragment(), View.OnClickListener, ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mDifficultyList: ArrayList<DifficultyModel>
    private var position: Int = 0
    private var difficultiesId: Int = 0
    private lateinit var mActivate: TextView
    private lateinit var mCurrentActivate: TextView
    private lateinit var themeModel: ThemeModel
    private lateinit var mEasyItemList: ArrayList<ThemeItemModel>
    private lateinit var mMediumItemList: ArrayList<ThemeItemModel>
    private lateinit var mHardItemList: ArrayList<ThemeItemModel>

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(
            value: Int,
            list: ArrayList<DifficultyModel>,
            themeModel: ThemeModel
        ): DifficultyFragment {
            fragmentValue = value
            val fragment = DifficultyFragment()
            val args = Bundle()
            args.putInt(FRAGMENT_POSITION, value)
            args.putParcelableArrayList(GIF_KEY, list)
            args.putParcelable(THEME_KEY, themeModel)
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
        mCurrentActivate = view.findViewById(R.id.currently_active)
        mEasyItemList = ArrayList()
        mMediumItemList = ArrayList()
        mHardItemList = ArrayList()
        mActivate.setOnClickListener(this)
        when (difficultiesId) {
            101 -> view.theme_recycler_view.layoutManager =
                GridLayoutManager(context, 3)
            102 -> view.theme_recycler_view.layoutManager =
                GridLayoutManager(context, 4)
            103 -> view.theme_recycler_view.layoutManager =
                GridLayoutManager(context, 5)
        }
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    // Initialize the Bundle data
    private fun initData() {
        mDifficultyList = arguments?.getParcelableArrayList(GIF_KEY)!!
        position = arguments?.getInt(FRAGMENT_POSITION)!!
        themeModel = arguments?.getParcelable(THEME_KEY)!!
        if (position >= 0 && position < mDifficultyList.size) {
            difficultiesId = mDifficultyList[position].difficultyId
            initTheme()
        }
    }

    // Initialize the Theme
    private fun initTheme() {
        themeViewModel.getDifficultyData(themeModel.themeId).observe(this, Observer { theme ->
            run {
                if (theme != null) {
                    when (position) {
                        0 -> {
                            mEasyItemList.addAll(theme.subList(0, 9))
                            mEasyItemList.shuffle()
                            theme_recycler_view.adapter =
                                DifficultyItemAdapter(mEasyItemList, this)
                        }
                        1 -> {
                            mMediumItemList.addAll(theme.subList(0, 16))
                            mMediumItemList.shuffle()
                            theme_recycler_view.adapter =
                                DifficultyItemAdapter(mMediumItemList, this)
                        }
                        else -> {
                            mHardItemList.addAll(theme)
                            mHardItemList.shuffle()
                            theme_recycler_view.adapter =
                                DifficultyItemAdapter(mHardItemList, this)
                        }
                    }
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
        val intent = Intent(activity, AlarmSettingActivity::class.java)
        intent.putExtra(ACTIVATE_DIFFICULTY, difficultiesId)
        activity?.setResult(REQUEST_CODE_FOR_DIFFICULTY_LEVEL, intent)
        activity?.finish()
    }

    override fun onItemClick(position: Int) {
        // Not Required
    }
}