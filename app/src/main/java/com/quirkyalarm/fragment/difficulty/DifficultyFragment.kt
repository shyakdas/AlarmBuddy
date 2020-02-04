package com.quirkyalarm.fragment.difficulty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.adapter.difficulty.DifficultyItemAdapter
import com.quirkyalarm.fragment.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_HIGH
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_LOW
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.LABEL_MEDIUM
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import com.quirkyalarm.viewmodel.theme.ThemeViewModel
import kotlinx.android.synthetic.main.fragment_difficulty_label.*

class DifficultyFragment : BaseFragment(), ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mDifficultyList: ArrayList<DifficultyModel>
    private var position: Int = 0
    private var difficultiesId: Int = 0
    private var themeModel: ThemeModel? = null
    private lateinit var mMasterList: ArrayList<ThemeItemModel>

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(
            value: Int,
            list: ArrayList<DifficultyModel>,
            themeModel: ThemeModel
        ): DifficultyFragment {
            fragmentValue = value
            val fragment =
                DifficultyFragment()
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
        initList()
        return view
    }

    private fun getLayoutManager(): RecyclerView.LayoutManager {
        when (difficultiesId) {
            LABEL_LOW ->
                return GridLayoutManager(context, 3)
            LABEL_MEDIUM ->
                return GridLayoutManager(context, 4)
            LABEL_HIGH ->
                return GridLayoutManager(context, 4)
        }
        return GridLayoutManager(context, 3)
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    private fun initData() {
        mMasterList = ArrayList()
        mDifficultyList =
            arguments?.getParcelableArrayList<DifficultyModel>(GIF_KEY) as ArrayList<DifficultyModel>
        position = arguments?.getInt(FRAGMENT_POSITION) as Int
        themeModel = arguments?.getParcelable(THEME_KEY)
    }

    private fun initList() {
        if (position >= 0 && position < mDifficultyList.size) {
            difficultiesId = mDifficultyList[position].difficultyId
            initTheme()
        }
    }

    private fun initTheme() {
        themeViewModel.getDifficultyData(themeModel?.themeId as Int)
            .observe(this, Observer { theme ->
                run {
                    if (theme != null) {
                        when (position) {
                            0 -> {
                                mMasterList.addAll(theme.subList(0, 9))
                                updateList(mMasterList, 3, 3)
                            }
                            1 -> {
                                mMasterList.addAll(theme.subList(0, 16))
                                updateList(mMasterList, 4, 4)
                            }
                            else -> {
                                mMasterList.addAll(theme)
                                updateList(mMasterList, 5, 4)
                            }
                        }
                    }
                }
            })
    }

    private fun updateList(themeList: ArrayList<ThemeItemModel>, heightItem: Int, widthItem: Int) {
        themeList.shuffle()
        recycler_view.layoutManager = getLayoutManager()
        recycler_view.adapter =
            DifficultyItemAdapter(
                themeList,
                this,
                getVerticalHeight(heightItem),
                getHorizontalHeight(widthItem)
            )
    }

    override fun onItemClick(position: Int) {
        // Not Required
    }

    private fun getVerticalHeight(rows: Int): Int {
        val height = recycler_view.measuredHeight
        return height / rows
    }

    private fun getHorizontalHeight(rows: Int): Int {
        val height = recycler_view.measuredWidth
        return height / rows
    }
}