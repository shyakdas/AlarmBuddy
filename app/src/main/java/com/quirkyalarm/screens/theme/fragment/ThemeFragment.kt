package com.quirkyalarm.screens.theme.fragment

import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.screens.base.fragment.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.screens.theme.adapter.ThemeItemAdapter
import com.quirkyalarm.screens.theme.viewmodel.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

/**
 * This class is our dynamic class, Data is getting load from View Model, with the pager alarm_id.
 */
@AndroidEntryPoint
class ThemeFragment : BaseFragment(R.layout.fragment_theme), ItemClickListener {
    private val themeViewModel by viewModels<ThemeViewModel> { defaultViewModelProviderFactory }
    private lateinit var mGifList: ArrayList<ThemeModel>
    private var position: Int = 0
    private var themeId: Int = 0
    private lateinit var mThemeName: TextView

    companion object {

        private var fragmentValue: Int = 0

        fun newInstance(value: Int, list: ArrayList<ThemeModel>): ThemeFragment {
            fragmentValue = value
            val fragment = ThemeFragment()
            val args = Bundle()
            args.putInt(QuirkyAlarmConstant.FRAGMENT_POSITION, value)
            args.putParcelableArrayList(QuirkyAlarmConstant.GIF_KEY, list)
            fragment.arguments = args
            return fragment
        }
    }

    override fun initView() {
        mThemeName = view!!.findViewById(R.id.theme_name)
        view?.notification_recycler_view?.layoutManager =
            GridLayoutManager(context, 3)
    }

    override fun initViewModel() {
        // No Need
    }

    // Initialize the Bundle data
    override fun initData() {
        mGifList = arguments?.getParcelableArrayList(QuirkyAlarmConstant.GIF_KEY)!!
        position = arguments?.getInt(QuirkyAlarmConstant.FRAGMENT_POSITION)!!
        if (position >= 0 && position < mGifList.size) {
            themeId = mGifList[position].themeId
            mThemeName.text = mGifList[position].themeName.plus(getString(R.string.preview))
            initTheme()
        }
    }

    // Initialize the Theme
    private fun initTheme() {
        themeViewModel.getThemeItemData(themeId).observe(viewLifecycleOwner, Observer { theme ->
            run {
                if (theme != null) {
                    theme.shuffle()
                    notification_recycler_view.adapter =
                        ThemeItemAdapter(
                            this,
                            theme,
                            getVerticalHeight(), getHorizontalHeight()
                        )
                }
            }
        })
    }

    override fun onItemClick(position: Int) {
        // No Need
    }

    private fun getVerticalHeight(): Int {
        val height = notification_recycler_view.measuredHeight
        return height / 3
    }

    private fun getHorizontalHeight(): Int {
        val height = notification_recycler_view.measuredWidth
        return height / 3
    }
}