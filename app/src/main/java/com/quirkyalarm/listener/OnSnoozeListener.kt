package com.quirkyalarm.listener

/**
 * This is snooze listener, using to handle the snooze data
 */
interface OnSnoozeListener {

    /**
     * On snooze item click this method will get called,
     * @param position is the list position,
     * we can find the model using the position
     */
    fun onSnoozeClick(position: Int)
}