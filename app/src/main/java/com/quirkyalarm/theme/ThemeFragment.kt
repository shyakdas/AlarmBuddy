package com.quirkyalarm.theme

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import com.quirkyalarm.R
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.model.ThemeModel
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.FRAGMENT_POSITION
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.GIF_KEY
import kotlinx.android.synthetic.main.fragment_theme.*
import kotlinx.android.synthetic.main.fragment_theme.view.*

/**
 * This class is our dynamic class, Data is getting load from View Model, with the pager alarm_id.
 */
class ThemeFragment : BaseFragment(), View.OnClickListener {
    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mGifList: ArrayList<ThemeModel>
    private var position: Int = 0
    private var themeId: Int = 0
    private lateinit var mThemeName: TextView
    private lateinit var mThemeTone: ImageView
    private lateinit var mActivateTheme: Button
    private var isMute: Boolean = false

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
        mThemeTone = view.findViewById(R.id.mute_tone)
        mActivateTheme = view.findViewById(R.id.add_theme)
        mActivateTheme.setOnClickListener(this)
        mThemeTone.setOnClickListener(this)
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
                    theme_recycler_view.adapter = ThemeItemAdapter(theme)
                }
            }
        })
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.mute_tone -> onToggleMute()
            R.id.add_theme -> activateTheme()
        }
    }

    private fun activateTheme() {
        themeViewModel.activatedTheme(mGifList, themeId)
        activity?.finish()
    }

    private fun onToggleMute() {
        if (isMute) {
            themeViewModel.muteAndUnMuteStatus(false)
            isMute = false
            mThemeTone.setImageDrawable(context?.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_unmute
                )
            })
        } else {
            themeViewModel.muteAndUnMuteStatus(true)
            isMute = true
            mThemeTone.setImageDrawable(context?.let {
                ContextCompat.getDrawable(
                    it,
                    R.drawable.ic_mute
                )
            })
        }
    }
}