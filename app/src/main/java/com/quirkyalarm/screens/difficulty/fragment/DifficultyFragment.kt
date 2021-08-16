package com.quirkyalarm.screens.difficulty.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.screens.difficulty.adapter.DifficultyItemAdapter
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.difficulty.viewmodel.DifficultyViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_difficulty_label.*

@AndroidEntryPoint
class DifficultyFragment : BaseFragment(R.layout.fragment_difficulty_label), ItemClickListener {

    private val difficultyViewModel by viewModels<DifficultyViewModel> { defaultViewModelProviderFactory }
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
            args.putInt(QuirkyAlarmConstant.FRAGMENT_POSITION, value)
            args.putParcelableArrayList(QuirkyAlarmConstant.GIF_KEY, list)
            args.putParcelable(QuirkyAlarmConstant.THEME_KEY, themeModel)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initList()
    }

    private fun getLayoutManager(): RecyclerView.LayoutManager {
        when (difficultiesId) {
            QuirkyAlarmConstant.LABEL_LOW ->
                return GridLayoutManager(context, 3)
            QuirkyAlarmConstant.LABEL_MEDIUM ->
                return GridLayoutManager(context, 4)
            QuirkyAlarmConstant.LABEL_HIGH ->
                return GridLayoutManager(context, 4)
        }
        return GridLayoutManager(context, 3)
    }

    override fun initViewModel() {
        // TODO Need to delete
    }

    override fun initData() {
        mMasterList = ArrayList()
        mDifficultyList =
            arguments?.getParcelableArrayList<DifficultyModel>(QuirkyAlarmConstant.GIF_KEY) as ArrayList<DifficultyModel>
        position = arguments?.getInt(QuirkyAlarmConstant.FRAGMENT_POSITION) as Int
        themeModel = arguments?.getParcelable(QuirkyAlarmConstant.THEME_KEY)
    }

    private fun initList() {
        if (position >= 0 && position < mDifficultyList.size) {
            difficultiesId = mDifficultyList[position].difficultyId
            initTheme()
        }
    }

    private fun initTheme() {
        difficultyViewModel.getDifficultyData(themeModel?.themeId as Int)
            .observe(viewLifecycleOwner, { theme ->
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