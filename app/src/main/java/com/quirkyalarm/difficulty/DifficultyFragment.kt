package com.quirkyalarm.difficulty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyModel
import com.quirkyalarm.model.ThemeItemModel
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.DimensUtils
import com.quirkyalarm.utils.ItemVerticalDividerDecoration
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.THEME_KEY
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

class DifficultyFragment : BaseFragment(), ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mDifficultyList: ArrayList<DifficultyModel>
    private var position: Int = 0
    private var difficultiesId: Int = 0
    private lateinit var mActivate: TextView
    private lateinit var themeModel: ThemeModel
    private lateinit var mMasterList: ArrayList<ThemeItemModel>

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
        initList()
        return view
    }

    private fun getLayoutManager() : RecyclerView.LayoutManager {
        when (difficultiesId) {
            101 ->
                return GridLayoutManager(context, 3)
            102 ->
                return GridLayoutManager(context, 4)
            103 ->
                return GridLayoutManager(context, 5)
        }
        return GridLayoutManager(context, 3)
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    // Initialize the Bundle data
    private fun initData() {
        mMasterList = ArrayList()
        mDifficultyList = arguments?.getParcelableArrayList(GIF_KEY)!!
        position = arguments?.getInt(FRAGMENT_POSITION)!!
        themeModel = arguments?.getParcelable(THEME_KEY)!!
    }

    private fun initList(){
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
                            mMasterList.addAll(theme.subList(0, 9))
                        }
                        1 -> {
                            mMasterList.addAll(theme.subList(0, 16))
                        }
                        else -> {
                            mMasterList.addAll(theme)
                        }
                    }

                    updateList(mMasterList)
                }
            }
        })
    }

    private fun updateList(themeList: ArrayList<ThemeItemModel>) {
        themeList.shuffle()
        theme_recycler_view.layoutManager= getLayoutManager();
        theme_recycler_view.adapter = DifficultyItemAdapter(themeList, this)
        theme_recycler_view.addItemDecoration(ItemVerticalDividerDecoration(getHorizontalHeight(themeList.size/3)))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }
    override fun onItemClick(position: Int) {
        // Not Required
    }

    private fun getVerticleHeight(cols : Int = 3): Int{
        return 1;
    }

    private fun getHorizontalHeight(rows : Int): Int{
        val height = theme_recycler_view.measuredHeight
        val dividerSize = (height-DimensUtils.convertDpToPixel(100)*rows)/3
        return dividerSize;
    }
}