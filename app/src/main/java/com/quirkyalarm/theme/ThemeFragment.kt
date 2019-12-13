package com.quirkyalarm.theme

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.alarmsetting.AlarmSettingActivity
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.ACTIVATE_THEME
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.REQUEST_CODE_FOR_THEME
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

/**
 * This class is our dynamic class, Data is getting load from View Model, with the pager alarm_id.
 */
class ThemeFragment : BaseFragment(), View.OnClickListener, ItemClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mGifList: ArrayList<ThemeModel>
    private var position: Int = 0
    private var themeId: Int = 0
    private lateinit var mThemeName: TextView
    private lateinit var mActivateTheme: Button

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
        mActivateTheme = view.findViewById(R.id.add_theme)
        mActivateTheme.setOnClickListener(this)
        view.theme_recycler_view.layoutManager =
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
            mThemeName.text = mGifList[position].themeName
            initTheme()
        }
    }

    // Initialize the Theme
    private fun initTheme() {
        themeViewModel.getThemeItemData(themeId).observe(this, Observer { theme ->
            run {
                if (theme != null) {
                    theme.shuffle()
                    theme_recycler_view.adapter = ThemeItemAdapter(this, theme)
                }
            }
        })
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_theme -> activateTheme()
        }
    }

    private fun activateTheme() {
        val intent = Intent(activity, AlarmSettingActivity::class.java)
        intent.putExtra(ACTIVATE_THEME, themeId)
        activity?.setResult(REQUEST_CODE_FOR_THEME, intent)
        activity?.finish()
    }

    override fun onItemClick(position: Int) {
        // No Need
    }
}