package com.quirkyalarm.difficulty

import android.os.Bundle
import android.widget.TextView
import com.quirkyalarm.base.BaseFragment
import com.quirkyalarm.listener.ItemClickListener
import com.quirkyalarm.model.DifficultyLabel
import com.quirkyalarm.theme.ThemeViewModel
import com.quirkyalarm.utils.QuirkyAlarmConstant

class DifficultyFragment :BaseFragment(), ItemClickListener{

    private lateinit var themeViewModel: ThemeViewModel
    private lateinit var mGifList: ArrayList<DifficultyLabel>
    private var position: Int = 0
    private var themeId: Int = 0
    private lateinit var mThemeName: TextView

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


    override fun onItemClick(position: Int) {

    }
}