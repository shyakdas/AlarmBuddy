package com.quirkyalarm.fragment.theme

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.adapter.theme.ThemeItemAdapter
import com.quirkyalarm.fragment.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY
import com.quirkyalarm.viewmodel.theme.ThemeViewModel
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

/**
 * This class is our dynamic class, Data is getting load from View Model, with the pager alarm_id.
 */
class ThemeFragment : BaseFragment(), ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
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
            args.putInt(FRAGMENT_POSITION, value)
            args.putParcelableArrayList(GIF_KEY, list)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_theme, container, false)
        initView(view)
        initViewModel()
        initData()
        return view
    }

    private fun initView(view: View) {
        mThemeName = view.findViewById(R.id.theme_name)
        view.notification_recycler_view.layoutManager =
            GridLayoutManager(context, 3)
    }

    private fun initViewModel() {
        themeViewModel = ViewModelProviders.of(this).get(ThemeViewModel::class.java)
    }

    // Initialize the Bundle data
    private fun initData() {
        mGifList = arguments?.getParcelableArrayList(GIF_KEY)!!
        position = arguments?.getInt(FRAGMENT_POSITION)!!
        if (position >= 0 && position < mGifList.size) {
            themeId = mGifList[position].themeId
            mThemeName.text = mGifList[position].themeName.plus(getString(R.string.preview))
            initTheme()
        }
    }

    // Initialize the Theme
    private fun initTheme() {
        themeViewModel.getThemeItemData(themeId).observe(this, Observer { theme ->
            run {
                if (theme != null) {
                    theme.shuffle()
                    notification_recycler_view.adapter =
                        ThemeItemAdapter(
                            this,
                            theme,
                            getVerticalHeight(3), getHorizonalHeight(3)
                        )
                }
            }
        })
    }

    override fun onItemClick(position: Int) {
        // No Need
    }

    private fun getVerticalHeight(rows: Int): Int {
        val height = notification_recycler_view.measuredHeight
        return height / rows
    }

    private fun getHorizonalHeight(rows: Int): Int {
        val height = notification_recycler_view.measuredWidth
        return height / rows
    }
}